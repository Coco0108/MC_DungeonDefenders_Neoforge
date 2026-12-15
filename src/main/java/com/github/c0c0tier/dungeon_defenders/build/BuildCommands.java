package com.github.c0c0tier.dungeon_defenders.build;

import com.github.c0c0tier.dungeon_defenders.DungeonDefendersMod;
import com.github.c0c0tier.dungeon_defenders.MapEditor;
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
        var root = Commands.literal("dd_build").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS));
        root.then(Commands.literal("pos1").executes(c -> corner(c, true)));
        root.then(Commands.literal("pos2").executes(c -> corner(c, false)));
        root.then(Commands.literal("remplir").then(palette(c -> run(c, (level, player, session, palette) ->
                BuildTools.fill(level, session, palette), "filled"))));
        root.then(Commands.literal("vider").executes(c -> run(c, (level, player, session, palette) ->
                BuildTools.clear(level, session), "cleared")));
        root.then(Commands.literal("remplacer")
                .then(Commands.argument("de", StringArgumentType.word())
                        .suggests((c, b) -> SharedSuggestionProvider.suggestResource(
                                BuiltInRegistries.BLOCK.keySet().stream(), b))
                        .then(palette(c -> run(c, (level, player, session, palette) -> {
                            Block from = BuiltInRegistries.BLOCK.getValue(
                                    net.minecraft.resources.Identifier.parse(StringArgumentType.getString(c, "de")));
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
        Component size = Component.empty();
        if (session.hasSelection()) {
            var box = net.minecraft.world.level.levelgen.structure.BoundingBox.fromCorners(session.first(), session.second());
            size = Component.literal(" (" + box.getXSpan() + " × " + box.getYSpan() + " × " + box.getZSpan() + ")");
        }
        player.sendSystemMessage(Component.translatable(KEY + (first ? "pos1" : "pos2"),
                pos.getX() + " " + pos.getY() + " " + pos.getZ()).append(size).withStyle(ChatFormatting.AQUA));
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
