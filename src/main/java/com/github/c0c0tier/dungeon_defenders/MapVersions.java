package com.github.c0c0tier.dungeon_defenders;

import com.github.c0c0tier.dungeon_defenders.build.VersionListPayload;
import com.github.c0c0tier.dungeon_defenders.init.GamePhase;
import com.github.c0c0tier.dungeon_defenders.init.ModAttachments;
import com.github.c0c0tier.dungeon_defenders.init.ModBlocks;
import com.mojang.logging.LogUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.storage.LevelResource;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * Les versions d'une map en cours d'édition : une copie automatique toutes les {@link #AUTOSAVE_TICKS}, une avant chaque
 * action qui efface la construction (changer de base, nouvelle map vide, quitter, lancer une partie, restaurer), et une
 * à la demande. Rangées dans {@code <monde>/dungeon_defenders/versions/<map>/}, jamais dans les maps elles-mêmes : une
 * sauvegarde automatique n'écrase donc rien, et une base de campagne se sauvegarde aussi. Une copie identique à la
 * précédente n'est pas gardée ; au-delà de {@link #KEEP}, les plus anciennes partent.
 */
@EventBusSubscriber(modid = com.github.c0c0tier.dungeon_defenders.DungeonDefendersMod.MODID)
public final class MapVersions {

    private static final Logger LOGGER = LogUtils.getLogger();
    /** Cinq minutes. */
    private static final int AUTOSAVE_TICKS = 6000;
    private static final int KEEP = 30;
    private static final Pattern FILE = Pattern.compile("\\d{8}-\\d{6}_[a-z_]{1,20}\\.nbt");
    private static final DateTimeFormatter STAMP = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss");

    private MapVersions() {
    }

    /** Raison d'une copie : suffixe du nom de fichier, et clé de langue {@code dungeon_defenders.versions.reason.<suffixe>}. */
    public static final String AUTO = "auto";
    public static final String MANUAL = "manuel";
    public static final String BEFORE = "avant";

    @SubscribeEvent
    static void onServerTick(ServerTickEvent.Post event) {
        if (event.getServer().getTickCount() % AUTOSAVE_TICKS != 0) {
            return;
        }
        ServerLevel level = event.getServer().overworld();
        if (level != null && MapEditor.isEditing(level) && event.getServer().getPlayerList().getPlayers().stream().anyMatch(MapEditor::canBuild)) {
            keep(level, AUTO);
        }
    }

    @SubscribeEvent
    static void onServerStopping(ServerStoppingEvent event) {
        ServerLevel level = event.getServer().overworld();
        if (level != null && MapEditor.isEditing(level)) {
            keep(level, AUTO);
        }
    }

    /** Copie la construction actuelle si l'éditeur est ouvert et qu'elle a changé. Vrai si une version a été écrite. */
    public static boolean keep(ServerLevel level, String reason) {
        if (!MapEditor.isEditing(level) || GamePhase.of(level) != GamePhase.TAVERN) {
            return false;
        }
        try {
            StructureTemplate template = current(level);
            if (template == null) {
                return false;
            }
            CompoundTag tag = template.save(new CompoundTag());
            Path folder = folder(level);
            Files.createDirectories(folder);
            List<Path> existing = files(folder);
            if (!existing.isEmpty() && sameContent(existing.getFirst(), tag)) {
                return false;
            }
            NbtIo.writeCompressed(tag, folder.resolve(LocalDateTime.now().format(STAMP) + "_" + reason + ".nbt"));
            List<Path> all = files(folder);
            for (int i = KEEP; i < all.size(); i++) {
                Files.deleteIfExists(all.get(i));
            }
            return true;
        } catch (IOException | MapSaver.Refused exception) {
            LOGGER.warn("Copie de la map en cours impossible", exception);
            return false;
        }
    }

    /** La construction actuelle : la map posée (avec les ajouts autour d'elle), ou ce qui est bâti dans le vide. Null si vide. */
    private static @Nullable StructureTemplate current(ServerLevel level) throws MapSaver.Refused {
        if (!level.getData(ModAttachments.CURRENT_MAP).isEmpty()) {
            return MapSaver.snapshot(level).template();
        }
        StructureTemplate template = new StructureTemplate();
        MapSaver.capture(level, template, MapInstance.MAP_POS.below(), new Vec3i(1, 1, 1), null,
                MapInstance.EDITOR_BLANK_RADIUS, List.of(Blocks.AIR, ModBlocks.MAP_EDITOR_TABLE.get()));
        return template.save(new CompoundTag()).getListOrEmpty("blocks").isEmpty() ? null : template;
    }

    private static boolean sameContent(Path file, CompoundTag tag) {
        try {
            return tag.equals(NbtIo.readCompressed(file, NbtAccounter.unlimitedHeap()));
        } catch (IOException exception) {
            return false;
        }
    }

    private static Path folder(ServerLevel level) {
        String map = level.getData(ModAttachments.CURRENT_MAP);
        String name = map.isEmpty() ? "_vide" : map.replace(':', '_').replace('/', '_');
        return level.getServer().getWorldPath(LevelResource.ROOT).resolve("dungeon_defenders").resolve("versions").resolve(name);
    }

    /** Les fichiers de versions d'un dossier, la plus récente d'abord. */
    private static List<Path> files(Path folder) throws IOException {
        if (!Files.isDirectory(folder)) {
            return List.of();
        }
        try (Stream<Path> stream = Files.list(folder)) {
            return stream.filter(file -> FILE.matcher(file.getFileName().toString()).matches())
                    .sorted(Comparator.comparing((Path file) -> file.getFileName().toString()).reversed()).toList();
        }
    }

    public static List<VersionListPayload.Version> list(ServerLevel level) {
        List<VersionListPayload.Version> versions = new ArrayList<>();
        try {
            for (Path file : files(folder(level))) {
                String name = file.getFileName().toString();
                versions.add(new VersionListPayload.Version(name, name.substring(0, 15), name.substring(16, name.length() - 4)));
            }
        } catch (IOException exception) {
            LOGGER.warn("Liste des versions illisible", exception);
        }
        return versions;
    }

    /** Lit une version (nom de fichier vérifié : jamais de chemin fourni par le client). Null si introuvable. */
    static @Nullable StructureTemplate read(ServerLevel level, String fileName) {
        if (!FILE.matcher(fileName).matches()) {
            return null;
        }
        Path file = folder(level).resolve(fileName);
        try {
            if (!Files.isRegularFile(file)) {
                return null;
            }
            StructureTemplate template = new StructureTemplate();
            template.load(level.holderLookup(Registries.BLOCK), NbtIo.readCompressed(file, NbtAccounter.unlimitedHeap()));
            return template;
        } catch (IOException | RuntimeException exception) {
            LOGGER.warn("Version {} illisible", fileName, exception);
            return null;
        }
    }

    public static void send(ServerPlayer player) {
        player.connection.send(new VersionListPayload(list(player.level().getServer().overworld())).toVanillaClientbound());
    }
}
