package com.github.c0c0tier.dungeon_defenders;

import com.github.c0c0tier.dungeon_defenders.init.MapDefinition;
import com.github.c0c0tier.dungeon_defenders.init.MapRegistry;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.logging.LogUtils;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.IdentifierArgument;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import org.slf4j.Logger;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

// /dd_map : l'outil de maps des créateurs (mode d'emploi : doc/08-outil-maps.md).
// - charger <map>              pose une map, quelle que soit sa taille (comme l'écran de choix) ;
// - exporter                   écrit la map en cours en un seul .nbt ;
// - importer [fichier]         ajoute au monde les fichiers déposés dans le dossier d'import ;
// - creer <nom> <coin> <coin>  nouvelle map à partir d'une zone ;
// - enregistrer_sous <nom>     copie de la map en cours sous un nouveau nom.
@EventBusSubscriber(modid = DungeonDefendersMod.MODID)
public class MapCommands {

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String KEY = "dungeon_defenders.map_tool.";

    @SubscribeEvent
    static void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("dd_map")
                .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                .then(Commands.literal("charger")
                        .then(Commands.argument("map", IdentifierArgument.id())
                                .suggests((context, builder) -> SharedSuggestionProvider.suggestResource(
                                        MapRegistry.discover(context.getSource().getServer().overworld()).stream()
                                                .map(MapDefinition::structureId), builder))
                                .executes(MapCommands::load)))
                .then(Commands.literal("exporter").executes(MapCommands::export))
                .then(Commands.literal("importer")
                        .executes(context -> importFiles(context, null))
                        .then(Commands.argument("fichier", StringArgumentType.greedyString())
                                .suggests((context, builder) -> {
                                    try {
                                        return SharedSuggestionProvider.suggest(
                                                MapShare.importable(context.getSource().getServer().overworld()), builder);
                                    } catch (IOException exception) {
                                        return builder.buildFuture();
                                    }
                                })
                                .executes(context -> importFiles(context, StringArgumentType.getString(context, "fichier")))))
                .then(Commands.literal("creer")
                        .then(Commands.argument("nom", IdentifierArgument.id())
                                .then(Commands.argument("coin1", BlockPosArgument.blockPos())
                                        .then(Commands.argument("coin2", BlockPosArgument.blockPos())
                                                .executes(MapCommands::create)))))
                .then(Commands.literal("enregistrer_sous")
                        .then(Commands.argument("nom", IdentifierArgument.id())
                                .executes(MapCommands::saveAs))));
    }

    private static int load(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();
        ServerLevel level = source.getServer().overworld();
        Identifier id = IdentifierArgument.getId(context, "map");
        var map = MapRegistry.find(level, id);
        if (map.isEmpty()) {
            return fail(source, "unknown_map");
        }
        MapInstance.startGame(level, map.get());
        source.sendSuccess(() -> Component.translatable(KEY + "loaded", id.toString()), true);
        return 1;
    }

    private static int export(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();
        try {
            MapShare.Exported exported = MapShare.exportCurrent(source.getServer().overworld());
            source.sendSuccess(() -> Component.translatable(KEY + "exported", exported.id().toString(),
                    sizeText(exported.size()), path(exported.file())), true);
            return 1;
        } catch (MapSaver.Refused refused) {
            source.sendFailure(Component.translatable("dungeon_defenders.save_map." + refused.getMessage()));
            return 0;
        } catch (IOException failure) {
            LOGGER.warn("Export de la map impossible", failure);
            return fail(source, "export_failed");
        }
    }

    private static int importFiles(CommandContext<CommandSourceStack> context, String file) {
        CommandSourceStack source = context.getSource();
        ServerLevel level = source.getServer().overworld();
        List<String> files;
        try {
            files = file != null ? List.of(file) : MapShare.importable(level);
        } catch (IOException failure) {
            LOGGER.warn("Dossier d'import illisible", failure);
            return fail(source, "unreadable");
        }
        if (files.isEmpty()) {
            source.sendFailure(Component.translatable(KEY + "nothing", path(MapShare.importDir(level))));
            return 0;
        }
        int done = 0;
        for (String name : files) {
            try {
                MapShare.Imported imported = MapShare.importFile(level, name);
                done++;
                source.sendSuccess(() -> Component.translatable(KEY + "imported", name, imported.id().toString(),
                        sizeText(imported.size())), true);
                if (imported.removed() > 0) {
                    source.sendSuccess(() -> Component.translatable(KEY + "removed", imported.removed()), false);
                }
                if (!imported.unknown().isEmpty()) {
                    String unknown = String.join(", ", imported.unknown().stream().limit(8).toList());
                    source.sendSuccess(() -> Component.translatable(KEY + "unknown_blocks", imported.unknown().size(), unknown), false);
                }
            } catch (MapShare.Refused refused) {
                source.sendFailure(Component.literal(name + " : ").append(Component.translatable(KEY + refused.getMessage())));
            } catch (MapSaver.Refused refused) {
                source.sendFailure(Component.translatable("dungeon_defenders.save_map." + refused.getMessage()));
            }
        }
        return done;
    }

    private static int create(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();
        Identifier id = MapShare.idOfArgument(IdentifierArgument.getId(context, "nom"));
        if (id == null) {
            return fail(source, "bad_name");
        }
        try {
            return report(source, MapShare.create(source.getLevel(), id,
                    BlockPosArgument.getBlockPos(context, "coin1"), BlockPosArgument.getBlockPos(context, "coin2")));
        } catch (MapShare.Refused refused) {
            return fail(source, refused.getMessage());
        } catch (MapSaver.Refused refused) {
            source.sendFailure(Component.translatable("dungeon_defenders.save_map." + refused.getMessage()));
            return 0;
        }
    }

    private static int saveAs(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();
        Identifier id = MapShare.idOfArgument(IdentifierArgument.getId(context, "nom"));
        if (id == null) {
            return fail(source, "bad_name");
        }
        try {
            return report(source, MapShare.saveAs(source.getServer().overworld(), id));
        } catch (MapShare.Refused refused) {
            return fail(source, refused.getMessage());
        } catch (MapSaver.Refused refused) {
            source.sendFailure(Component.translatable("dungeon_defenders.save_map." + refused.getMessage()));
            return 0;
        }
    }

    private static int report(CommandSourceStack source, MapShare.Created created) {
        source.sendSuccess(() -> Component.translatable(KEY + "created", created.id().toString(), sizeText(created.size())), true);
        if (!created.hasSpawn()) {
            source.sendSuccess(() -> Component.translatable(KEY + "no_spawn").withStyle(ChatFormatting.YELLOW), false);
        }
        return 1;
    }

    private static int fail(CommandSourceStack source, String key) {
        source.sendFailure(Component.translatable(KEY + key));
        return 0;
    }

    private static String sizeText(net.minecraft.core.Vec3i size) {
        return size.getX() + " × " + size.getY() + " × " + size.getZ();
    }

    // Un clic copie le chemin : le jeu n'autorise pas un message du serveur à ouvrir un fichier.
    private static Component path(Path path) {
        String text = path.toString();
        return Component.literal(text).withStyle(style -> style.withUnderlined(true)
                .withClickEvent(new ClickEvent.CopyToClipboard(text))
                .withHoverEvent(new HoverEvent.ShowText(Component.translatable(KEY + "copy"))));
    }
}
