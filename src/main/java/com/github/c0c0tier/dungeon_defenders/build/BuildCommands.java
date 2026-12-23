package com.github.c0c0tier.dungeon_defenders.build;

import com.github.c0c0tier.dungeon_defenders.DungeonDefendersMod;
import com.github.c0c0tier.dungeon_defenders.MapCommands;
import com.github.c0c0tier.dungeon_defenders.MapEditor;
import com.github.c0c0tier.dungeon_defenders.MapEditorRules;
import com.github.c0c0tier.dungeon_defenders.MapSaver;
import com.github.c0c0tier.dungeon_defenders.MapShare;
import com.github.c0c0tier.dungeon_defenders.MapVersions;
import com.github.c0c0tier.dungeon_defenders.build.BuildTools.Palette;
import com.github.c0c0tier.dungeon_defenders.build.BuildTools.Shape;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

// /dd_build : les outils de construction des modélisateurs (mode d'emploi : doc/08-outil-maps.md). Tout est refusé
// hors de l'éditeur (taverne, zone de l'éditeur) : on ne bâtit pas pendant une partie.
//
// Les blocs se donnent par leur nom (« stone », « minecraft:oak_stairs[facing=north] »), ou en mélange pondéré
// (« 70%grass_block,20%dirt,10%gravel ») pour les terrains naturels.
@EventBusSubscriber(modid = DungeonDefendersMod.MODID)
public final class BuildCommands {

    private static final String KEY = "dungeon_defenders.build.";

    private BuildCommands() {
    }

    @SubscribeEvent
    static void onRegisterCommands(RegisterCommandsEvent event) {
        // Même règle que l'éditeur : en solo, pas besoin d'avoir activé la triche.
        var root = Commands.literal("dd_build")
                .requires(source -> source.getEntity() instanceof ServerPlayer player && MapEditor.mayEdit(player));
        root.then(Commands.literal("pos1").executes(c -> corner(c, true)));
        root.then(Commands.literal("pos2").executes(c -> corner(c, false)));
        root.then(Commands.literal("remplir").then(palette(c -> run(c, (level, player, session, palette) ->
                BuildTools.fill(level, session, palette), "filled"))));
        root.then(Commands.literal("vider").executes(c -> run(c, (level, player, session, palette) ->
                BuildTools.clear(level, session), "cleared")));
        root.then(Commands.literal("remplacer")
                .then(Commands.argument("de", net.minecraft.commands.arguments.IdentifierArgument.id())
                        .suggests((c, b) -> SharedSuggestionProvider.suggestResource(
                                BuiltInRegistries.BLOCK.keySet().stream(), b))
                        .then(palette(c -> run(c, (level, player, session, palette) -> {
                            Block from = BuiltInRegistries.BLOCK.getValue(
                                    net.minecraft.commands.arguments.IdentifierArgument.getId(c, "de"));
                            return BuildTools.replace(level, session, state -> state.is(from), palette);
                        }, "replaced")))));
        root.then(Commands.literal("copier").executes(c -> run(c, (level, player, session, palette) ->
                BuildTools.copy(level, session, player.blockPosition()), "copied")));
        root.then(Commands.literal("coller")
                .executes(c -> paste(c, Rotation.NONE, Mirror.NONE))
                .then(Commands.literal("90").executes(c -> paste(c, Rotation.CLOCKWISE_90, Mirror.NONE)))
                .then(Commands.literal("180").executes(c -> paste(c, Rotation.CLOCKWISE_180, Mirror.NONE)))
                .then(Commands.literal("270").executes(c -> paste(c, Rotation.COUNTERCLOCKWISE_90, Mirror.NONE)))
                .then(Commands.literal("miroir_x").executes(c -> paste(c, Rotation.NONE, Mirror.FRONT_BACK)))
                .then(Commands.literal("miroir_z").executes(c -> paste(c, Rotation.NONE, Mirror.LEFT_RIGHT))));
        root.then(Commands.literal("symetrie")
                .then(Commands.literal("x").executes(c -> run(c, (level, player, session, palette) ->
                        BuildTools.mirrorBeside(level, session, 'x'), "mirrored")))
                .then(Commands.literal("z").executes(c -> run(c, (level, player, session, palette) ->
                        BuildTools.mirrorBeside(level, session, 'z'), "mirrored"))));
        for (boolean hollow : new boolean[] {false, true}) {
            String suffix = hollow ? "_creuse" : "";
            root.then(Commands.literal("sphere" + suffix)
                    .then(Commands.argument("rayon", IntegerArgumentType.integer(1, 64))
                            .then(palette(c -> run(c, (level, player, session, palette) -> BuildTools.shape(level, session,
                                    Shape.SPHERE, player.blockPosition(), IntegerArgumentType.getInteger(c, "rayon"), 1,
                                    hollow, palette), "shaped")))));
            root.then(Commands.literal("cylindre" + suffix)
                    .then(Commands.argument("rayon", IntegerArgumentType.integer(1, 64))
                            .then(Commands.argument("hauteur", IntegerArgumentType.integer(1, 256))
                                    .then(palette(c -> run(c, (level, player, session, palette) -> BuildTools.shape(level, session,
                                            Shape.CYLINDER, player.blockPosition(), IntegerArgumentType.getInteger(c, "rayon"),
                                            IntegerArgumentType.getInteger(c, "hauteur"), hollow, palette), "shaped"))))));
        }
        root.then(Commands.literal("annuler")
                .executes(c -> history(c, 1, true))
                .then(Commands.argument("nombre", IntegerArgumentType.integer(1, BuildSession.MAX_UNDO))
                        .executes(c -> history(c, IntegerArgumentType.getInteger(c, "nombre"), true))));
        root.then(Commands.literal("refaire")
                .executes(c -> history(c, 1, false))
                .then(Commands.argument("nombre", IntegerArgumentType.integer(1, BuildSession.MAX_UNDO))
                        .executes(c -> history(c, IntegerArgumentType.getInteger(c, "nombre"), false))));
        root.then(Commands.literal("verifier").executes(BuildCommands::verify));
        root.then(Commands.literal("murs").then(palette(c -> run(c, (level, player, session, palette) ->
                BuildTools.walls(level, session, palette), "filled"))));
        root.then(Commands.literal("ligne").then(palette(c -> run(c, (level, player, session, palette) ->
                BuildTools.line(level, session, 0, palette), "filled"))));
        root.then(Commands.literal("chemin")
                .then(Commands.argument("largeur", IntegerArgumentType.integer(1, 8))
                        .then(palette(c -> run(c, (level, player, session, palette) -> BuildTools.line(level, session,
                                IntegerArgumentType.getInteger(c, "largeur"), palette), "filled")))));
        for (boolean move : new boolean[] {false, true}) {
            var count = Commands.argument("nombre", IntegerArgumentType.integer(1, 256))
                    // Sans direction : celle que l'on regarde, haut et bas compris.
                    .executes(c -> stack(c, move, null));
            for (Direction direction : Direction.values()) {
                count.then(Commands.literal(DIRECTIONS[direction.ordinal()]).executes(c -> stack(c, move, direction)));
            }
            root.then(Commands.literal(move ? "deplacer" : "empiler").then(count));
        }
        root.then(Commands.literal("enregistrer")
                .then(Commands.argument("nom", StringArgumentType.greedyString()).executes(BuildCommands::saveSelection)));
        var pieces = Commands.literal("morceau");
        pieces.then(Commands.literal("liste").executes(c -> {
            ServerPlayer player = builder(c);
            if (player != null) {
                sendPieces(player);
            }
            return 1;
        }));
        pieces.then(Commands.literal("enregistrer").then(Commands.argument("nom", StringArgumentType.greedyString())
                .executes(c -> piece(c, (player, session) -> Component.translatable(KEY + "piece_saved",
                        PieceLibrary.save(player.level().getServer().overworld(), session,
                                StringArgumentType.getString(c, "nom")).toString())))));
        var place = pieceId().executes(c -> place(c, Rotation.NONE, Mirror.NONE));
        place.then(Commands.literal("90").executes(c -> place(c, Rotation.CLOCKWISE_90, Mirror.NONE)));
        place.then(Commands.literal("180").executes(c -> place(c, Rotation.CLOCKWISE_180, Mirror.NONE)));
        place.then(Commands.literal("270").executes(c -> place(c, Rotation.COUNTERCLOCKWISE_90, Mirror.NONE)));
        place.then(Commands.literal("miroir_x").executes(c -> place(c, Rotation.NONE, Mirror.FRONT_BACK)));
        place.then(Commands.literal("miroir_z").executes(c -> place(c, Rotation.NONE, Mirror.LEFT_RIGHT)));
        pieces.then(Commands.literal("poser").then(place));
        pieces.then(Commands.literal("supprimer").then(pieceId().executes(c -> piece(c, (player, session) -> {
            var id = net.minecraft.commands.arguments.IdentifierArgument.getId(c, "morceau");
            PieceLibrary.delete(player.level().getServer().overworld(), id);
            return Component.translatable(KEY + "piece_deleted", id.toString());
        }))));
        pieces.then(Commands.literal("exporter").then(pieceId().executes(c -> piece(c, (player, session) ->
                Component.translatable(KEY + "piece_exported", PieceLibrary.export(player.level().getServer().overworld(),
                        net.minecraft.commands.arguments.IdentifierArgument.getId(c, "morceau")).toString())))));
        root.then(pieces);
        root.then(Commands.literal("vagues").executes(c -> {
            ServerPlayer player = builder(c);
            if (player != null) {
                WaveBoard.send(player);
            }
            return 1;
        }));
        var versions = Commands.literal("version");
        versions.then(Commands.literal("liste").executes(c -> {
            ServerPlayer player = builder(c);
            if (player != null) {
                MapVersions.send(player);
            }
            return 1;
        }));
        versions.then(Commands.literal("garder").executes(c -> {
            ServerPlayer player = builder(c);
            if (player != null) {
                boolean kept = MapVersions.keep(player.level().getServer().overworld(), MapVersions.MANUAL);
                player.sendSystemMessage(Component.translatable(kept ? "dungeon_defenders.versions.kept" : "dungeon_defenders.versions.unchanged")
                        .withStyle(kept ? ChatFormatting.GREEN : ChatFormatting.YELLOW));
                MapVersions.send(player);
            }
            return 1;
        }));
        versions.then(Commands.literal("restaurer").then(Commands.argument("fichier", StringArgumentType.string()).executes(c -> {
            ServerPlayer player = builder(c);
            if (player != null) {
                MapEditor.restore(player, StringArgumentType.getString(c, "fichier"));
            }
            return 1;
        })));
        root.then(versions);
        // Les mêmes que /dd_map, ouverts aux mondes solo sans triche : les menus passent par ici.
        root.then(Commands.literal("exporter").executes(c -> builder(c) == null ? 0 : MapCommands.export(c)));
        root.then(Commands.literal("importer").executes(c -> builder(c) == null ? 0 : MapCommands.importFiles(c, null)));
        root.then(Commands.literal("habiller").executes(c -> run(c, (level, player, session, palette) ->
                BuildTools.naturalize(level, session), "replaced")));
        root.then(Commands.literal("lisser")
                .executes(c -> run(c, (level, player, session, palette) -> BuildTools.smooth(level, session, 1), "replaced"))
                .then(Commands.argument("passes", IntegerArgumentType.integer(1, 10))
                        .executes(c -> run(c, (level, player, session, palette) ->
                                BuildTools.smooth(level, session, IntegerArgumentType.getInteger(c, "passes")), "replaced"))));
        root.then(Commands.literal("pinceau")
                .then(Commands.argument("rayon", IntegerArgumentType.integer(1, 24))
                        .then(palette(c -> run(c, (level, player, session, palette) -> {
                            session.brushRadius = IntegerArgumentType.getInteger(c, "rayon");
                            session.brush = palette;
                            return session.brushRadius;
                        }, "brush_set")))));
        root.then(Commands.literal("tester").executes(c -> {
            ServerPlayer player = builder(c);
            if (player != null) {
                MapEditor.test(player, player.level().getServer().overworld());
            }
            return 1;
        }));
        root.then(Commands.literal("aide").executes(c -> {
            c.getSource().sendSuccess(() -> Component.translatable(KEY + "help"), false);
            return 1;
        }));
        event.getDispatcher().register(root);
    }

    private static ArgumentBuilder<CommandSourceStack, ?> palette(com.mojang.brigadier.Command<CommandSourceStack> then) {
        return Commands.argument("blocs", StringArgumentType.greedyString())
                .suggests((c, b) -> SharedSuggestionProvider.suggestResource(BuiltInRegistries.BLOCK.keySet().stream(), b))
                .executes(then);
    }

    @FunctionalInterface
    private interface Operation {
        int apply(ServerLevel level, ServerPlayer player, BuildSession session, Palette palette) throws BuildTools.Refused;
    }

    private static int run(CommandContext<CommandSourceStack> context, Operation operation, String done) {
        ServerPlayer player = builder(context);
        if (player == null) {
            return 0;
        }
        ServerLevel level = player.level().getServer().overworld();
        BuildSession session = BuildSession.of(player.getUUID());
        try {
            Palette palette = hasBlocks(context) ? parsePalette(level, StringArgumentType.getString(context, "blocs")) : null;
            int count = operation.apply(level, player, session, palette);
            player.sendSystemMessage(Component.translatable(KEY + done, count).withStyle(ChatFormatting.GREEN));
            // Un déplacement fait bouger la sélection avec lui.
            showSelection(player, session);
            return count;
        } catch (BuildTools.Refused refused) {
            player.sendSystemMessage(Component.translatable(KEY + refused.getMessage()).withStyle(ChatFormatting.RED));
        } catch (CommandSyntaxException syntax) {
            player.sendSystemMessage(Component.translatable(KEY + "bad_blocks", syntax.getMessage()).withStyle(ChatFormatting.RED));
        }
        return 0;
    }

    private static boolean hasBlocks(CommandContext<CommandSourceStack> context) {
        try {
            StringArgumentType.getString(context, "blocs");
            return true;
        } catch (IllegalArgumentException absent) {
            return false;
        }
    }

    private static int paste(CommandContext<CommandSourceStack> context, Rotation rotation, Mirror mirror) {
        return run(context, (level, player, session, palette) ->
                BuildTools.paste(level, session, player.blockPosition(), rotation, mirror, false), "pasted");
    }

    /** Les noms des directions, dans l'ordre de {@link Direction}. */
    private static final String[] DIRECTIONS = {"bas", "haut", "nord", "sud", "ouest", "est"};

    private static int stack(CommandContext<CommandSourceStack> context, boolean move, @Nullable Direction direction) {
        return run(context, (level, player, session, palette) -> BuildTools.stack(level, session,
                direction != null ? direction : Direction.getApproximateNearest(player.getLookAngle()),
                IntegerArgumentType.getInteger(context, "nombre"), move), move ? "moved" : "stacked");
    }

    /** La sélection devient une map : le moyen de garder ce qui dépasse la marge de « Enregistrer ». */
    private static int saveSelection(CommandContext<CommandSourceStack> context) {
        ServerPlayer player = builder(context);
        if (player == null) {
            return 0;
        }
        BuildSession session = BuildSession.of(player.getUUID());
        var id = MapEditorRules.userMapId(StringArgumentType.getString(context, "nom"));
        String error = null;
        if (!session.hasSelection()) {
            error = KEY + "no_selection";
        } else if (id == null) {
            error = "dungeon_defenders.map_tool.bad_name";
        } else {
            try {
                var created = MapShare.create(player.level(), id, session.first(), session.second());
                player.sendSystemMessage(Component.translatable("dungeon_defenders.map_tool.created", created.id().toString(),
                                created.size().getX() + " × " + created.size().getY() + " × " + created.size().getZ())
                        .withStyle(ChatFormatting.GREEN));
                if (!created.hasSpawn()) {
                    player.sendSystemMessage(Component.translatable("dungeon_defenders.map_tool.no_spawn")
                            .withStyle(ChatFormatting.YELLOW));
                }
                return 1;
            } catch (MapShare.Refused refused) {
                error = "dungeon_defenders.map_tool." + refused.getMessage();
            } catch (MapSaver.Refused refused) {
                error = "dungeon_defenders.save_map." + refused.getMessage();
            }
        }
        player.sendSystemMessage(Component.translatable(error).withStyle(ChatFormatting.RED));
        return 0;
    }

    private static com.mojang.brigadier.builder.RequiredArgumentBuilder<CommandSourceStack, net.minecraft.resources.Identifier> pieceId() {
        return Commands.argument("morceau", net.minecraft.commands.arguments.IdentifierArgument.id())
                .suggests((c, b) -> SharedSuggestionProvider.suggest(
                        PieceLibrary.list(c.getSource().getServer().overworld()).stream().map(PieceListPayload.Piece::id), b));
    }

    @FunctionalInterface
    private interface PieceAction {
        Component apply(ServerPlayer player, BuildSession session) throws BuildTools.Refused;
    }

    /** Une action sur la bibliothèque : son message, puis la liste rafraîchie pour le menu. */
    private static int piece(CommandContext<CommandSourceStack> context, PieceAction action) {
        ServerPlayer player = builder(context);
        if (player == null) {
            return 0;
        }
        try {
            Component done = action.apply(player, BuildSession.of(player.getUUID()));
            player.sendSystemMessage(done.copy().withStyle(ChatFormatting.GREEN));
            sendPieces(player);
            return 1;
        } catch (BuildTools.Refused refused) {
            player.sendSystemMessage(Component.translatable(KEY + refused.getMessage()).withStyle(ChatFormatting.RED));
            return 0;
        }
    }

    private static int place(CommandContext<CommandSourceStack> context, Rotation rotation, Mirror mirror) {
        return run(context, (level, player, session, palette) -> PieceLibrary.place(player, session,
                net.minecraft.commands.arguments.IdentifierArgument.getId(context, "morceau"), rotation, mirror), "piece_placed");
    }

    private static void sendPieces(ServerPlayer player) {
        player.connection.send(new PieceListPayload(PieceLibrary.list(player.level().getServer().overworld()))
                .toVanillaClientbound());
    }

    private static int corner(CommandContext<CommandSourceStack> context, boolean first) {
        ServerPlayer player = builder(context);
        if (player == null) {
            return 0;
        }
        select(player, player.blockPosition(), first);
        return 1;
    }

    /** Pose un coin de la sélection et le dit au joueur (la baguette passe aussi par ici). */
    public static void select(ServerPlayer player, BlockPos pos, boolean first) {
        BuildSession session = BuildSession.of(player.getUUID());
        if (first) {
            session.setFirst(pos);
        } else {
            session.setSecond(pos);
        }
        showSelection(player, session);
        Component size = Component.empty();
        if (session.hasSelection()) {
            var box = net.minecraft.world.level.levelgen.structure.BoundingBox.fromCorners(session.first(), session.second());
            size = Component.literal(" (" + box.getXSpan() + " × " + box.getYSpan() + " × " + box.getZSpan() + ")");
        }
        player.sendSystemMessage(Component.translatable(KEY + (first ? "pos1" : "pos2"),
                pos.getX() + " " + pos.getY() + " " + pos.getZ()).append(size).withStyle(ChatFormatting.AQUA));
    }

    /** Envoie la sélection au client, qui en dessine le contour. */
    private static void showSelection(ServerPlayer player, BuildSession session) {
        BlockPos first = session.first() != null ? session.first() : session.second();
        if (first != null) {
            BlockPos second = session.second() != null ? session.second() : first;
            player.connection.send(new BuildSelectionPayload(first, second).toVanillaClientbound());
        }
    }

    /** Le pinceau : une boule de blocs à l'endroit visé, de loin. */
    static void paint(ServerPlayer player) {
        if (!MapEditor.canBuild(player)) {
            return;
        }
        BuildSession session = BuildSession.of(player.getUUID());
        if (session.brush == null) {
            player.sendSystemMessage(Component.translatable(KEY + "brush_unset").withStyle(ChatFormatting.YELLOW));
            return;
        }
        if (player.pick(160.0D, 0.0F, false) instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK) {
            try {
                BuildTools.shape(player.level().getServer().overworld(), session, Shape.SPHERE, hit.getBlockPos(),
                        session.brushRadius, 1, false, session.brush);
            } catch (BuildTools.Refused refused) {
                player.sendSystemMessage(Component.translatable(KEY + refused.getMessage()).withStyle(ChatFormatting.RED));
            }
        }
    }

    private static int history(CommandContext<CommandSourceStack> context, int count, boolean undo) {
        ServerPlayer player = builder(context);
        if (player == null) {
            return 0;
        }
        ServerLevel level = player.level().getServer().overworld();
        BuildSession session = BuildSession.of(player.getUUID());
        int blocks = undo ? BuildTools.undo(level, session, count) : BuildTools.redo(level, session, count);
        player.sendSystemMessage(blocks == 0
                ? Component.translatable(KEY + (undo ? "nothing_to_undo" : "nothing_to_redo")).withStyle(ChatFormatting.YELLOW)
                : Component.translatable(KEY + (undo ? "undone" : "redone"), blocks).withStyle(ChatFormatting.GREEN));
        return blocks;
    }

    private static int verify(CommandContext<CommandSourceStack> context) {
        ServerPlayer player = builder(context);
        if (player == null) {
            return 0;
        }
        ServerLevel level = player.level().getServer().overworld();
        MapChecker.Report report = MapChecker.check(level);
        if (report.crystal() == null) {
            player.sendSystemMessage(Component.translatable(KEY + "check_no_crystal").withStyle(ChatFormatting.RED));
        }
        if (report.spawners().isEmpty()) {
            player.sendSystemMessage(Component.translatable(KEY + "check_no_spawner").withStyle(ChatFormatting.RED));
        }
        int blocked = 0;
        for (BlockPos spawner : report.spawners()) {
            List<BlockPos> path = report.paths().get(spawner);
            String at = spawner.getX() + " " + spawner.getY() + " " + spawner.getZ();
            if (report.crystal() == null) {
                continue;
            }
            if (path == null || path.isEmpty()) {
                blocked++;
                player.sendSystemMessage(Component.translatable(KEY + "check_blocked", at).withStyle(ChatFormatting.RED));
            } else {
                player.sendSystemMessage(Component.translatable(KEY + "check_path", at, path.size()).withStyle(ChatFormatting.GREEN));
                for (int i = 0; i < path.size(); i += 2) {
                    BlockPos step = path.get(i);
                    level.sendParticles(player, ParticleTypes.END_ROD, true, false,
                            step.getX() + 0.5D, step.getY() + 1.0D, step.getZ() + 0.5D, 1, 0, 0, 0, 0);
                }
            }
        }
        if (!report.hasPlayerSpawn()) {
            player.sendSystemMessage(Component.translatable(KEY + "check_no_player_spawn").withStyle(ChatFormatting.RED));
        }
        if (!report.hasConfig()) {
            player.sendSystemMessage(Component.translatable(KEY + "check_no_config").withStyle(ChatFormatting.YELLOW));
        }
        if (report.truncated()) {
            player.sendSystemMessage(Component.translatable(KEY + "check_truncated").withStyle(ChatFormatting.YELLOW));
        }
        if (report.crystal() != null && !report.spawners().isEmpty() && blocked == 0) {
            player.sendSystemMessage(Component.translatable(KEY + "check_ok", report.spawners().size()).withStyle(ChatFormatting.GREEN));
        }
        return report.spawners().size() - blocked;
    }

    private static ServerPlayer builder(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();
        if (!(source.getEntity() instanceof ServerPlayer player)) {
            source.sendFailure(Component.translatable(KEY + "player_only"));
            return null;
        }
        if (!MapEditor.canBuild(player)) {
            player.sendSystemMessage(Component.translatable(KEY + "not_editing").withStyle(ChatFormatting.RED));
            return null;
        }
        return player;
    }

    /** « 70%grass_block,20%dirt,gravel » : un poids facultatif devant chaque bloc, virgules hors des crochets. */
    static Palette parsePalette(ServerLevel level, String text) throws CommandSyntaxException {
        var blocks = level.registryAccess().lookupOrThrow(Registries.BLOCK);
        List<BlockState> states = new ArrayList<>();
        List<Integer> weights = new ArrayList<>();
        for (String part : splitOutsideBrackets(text)) {
            String entry = part.trim();
            int weight = 1;
            int percent = entry.indexOf('%');
            if (percent > 0 && entry.substring(0, percent).chars().allMatch(Character::isDigit)) {
                weight = Math.max(1, Integer.parseInt(entry.substring(0, percent)));
                entry = entry.substring(percent + 1);
            }
            var parsed = net.minecraft.commands.arguments.blocks.BlockStateParser.parseForBlock(blocks, new StringReader(entry), false);
            states.add(parsed.blockState());
            weights.add(weight);
        }
        return new Palette(states, weights.stream().mapToInt(Integer::intValue).toArray());
    }

    private static List<String> splitOutsideBrackets(String text) {
        List<String> parts = new ArrayList<>();
        int depth = 0;
        StringBuilder current = new StringBuilder();
        for (char c : text.toCharArray()) {
            if (c == '[') {
                depth++;
            } else if (c == ']') {
                depth--;
            }
            if (c == ',' && depth == 0) {
                parts.add(current.toString());
                current.setLength(0);
            } else {
                current.append(c);
            }
        }
        parts.add(current.toString());
        return parts;
    }
}
