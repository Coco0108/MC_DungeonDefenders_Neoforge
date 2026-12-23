package com.github.c0c0tier.dungeon_defenders;

import com.github.c0c0tier.dungeon_defenders.block.ManaChestBlock;
import com.github.c0c0tier.dungeon_defenders.init.GamePhase;
import com.github.c0c0tier.dungeon_defenders.init.ModAttachments;
import com.github.c0c0tier.dungeon_defenders.init.MapRegistry;
import com.github.c0c0tier.dungeon_defenders.init.ModBlocks;
import com.mojang.logging.LogUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

import java.util.List;
import java.util.Set;

/**
 * Enregistre la map en cours telle qu'elle est dans le monde, par-dessus sa structure (commande {@code /dd_save_map}) :
 * le créateur décore une map posée par le choix des maps, quelle que soit sa taille (le bloc de structure s'arrête à 48).
 * Le fichier va dans le dossier {@code generated/} de la sauvegarde, qui passe avant celui du jar ; « Supprimer cette
 * map » dans l'écran de choix revient à la version livrée.
 */
public final class MapSaver {

    private static final Logger LOGGER = LogUtils.getLogger();

    /** Les seules entités gardées : de la décoration. Monstres, objets au sol et projectiles ne s'enregistrent pas. */
    static final Set<String> DECOR_ENTITIES = Set.of("minecraft:painting", "minecraft:item_frame",
            "minecraft:glow_item_frame", "minecraft:armor_stand", "minecraft:block_display", "minecraft:item_display",
            "minecraft:text_display");

    private MapSaver() {
    }

    /** Refus à afficher au créateur : le message est le suffixe de la clé {@code dungeon_defenders.save_map.*}. */
    public static final class Refused extends Exception {
        Refused(String reason) {
            super(reason);
        }
    }

    public record Saved(Identifier id, Vec3i size) {
    }

    /** La map en cours telle qu'elle est dans le monde, pas encore écrite sur disque. */
    public record Snapshot(Identifier id, StructureTemplate template) {
    }

    public static Saved save(ServerLevel level) throws Refused {
        Snapshot snapshot = snapshot(level);
        // On reprend une map de campagne comme base, on n'y enregistre pas : « Enregistrer sous » un autre nom.
        if (MapEditorRules.isCampaign(snapshot.id())) {
            throw new Refused("campaign");
        }
        write(level, snapshot.id(), snapshot.template());
        adopt(level, snapshot.id(), snapshot.template().getSize());
        return new Saved(snapshot.id(), snapshot.template().getSize());
    }

    public static Snapshot snapshot(ServerLevel level) throws Refused {
        Identifier id = Identifier.tryParse(level.getData(ModAttachments.CURRENT_MAP));
        if (id == null || id.getPath().isEmpty()) {
            throw new Refused("no_map");
        }
        if (level.getData(ModAttachments.GAME_PHASE) == GamePhase.COMBAT.ordinal()) {
            throw new Refused("combat");
        }
        StructureTemplate original = level.getStructureManager().get(id).orElseThrow(() -> new Refused("no_map"));
        Vec3i size = original.getSize();
        BlockPos origin = MapInstance.originOf(size);
        // Le marqueur d'arrivée a été retiré du monde à la pose : on reprend sa place dans la structure.
        List<StructureTemplate.StructureBlockInfo> markers =
                original.filterBlocks(origin, new StructurePlaceSettings(), ModBlocks.PLAYER_SPAWN.get());
        BlockPos marker = markers.isEmpty() ? null : markers.getFirst().pos();

        StructureTemplate template = new StructureTemplate();
        capture(level, template, origin, size, marker, MapInstance.EDIT_MARGIN);
        return new Snapshot(id, template);
    }

    /**
     * Une map bâtie dans le vide, sans map posée (éditeur, « Nouvelle map vide ») : tout ce qui se trouve jusqu'à
     * {@link MapInstance#EDITOR_BLANK_RADIUS} blocs autour du point de départ. La table du cartographe n'en fait pas partie.
     */
    public static Snapshot snapshotBlank(ServerLevel level, Identifier id) throws Refused {
        BlockPos origin = MapInstance.MAP_POS.below();
        if (level.getBlockState(origin).is(ModBlocks.MAP_EDITOR_TABLE.get())) {
            level.removeBlock(origin, false);
        }
        StructureTemplate template = new StructureTemplate();
        capture(level, template, origin, new Vec3i(1, 1, 1), null, MapInstance.EDITOR_BLANK_RADIUS);
        if (template.save(new CompoundTag()).getListOrEmpty("blocks").isEmpty()) {
            level.setBlockAndUpdate(origin, ModBlocks.MAP_EDITOR_TABLE.get().defaultBlockState());
            throw new Refused("empty");
        }
        return new Snapshot(id, template);
    }

    /** Écrit la structure dans la sauvegarde du monde et oublie la version en cache. */
    public static void write(ServerLevel level, Identifier id, StructureTemplate template) throws Refused {
        StructureTemplateManager manager = level.getStructureManager();
        try {
            if (!StructureTemplateManager.save(MapRegistry.worldFile(manager, id), template, false)) {
                throw new Refused("failed");
            }
        } catch (Exception exception) {
            LOGGER.warn("Enregistrement de la map {} impossible", id, exception);
            throw new Refused("failed");
        } finally {
            manager.remove(id);
        }
    }

    /** La map posée dans le monde devient {@code id}, de taille {@code size}. */
    static void adopt(ServerLevel level, Identifier id, Vec3i size) {
        level.setData(ModAttachments.CURRENT_MAP, id.toString());
        level.syncData(ModAttachments.CURRENT_MAP);
        level.setData(ModAttachments.MAP_PLACED_SIZE, size);
        level.setData(ModAttachments.PLAYFIELD_SIZE_X, size.getX());
        level.setData(ModAttachments.PLAYFIELD_SIZE_Y, size.getY());
        level.setData(ModAttachments.PLAYFIELD_SIZE_Z, size.getZ());
        level.syncData(ModAttachments.PLAYFIELD_SIZE_X);
        level.syncData(ModAttachments.PLAYFIELD_SIZE_Y);
        level.syncData(ModAttachments.PLAYFIELD_SIZE_Z);
    }

    /**
     * Remplit {@code into} avec la boîte {@code origin}/{@code size}, agrandie pour prendre ce qui a été bâti jusqu'à
     * {@code margin} blocs autour. L'agrandissement horizontal est le même des deux côtés : la map, centrée à la pose,
     * revient exactement au même endroit.
     */
    public static void capture(ServerLevel level, StructureTemplate into, BlockPos origin, Vec3i size,
            @Nullable BlockPos marker, int margin) {
        capture(level, into, origin, size, marker, margin, List.of(Blocks.AIR));
    }

    public static void capture(ServerLevel level, StructureTemplate into, BlockPos origin, Vec3i size,
            @Nullable BlockPos marker, int margin, List<Block> ignored) {
        BlockPos end = origin.offset(size).offset(-1, -1, -1);
        int minX = origin.getX();
        int minY = origin.getY();
        int minZ = origin.getZ();
        int maxX = end.getX();
        int maxY = end.getY();
        int maxZ = end.getZ();
        boolean[] hasMarker = {false};
        int[] bounds = {minX, minY, minZ, maxX, maxY, maxZ};
        AreaScan.forEachSolid(level, origin.offset(-margin, -margin, -margin), end.offset(margin, margin, margin), (pos, state) -> {
            hasMarker[0] |= state.is(ModBlocks.PLAYER_SPAWN.get());
            if (state.getBlock() instanceof ManaChestBlock && state.getValue(ManaChestBlock.OPENED)) {
                level.setBlock(pos.immutable(), state.setValue(ManaChestBlock.OPENED, false), Block.UPDATE_CLIENTS);
            }
            bounds[0] = Math.min(bounds[0], pos.getX());
            bounds[1] = Math.min(bounds[1], pos.getY());
            bounds[2] = Math.min(bounds[2], pos.getZ());
            bounds[3] = Math.max(bounds[3], pos.getX());
            bounds[4] = Math.max(bounds[4], pos.getY());
            bounds[5] = Math.max(bounds[5], pos.getZ());
        });
        minX = bounds[0];
        minY = bounds[1];
        minZ = bounds[2];
        maxX = bounds[3];
        maxY = bounds[4];
        maxZ = bounds[5];
        int growX = Math.max(origin.getX() - minX, maxX - end.getX());
        int growZ = Math.max(origin.getZ() - minZ, maxZ - end.getZ());
        BlockPos from = new BlockPos(origin.getX() - growX, minY, origin.getZ() - growZ);
        Vec3i grown = new Vec3i(size.getX() + 2 * growX, maxY - minY + 1, size.getZ() + 2 * growZ);

        // Remis le temps de l'enregistrement, sauf si le créateur en a posé un lui-même.
        BlockPos restored = null;
        if (marker != null && !hasMarker[0]) {
            restored = marker;
            while (!level.getBlockState(restored).isAir() && restored.getY() < maxY) {
                restored = restored.above();
            }
            if (!level.getBlockState(restored).isAir()) {
                restored = null;
            } else {
                level.setBlock(restored, ModBlocks.PLAYER_SPAWN.get().defaultBlockState(), Block.UPDATE_CLIENTS);
            }
        }
        try {
            // L'air n'est pas enregistré (la zone est vidée avant la pose) : fichiers et mémoire restent raisonnables
            // sur les grandes maps.
            into.fillFromWorld(level, from, grown, true, ignored);
        } finally {
            if (restored != null) {
                level.removeBlock(restored, false);
            }
        }
        keepDecorEntities(level, into);
    }

    private static void keepDecorEntities(ServerLevel level, StructureTemplate template) {
        CompoundTag tag = template.save(new CompoundTag());
        ListTag kept = new ListTag();
        tag.getListOrEmpty("entities").compoundStream()
                .filter(entity -> DECOR_ENTITIES.contains(entity.getCompoundOrEmpty("nbt").getStringOr("id", "")))
                .forEach(kept::add);
        tag.put("entities", kept);
        template.load(level.holderLookup(Registries.BLOCK), tag);
    }
}
