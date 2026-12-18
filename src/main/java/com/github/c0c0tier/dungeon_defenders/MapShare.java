package com.github.c0c0tier.dungeon_defenders;

import com.github.c0c0tier.dungeon_defenders.init.MapDefinition;
import com.github.c0c0tier.dungeon_defenders.init.MapPreviews;
import com.github.c0c0tier.dungeon_defenders.init.MapRegistry;
import com.github.c0c0tier.dungeon_defenders.init.ModBlocks;
import com.mojang.logging.LogUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.util.datafix.DataFixers;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import net.minecraft.world.level.storage.LevelResource;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Stream;

/**
 * Échange de maps sous forme de fichiers {@code .nbt} (commande {@code /dd_map}, mode d'emploi dans
 * doc/08-outil-maps.md) : exporter la map en cours, importer un fichier reçu, créer une map de n'importe quelle taille
 * entre deux coins.
 *
 * <p>Le nom du fichier porte l'identifiant : {@code <pack>__<map>.nbt} désigne {@code <pack>:map/<map>} ; sans
 * « __ », le pack est {@value #DEFAULT_PACK}.
 */
public final class MapShare {

    private static final Logger LOGGER = LogUtils.getLogger();

    public static final String IMPORT_DIR = "dungeon_defenders_import";
    public static final String DEFAULT_PACK = "mes_maps";
    private static final String BACKUP_DIR = "anciennes";
    private static final String SEPARATOR = "__";

    /** Au-delà, la pose fige le jeu trop longtemps ; en hauteur, la map posée à y = 64 sortirait du monde. */
    public static final int MAX_WIDTH = 384;
    public static final int MAX_HEIGHT = 255;

    /**
     * Blocs retirés d'un fichier importé : il peut venir de n'importe quel joueur, et ceux-là exécutent des commandes
     * ou font apparaître des entités arbitraires.
     */
    private static final Set<String> FORBIDDEN_BLOCKS = Set.of("minecraft:command_block", "minecraft:chain_command_block",
            "minecraft:repeating_command_block", "minecraft:structure_block", "minecraft:jigsaw", "minecraft:spawner",
            "minecraft:trial_spawner", "minecraft:test_block", "minecraft:test_instance_block");

    private MapShare() {
    }

    /** Refus à afficher : le message est le suffixe de la clé {@code dungeon_defenders.map_tool.*}. */
    public static final class Refused extends Exception {
        Refused(String reason) {
            super(reason);
        }
    }

    public record Exported(Identifier id, Path file, Vec3i size) {
    }

    /** @param removed blocs interdits retirés ; @param unknown types de blocs que ce jeu ne connaît pas */
    public record Imported(Identifier id, Vec3i size, int removed, List<String> unknown) {
    }

    /** @param hasSpawn faux si la zone n'a pas de marqueur d'arrivée */
    public record Created(Identifier id, Vec3i size, boolean hasSpawn) {
    }

    public static Path exportDir(ServerLevel level) {
        return level.getServer().getServerDirectory().resolve(MapExporter.EXPORT_DIR).toAbsolutePath().normalize();
    }

    public static Path importDir(ServerLevel level) {
        return level.getServer().getServerDirectory().resolve(IMPORT_DIR).toAbsolutePath().normalize();
    }

    /** Écrit la map en cours, telle qu'elle est dans le monde, sans modifier la sauvegarde. */
    public static Exported exportCurrent(ServerLevel level) throws MapSaver.Refused, IOException {
        MapSaver.Snapshot snapshot = MapSaver.snapshot(level);
        Path file = exportDir(level).resolve(fileName(snapshot.id()) + ".nbt");
        if (!StructureTemplateManager.save(file, snapshot.template(), false)) {
            throw new IOException(file.toString());
        }
        var preview = MapPreviews.load(level.getServer(), snapshot.id());
        if (preview.isPresent()) {
            Files.write(file.resolveSibling(fileName(snapshot.id()) + ".png"), preview.get());
        }
        return new Exported(snapshot.id(), file, snapshot.template().getSize());
    }

    private static String fileName(Identifier id) {
        String path = id.getPath();
        if (path.startsWith(MapDefinition.STRUCTURE_PREFIX)) {
            path = path.substring(MapDefinition.STRUCTURE_PREFIX.length());
        }
        return id.getNamespace() + SEPARATOR + path.replace('/', '_');
    }

    /** Les fichiers {@code .nbt} déposés dans le dossier d'import (créé au besoin), par ordre alphabétique. */
    public static List<String> importable(ServerLevel level) throws IOException {
        Path dir = importDir(level);
        Files.createDirectories(dir);
        try (Stream<Path> files = Files.list(dir)) {
            return files.filter(Files::isRegularFile)
                    .map(file -> file.getFileName().toString())
                    .filter(name -> name.toLowerCase(Locale.ROOT).endsWith(".nbt"))
                    .sorted()
                    .toList();
        }
    }

    public static Imported importFile(ServerLevel level, String name) throws Refused, MapSaver.Refused {
        Path dir = importDir(level);
        if (!name.toLowerCase(Locale.ROOT).endsWith(".nbt")) {
            name += ".nbt";
        }
        Path source = dir.resolve(name).normalize();
        if (!dir.equals(source.getParent()) || !Files.isRegularFile(source)) {
            throw new Refused("no_file");
        }
        Identifier id = idOfFile(name);
        if (id == null) {
            throw new Refused("bad_name");
        }
        Sanitized sanitized;
        try {
            CompoundTag raw = NbtIo.readCompressed(source, NbtAccounter.unlimitedHeap());
            // Mise au format actuel avant le tri : un vieux fichier peut ranger autrement ce qu'on retire.
            sanitized = sanitize(DataFixTypes.STRUCTURE.updateToCurrentVersion(DataFixers.getDataFixer(), raw,
                    NbtUtils.getDataVersion(raw, 500)));
        } catch (IOException | RuntimeException exception) {
            LOGGER.warn("Fichier de map illisible : {}", source, exception);
            throw new Refused("unreadable");
        }
        StructureTemplate template = new StructureTemplate();
        template.load(level.holderLookup(Registries.BLOCK), sanitized.tag());
        backup(level, id);
        MapSaver.write(level, id, template);
        Path preview = source.resolveSibling(source.getFileName().toString().replaceFirst("(?i)\\.nbt$", ".png"));
        if (Files.isRegularFile(preview)) {
            try {
                MapPreviews.save(level.getServer(), id, Files.readAllBytes(preview));
            } catch (IOException exception) {
                LOGGER.warn("Aperçu illisible : {}", preview, exception);
            }
        }
        return new Imported(id, template.getSize(), sanitized.removed(), sanitized.unknown());
    }

    /** L'identifiant désigné par un nom de fichier, ou null s'il n'en donne pas de valide. */
    public static @Nullable Identifier idOfFile(String fileName) {
        String name = fileName.toLowerCase(Locale.ROOT).replaceFirst("\\.nbt$", "");
        int cut = name.indexOf(SEPARATOR);
        String pack = cut < 0 ? DEFAULT_PACK : name.substring(0, cut);
        String map = cut < 0 ? name : name.substring(cut + SEPARATOR.length());
        return mapId(pack, map.replaceAll("[^a-z0-9_]+", "_").replaceAll("^_+|_+$", ""));
    }

    /**
     * L'identifiant de map tapé dans une commande : {@code pack:map}. Sans pack (le jeu comprend alors
     * « minecraft »), c'est {@value #DEFAULT_PACK}.
     */
    public static @Nullable Identifier idOfArgument(Identifier typed) {
        String path = typed.getPath();
        if (path.startsWith(MapDefinition.STRUCTURE_PREFIX)) {
            path = path.substring(MapDefinition.STRUCTURE_PREFIX.length());
        }
        return mapId(typed.getNamespace().equals(Identifier.DEFAULT_NAMESPACE) ? DEFAULT_PACK : typed.getNamespace(), path);
    }

    // Volontairement strict : ces deux morceaux deviennent des noms de dossiers et de fichiers.
    private static @Nullable Identifier mapId(String pack, String map) {
        if (!pack.matches("[a-z][a-z0-9_]{1,63}") || pack.equals(Identifier.DEFAULT_NAMESPACE) || !map.matches("[a-z0-9_]{1,64}")) {
            return null;
        }
        return Identifier.fromNamespaceAndPath(pack, MapDefinition.STRUCTURE_PREFIX + map);
    }

    public record Sanitized(CompoundTag tag, int removed, List<String> unknown) {
    }

    /**
     * Vérifie qu'un fichier est une structure de taille posable et en retire ce qui ne doit pas venir d'un fichier reçu :
     * blocs à commandes et générateurs vanilla, entités autres que la décoration, actions au clic dans les textes.
     * Modifie {@code tag}.
     */
    public static Sanitized sanitize(CompoundTag tag) throws Refused {
        ListTag size = tag.getListOrEmpty("size");
        Vec3i box = new Vec3i(size.getIntOr(0, 0), size.getIntOr(1, 0), size.getIntOr(2, 0));
        if (box.getX() < 1 || box.getY() < 1 || box.getZ() < 1) {
            throw new Refused("unreadable");
        }
        if (!fits(box)) {
            throw new Refused("too_big");
        }
        List<ListTag> palettes = new ArrayList<>();
        if (tag.contains("palettes")) {
            ListTag all = tag.getListOrEmpty("palettes");
            for (int i = 0; i < all.size(); i++) {
                palettes.add(all.getListOrEmpty(i));
            }
        } else {
            palettes.add(tag.getListOrEmpty("palette"));
        }
        Set<Integer> forbidden = new HashSet<>();
        Set<String> unknown = new java.util.TreeSet<>();
        for (ListTag palette : palettes) {
            for (int i = 0; i < palette.size(); i++) {
                CompoundTag state = palette.getCompoundOrEmpty(i);
                String name = state.getStringOr("Name", "");
                Identifier block = Identifier.tryParse(name);
                if (block != null && FORBIDDEN_BLOCKS.contains(block.toString())) {
                    forbidden.add(i);
                    state.putString("Name", "minecraft:air");
                    state.remove("Properties");
                } else if (block == null || !BuiltInRegistries.BLOCK.containsKey(block)) {
                    unknown.add(name);
                }
            }
        }
        int removed = 0;
        ListTag blocks = tag.getListOrEmpty("blocks");
        for (int i = 0; i < blocks.size(); i++) {
            CompoundTag block = blocks.getCompoundOrEmpty(i);
            ListTag pos = block.getListOrEmpty("pos");
            if (!BoundingBox.fromCorners(Vec3i.ZERO, box.offset(-1, -1, -1))
                    .isInside(new BlockPos(pos.getIntOr(0, -1), pos.getIntOr(1, -1), pos.getIntOr(2, -1)))) {
                throw new Refused("unreadable");
            }
            if (forbidden.contains(block.getIntOr("state", 0))) {
                block.remove("nbt");
                removed++;
            }
        }
        ListTag decor = new ListTag();
        tag.getListOrEmpty("entities").compoundStream()
                .filter(entity -> MapSaver.DECOR_ENTITIES.contains(entity.getCompoundOrEmpty("nbt").getStringOr("id", "")))
                .forEach(entity -> {
                    entity.getCompoundOrEmpty("nbt").remove("Passengers");
                    decor.add(entity);
                });
        tag.put("entities", decor);
        removeClickActions(tag.getListOrEmpty("blocks"));
        removeClickActions(decor);
        return new Sanitized(tag, removed, List.copyOf(unknown));
    }

    private static void removeClickActions(Tag tag) {
        if (tag instanceof CompoundTag compound) {
            compound.remove("click_event");
            compound.remove("clickEvent");
            compound.keySet().forEach(key -> removeClickActions(compound.get(key)));
        } else if (tag instanceof ListTag list) {
            list.forEach(MapShare::removeClickActions);
        }
    }

    private static boolean fits(Vec3i size) {
        return size.getX() <= MAX_WIDTH && size.getZ() <= MAX_WIDTH && size.getY() <= MAX_HEIGHT;
    }

    /** « Enregistrer sous » : la map en cours devient une nouvelle map, que {@code /dd_save_map} mettra à jour. */
    public static Created saveAs(ServerLevel level, Identifier id) throws Refused, MapSaver.Refused {
        refuseShipped(level, id);
        MapSaver.Snapshot snapshot = MapSaver.snapshot(level);
        backup(level, id);
        MapSaver.write(level, id, snapshot.template());
        MapSaver.adopt(level, id, snapshot.template().getSize());
        return new Created(id, snapshot.template().getSize(), hasSpawn(snapshot.template()));
    }

    /** « Enregistrer sous » depuis le vide de l'éditeur : ce qui a été bâti autour du point de départ devient la map {@code id}. */
    public static Created saveBlankAs(ServerLevel level, Identifier id) throws Refused, MapSaver.Refused {
        refuseShipped(level, id);
        MapSaver.Snapshot snapshot = MapSaver.snapshotBlank(level, id);
        try {
            backup(level, id);
            MapSaver.write(level, id, snapshot.template());
        } catch (Refused | MapSaver.Refused failure) {
            level.setBlockAndUpdate(MapInstance.MAP_POS.below(), ModBlocks.MAP_EDITOR_TABLE.get().defaultBlockState());
            throw failure;
        }
        return new Created(id, snapshot.template().getSize(), hasSpawn(snapshot.template()));
    }

    /** Nouvelle map : la boîte entre deux coins (inclus), bâtie n'importe où dans le monde. */
    public static Created create(ServerLevel level, Identifier id, BlockPos first, BlockPos second)
            throws Refused, MapSaver.Refused {
        refuseShipped(level, id);
        BoundingBox box = BoundingBox.fromCorners(first, second);
        Vec3i size = new Vec3i(box.getXSpan(), box.getYSpan(), box.getZSpan());
        if (!fits(size)) {
            throw new Refused("too_big");
        }
        StructureTemplate template = new StructureTemplate();
        MapSaver.capture(level, template, new BlockPos(box.minX(), box.minY(), box.minZ()), size, null, 0);
        backup(level, id);
        MapSaver.write(level, id, template);
        return new Created(id, size, hasSpawn(template));
    }

    private static boolean hasSpawn(StructureTemplate template) {
        return !template.filterBlocks(BlockPos.ZERO, new StructurePlaceSettings(), ModBlocks.PLAYER_SPAWN.get()).isEmpty();
    }

    // Une map livrée avec un jar ne se remplace pas par une construction sans rapport tapée sous le même nom.
    private static void refuseShipped(ServerLevel level, Identifier id) throws Refused {
        StructureTemplateManager manager = level.getStructureManager();
        if (MapEditorRules.isCampaign(id) || (!MapRegistry.isFromWorld(manager, id) && manager.get(id).isPresent())) {
            throw new Refused("shipped");
        }
    }

    // Avant d'écraser une map de la sauvegarde, sa version précédente est mise de côté.
    private static void backup(ServerLevel level, Identifier id) throws Refused {
        Path file = MapRegistry.worldFile(level.getStructureManager(), id);
        if (!Files.isRegularFile(file)) {
            return;
        }
        String stamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss-SSS"));
        Path copy = level.getServer().getWorldPath(LevelResource.ROOT)
                .resolve("dungeon_defenders").resolve(BACKUP_DIR).resolve(fileName(id) + "_" + stamp + ".nbt");
        try {
            Files.createDirectories(copy.getParent());
            Files.copy(file, copy, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException exception) {
            LOGGER.warn("Copie de secours de la map {} impossible", id, exception);
            throw new Refused("backup");
        }
    }
}
