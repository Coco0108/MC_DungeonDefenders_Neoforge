package com.github.c0c0tier.dungeon_defenders;

import com.github.c0c0tier.dungeon_defenders.init.GamePhase;
import com.github.c0c0tier.dungeon_defenders.init.MapDefinition;
import com.github.c0c0tier.dungeon_defenders.init.MapRegistry;
import com.github.c0c0tier.dungeon_defenders.init.ModAttachments;
import com.github.c0c0tier.dungeon_defenders.init.ModBlocks;
import com.github.c0c0tier.dungeon_defenders.network.OpenMapEditorPayload;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import org.jspecify.annotations.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.List;

/**
 * L'éditeur de maps (2026-12-14) : le point d'entrée « Modéliser des maps » du menu de départ, et les actions de son
 * interface (MapEditorScreen) : prendre une map comme base, repartir du vide, enregistrer, enregistrer sous un autre
 * nom, quitter. Le monde garde son principe (une seule map posée, à {@link MapInstance#MAP_POS}) ; l'éditeur ne lance
 * jamais de partie : il reste en phase Taverne. Les maps de campagne se reprennent comme base mais ne reçoivent
 * jamais d'enregistrement ({@link MapEditorRules}).
 *
 * <p>Tout est revérifié ici : le client n'est qu'un afficheur.
 */
public final class MapEditor {

    private static final String KEY = "dungeon_defenders.map_editor.";
    /** Distance (blocs) du point de départ à partir de laquelle l'interface n'est plus proposée : on n'édite pas depuis la taverne. */
    private static final double EDIT_AREA_RADIUS = 600.0D;

    private MapEditor() {
    }

    /** La map lancée en test depuis l'éditeur, ou null. Remis à zéro par toute autre partie (MapInstance#startGame). */
    static @Nullable Identifier testing;

    /** Ce que fait l'interface. L'argument est une map (LOAD_BASE) ou un nom (SAVE_AS) ; vide sinon. */
    public enum Action {
        OPEN, LOAD_BASE, NEW_BLANK, SAVE, SAVE_AS, LEAVE, TEST
    }

    /** Qui peut modéliser : les opérateurs, et le joueur d'un monde solo (même sans triche). */
    public static boolean mayEdit(ServerPlayer player) {
        return Commands.hasPermission(Commands.LEVEL_GAMEMASTERS).test(player.createCommandSourceStack())
                || player.level().getServer().isSingleplayer();
    }

    /** L'option « Modéliser des maps » du menu de départ : amène le joueur à l'éditeur. */
    public static void enter(ServerPlayer player) {
        if (!mayEdit(player)) {
            player.sendSystemMessage(Component.translatable(KEY + "forbidden").withStyle(ChatFormatting.RED));
            return;
        }
        ServerLevel level = player.level().getServer().overworld();
        if (GamePhase.of(level) != GamePhase.TAVERN) {
            player.sendSystemMessage(Component.translatable(KEY + "game_running").withStyle(ChatFormatting.RED));
            return;
        }
        BlockPos arrival;
        if (isEditing(level)) {
            arrival = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, MapInstance.MAP_POS).above();
        } else {
            arrival = MapInstance.openEditor(level, null, false);
        }
        arrive(player, arrival);
        giveKit(player);
        player.sendSystemMessage(Component.translatable(KEY + "welcome").withStyle(ChatFormatting.GOLD));
    }

    /** Ouvre l'interface (touche, table du cartographe, ou rafraîchissement après une action). */
    public static void open(ServerPlayer player) {
        if (!allowed(player)) {
            return;
        }
        ServerLevel level = player.level().getServer().overworld();
        List<MapDefinition> maps = MapRegistry.discover(level);
        player.connection.send(new OpenMapEditorPayload(maps, level.getData(ModAttachments.CURRENT_MAP)).toVanillaClientbound());
    }

    public static void handle(ServerPlayer player, Action action, String argument) {
        // Pendant un test, la touche de l'éditeur ramène à la construction.
        if (action == Action.OPEN && testing != null && mayEdit(player)) {
            returnFromTest(player);
            return;
        }
        if (!allowed(player)) {
            player.sendSystemMessage(Component.translatable(KEY + "unavailable").withStyle(ChatFormatting.RED));
            return;
        }
        ServerLevel level = player.level().getServer().overworld();
        switch (action) {
            case OPEN -> {
            }
            case LOAD_BASE -> {
                MapVersions.keep(level, MapVersions.BEFORE);
                loadBase(player, level, argument);
            }
            case NEW_BLANK -> {
                MapVersions.keep(level, MapVersions.BEFORE);
                arrive(player, MapInstance.openEditor(level, null, true));
                giveKit(player);
                player.sendSystemMessage(Component.translatable(KEY + "blank").withStyle(ChatFormatting.GREEN));
            }
            case SAVE -> save(player, level);
            case TEST -> {
                test(player, level);
                if (testing != null) {
                    return;
                }
            }
            case SAVE_AS -> saveAs(player, level, argument);
            case LEAVE -> {
                MapVersions.keep(level, MapVersions.BEFORE);
                MapInstance.returnToTavern(level);
                player.sendSystemMessage(Component.translatable(KEY + "left"));
                return;
            }
        }
        open(player);
    }

    /**
     * Remet la construction dans l'état d'une version gardée. L'état actuel est copié d'abord (donc la restauration
     * s'annule en restaurant « avant »). Une map à soi est réécrite ; une base de campagne, ou un travail fait dans le
     * vide, devient une nouvelle map « <nom>_restauree », qui ne touche jamais à la campagne.
     */
    public static void restore(ServerPlayer player, String fileName) {
        if (!allowed(player)) {
            player.sendSystemMessage(Component.translatable(KEY + "unavailable").withStyle(ChatFormatting.RED));
            return;
        }
        ServerLevel level = player.level().getServer().overworld();
        net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate version = MapVersions.read(level, fileName);
        if (version == null) {
            player.sendSystemMessage(Component.translatable("dungeon_defenders.versions.unknown").withStyle(ChatFormatting.RED));
            return;
        }
        MapVersions.keep(level, MapVersions.BEFORE);
        Identifier current = Identifier.tryParse(level.getData(ModAttachments.CURRENT_MAP));
        Identifier target = current != null && !current.getPath().isEmpty() && !MapEditorRules.isCampaign(current)
                ? current
                : MapEditorRules.userMapId((current == null || current.getPath().isEmpty() ? "vide" : current.getPath().replace("map/", "")) + "_restauree");
        if (target == null) {
            return;
        }
        try {
            MapSaver.write(level, target, version);
        } catch (MapSaver.Refused refused) {
            player.sendSystemMessage(Component.translatable("dungeon_defenders.save_map." + refused.getMessage()).withStyle(ChatFormatting.RED));
            return;
        }
        var map = MapRegistry.find(level, target);
        if (map.isEmpty()) {
            player.sendSystemMessage(Component.translatable("dungeon_defenders.map_tool.unknown_map").withStyle(ChatFormatting.RED));
            return;
        }
        arrive(player, MapInstance.openEditor(level, map.get(), false));
        player.sendSystemMessage(Component.translatable("dungeon_defenders.versions.restored", target.toString()).withStyle(ChatFormatting.GREEN));
    }

    private static void loadBase(ServerPlayer player, ServerLevel level, String argument) {
        Identifier id = Identifier.tryParse(argument);
        var map = id == null ? java.util.Optional.<MapDefinition>empty() : MapRegistry.find(level, id);
        if (map.isEmpty()) {
            player.sendSystemMessage(Component.translatable("dungeon_defenders.map_tool.unknown_map").withStyle(ChatFormatting.RED));
            return;
        }
        arrive(player, MapInstance.openEditor(level, map.get(), false));
        giveKit(player);
        player.sendSystemMessage(Component.translatable(KEY + (MapEditorRules.isCampaign(map.get().structureId()) ? "base_campaign" : "base"),
                map.get().structureId().toString()).withStyle(ChatFormatting.GREEN));
    }

    /** Enregistre la map en cours et lance une partie dessus. La touche de l'éditeur (M) ramène à la construction. */
    public static void test(ServerPlayer player, ServerLevel level) {
        Identifier id = Identifier.tryParse(level.getData(ModAttachments.CURRENT_MAP));
        if (id == null || id.getPath().isEmpty()) {
            player.sendSystemMessage(Component.translatable(KEY + "save_as_first").withStyle(ChatFormatting.RED));
            return;
        }
        // Une base de campagne ne s'enregistre pas : la tester jouerait l'originale et perdrait les retouches.
        if (MapEditorRules.isCampaign(id)) {
            player.sendSystemMessage(Component.translatable(KEY + "test_campaign").withStyle(ChatFormatting.RED));
            return;
        }
        try {
            MapSaver.save(level);
        } catch (MapSaver.Refused refused) {
            player.sendSystemMessage(Component.translatable("dungeon_defenders.save_map." + refused.getMessage()).withStyle(ChatFormatting.RED));
            return;
        }
        var map = MapRegistry.find(level, id);
        if (map.isEmpty()) {
            player.sendSystemMessage(Component.translatable("dungeon_defenders.map_tool.unknown_map").withStyle(ChatFormatting.RED));
            return;
        }
        MapInstance.startGame(level, map.get());
        testing = id;
        for (ServerPlayer other : level.getServer().getPlayerList().getPlayers()) {
            if (mayEdit(other)) {
                other.setGameMode(GameType.SURVIVAL);
                other.sendSystemMessage(Component.translatable(KEY + "testing", id.toString()).withStyle(ChatFormatting.GOLD));
            }
        }
    }

    private static void returnFromTest(ServerPlayer player) {
        ServerLevel level = player.level().getServer().overworld();
        var map = MapRegistry.find(level, testing);
        testing = null;
        BlockPos arrival = MapInstance.openEditor(level, map.orElse(null), false);
        for (ServerPlayer other : level.getServer().getPlayerList().getPlayers()) {
            if (mayEdit(other)) {
                arrive(other, arrival);
            }
        }
        player.sendSystemMessage(Component.translatable(KEY + "back").withStyle(ChatFormatting.GREEN));
    }

    /** Ce qu'il faut sous la main pour bâtir une map ; seulement ce que l'inventaire n'a pas déjà. */
    private static void giveKit(ServerPlayer player) {
        for (ItemLike item : new ItemLike[] {ModBlocks.BUILD_MANUAL.get(), ModBlocks.BUILD_WAND.get(), ModBlocks.BUILD_BRUSH.get(),
                ModBlocks.PLAYER_SPAWN_ITEM.get(), ModBlocks.SPAWNER_ITEM.get(), ModBlocks.ETERNIA_CRYSTAL_ITEM.get(),
                ModBlocks.MAP_CONFIG_ITEM.get(), ModBlocks.MANA_CHEST_ITEM.get(), ModBlocks.NO_BUILD_ZONE_ITEM.get()}) {
            if (!player.getInventory().contains(stack -> stack.is(item.asItem()))) {
                player.getInventory().add(new ItemStack(item));
            }
        }
    }

    private static void save(ServerPlayer player, ServerLevel level) {
        if (level.getData(ModAttachments.CURRENT_MAP).isEmpty()) {
            player.sendSystemMessage(Component.translatable(KEY + "save_as_first").withStyle(ChatFormatting.RED));
            return;
        }
        try {
            MapSaver.Saved saved = MapSaver.save(level);
            player.sendSystemMessage(Component.translatable("dungeon_defenders.save_map.success", saved.id().toString(),
                    saved.size().getX(), saved.size().getY(), saved.size().getZ()).withStyle(ChatFormatting.GREEN));
        } catch (MapSaver.Refused refused) {
            player.sendSystemMessage(Component.translatable("dungeon_defenders.save_map." + refused.getMessage()).withStyle(ChatFormatting.RED));
        }
    }

    private static void saveAs(ServerPlayer player, ServerLevel level, String argument) {
        Identifier id = MapEditorRules.userMapId(argument);
        if (id == null) {
            player.sendSystemMessage(Component.translatable("dungeon_defenders.map_tool.bad_name").withStyle(ChatFormatting.RED));
            return;
        }
        try {
            boolean blank = level.getData(ModAttachments.CURRENT_MAP).isEmpty();
            MapShare.Created created = blank ? MapShare.saveBlankAs(level, id) : MapShare.saveAs(level, id);
            player.sendSystemMessage(Component.translatable("dungeon_defenders.map_tool.created", created.id().toString(),
                    created.size().getX() + " × " + created.size().getY() + " × " + created.size().getZ()).withStyle(ChatFormatting.GREEN));
            if (!created.hasSpawn()) {
                player.sendSystemMessage(Component.translatable("dungeon_defenders.map_tool.no_spawn").withStyle(ChatFormatting.YELLOW));
            }
            if (blank) {
                // La construction faite dans le vide est replacée comme n'importe quelle map (centrée sur le point de
                // départ) : « Enregistrer » la met ensuite à jour.
                MapRegistry.find(level, id).ifPresent(map -> arrive(player, MapInstance.openEditor(level, map, false)));
            }
        } catch (MapShare.Refused refused) {
            player.sendSystemMessage(Component.translatable("dungeon_defenders.map_tool." + refused.getMessage()).withStyle(ChatFormatting.RED));
        } catch (MapSaver.Refused refused) {
            player.sendSystemMessage(Component.translatable("dungeon_defenders.save_map." + refused.getMessage()).withStyle(ChatFormatting.RED));
        }
    }

    /** L'éditeur est en cours : une map y est posée, ou la table du cartographe se trouve au point de départ. */
    static boolean isEditing(ServerLevel level) {
        return !level.getData(ModAttachments.CURRENT_MAP).isEmpty()
                || level.getBlockState(MapInstance.MAP_POS.below()).is(ModBlocks.MAP_EDITOR_TABLE.get());
    }

    /** Peut-on bâtir ici : un modélisateur, à la taverne, dans la zone de l'éditeur. */
    public static boolean canBuild(ServerPlayer player) {
        return allowed(player);
    }

    private static boolean allowed(ServerPlayer player) {
        if (!mayEdit(player)) {
            return false;
        }
        ServerLevel level = player.level().getServer().overworld();
        double dx = player.getX() - MapInstance.MAP_POS.getX();
        double dz = player.getZ() - MapInstance.MAP_POS.getZ();
        return GamePhase.of(level) == GamePhase.TAVERN && dx * dx + dz * dz <= EDIT_AREA_RADIUS * EDIT_AREA_RADIUS;
    }

    static void arrive(ServerPlayer player, BlockPos arrival) {
        player.setGameMode(GameType.CREATIVE);
        player.teleportTo(arrival.getX() + 0.5, arrival.getY(), arrival.getZ() + 0.5);
    }
}
