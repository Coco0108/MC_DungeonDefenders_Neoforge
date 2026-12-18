package com.github.c0c0tier.dungeon_defenders.build;

import com.github.c0c0tier.dungeon_defenders.MapEditorRules;
import com.github.c0c0tier.dungeon_defenders.MapSaver;
import com.github.c0c0tier.dungeon_defenders.MapShare;
import com.github.c0c0tier.dungeon_defenders.init.MapRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockIgnoreProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Comparator;
import java.util.List;

/**
 * La bibliothèque de morceaux : des constructions réutilisables d'une map à l'autre, enregistrées comme structures
 * {@code <pack>:morceau/<nom>}. Ceux d'un joueur ({@code mes_maps}) vivent dans la sauvegarde ; ceux livrés dans le jar
 * ({@code data/<pack>/structure/morceau/}) sont les morceaux de campagne, qu'on pose mais qu'on n'écrase pas.
 * Contrairement à « copier / coller », les coffres, spawners et autres données de blocs sont conservés.
 */
public final class PieceLibrary {

    private static final String PREFIX = "morceau/";

    private PieceLibrary() {
    }

    /** Les morceaux connus, campagne d'abord. */
    public static List<PieceListPayload.Piece> list(ServerLevel level) {
        StructureTemplateManager manager = level.getStructureManager();
        return manager.listTemplates()
                .filter(id -> id.getPath().startsWith(PREFIX))
                .flatMap(id -> manager.get(id).stream().map(template -> {
                    Vec3i size = template.getSize();
                    return new PieceListPayload.Piece(id.toString(), size.getX(), size.getY(), size.getZ(),
                            !MapRegistry.isFromWorld(manager, id));
                }))
                .sorted(Comparator.comparing((PieceListPayload.Piece piece) -> !piece.locked())
                        .thenComparing(PieceListPayload.Piece::id))
                .toList();
    }

    /** La sélection devient le morceau {@code name} ; un morceau du joueur de même nom est remplacé. */
    static Identifier save(ServerLevel level, BuildSession session, String name) throws BuildTools.Refused {
        BoundingBox box = BuildTools.selection(session);
        Identifier slug = MapEditorRules.userMapId(name);
        if (slug == null) {
            throw new BuildTools.Refused("piece_bad_name");
        }
        Identifier id = slug.withPath(PREFIX + slug.getPath().substring(slug.getPath().lastIndexOf('/') + 1));
        StructureTemplateManager manager = level.getStructureManager();
        if (!MapRegistry.isFromWorld(manager, id) && manager.get(id).isPresent()) {
            throw new BuildTools.Refused("piece_locked");
        }
        StructureTemplate template = new StructureTemplate();
        MapSaver.capture(level, template, new BlockPos(box.minX(), box.minY(), box.minZ()),
                new Vec3i(box.getXSpan(), box.getYSpan(), box.getZSpan()), null, 0);
        try {
            MapSaver.write(level, id, template);
        } catch (MapSaver.Refused refused) {
            throw new BuildTools.Refused("piece_failed");
        }
        return id;
    }

    /**
     * Pose un morceau, centré sur le bloc visé (ou aux pieds du joueur), sans son air. La pose s'annule comme les autres
     * opérations et laisse la sélection autour du morceau, pour le déplacer ou le répéter aussitôt.
     */
    static int place(ServerPlayer player, BuildSession session, Identifier id, Rotation rotation, Mirror mirror)
            throws BuildTools.Refused {
        ServerLevel level = player.level().getServer().overworld();
        StructureTemplate template = piece(level, id);
        StructurePlaceSettings settings = new StructurePlaceSettings().setRotation(rotation).setMirror(mirror)
                .addProcessor(BlockIgnoreProcessor.STRUCTURE_AND_AIR);
        BlockPos at = player.pick(64.0D, 0.0F, false) instanceof net.minecraft.world.phys.BlockHitResult hit
                && hit.getType() == net.minecraft.world.phys.HitResult.Type.BLOCK
                ? hit.getBlockPos().relative(hit.getDirection()) : player.blockPosition();
        BoundingBox around = template.getBoundingBox(settings, BlockPos.ZERO);
        BlockPos origin = at.offset(-around.minX() - around.getXSpan() / 2, -around.minY(),
                -around.minZ() - around.getZSpan() / 2);
        BoundingBox box = template.getBoundingBox(settings, origin);
        int changed = BuildTools.record(level, session, box,
                () -> template.placeInWorld(level, origin, origin, settings, level.getRandom(), BuildTools.FLAGS));
        session.setFirst(new BlockPos(box.minX(), box.minY(), box.minZ()));
        session.setSecond(new BlockPos(box.maxX(), box.maxY(), box.maxZ()));
        return changed;
    }

    static void delete(ServerLevel level, Identifier id) throws BuildTools.Refused {
        requireOwn(level, id);
        if (!MapRegistry.delete(level.getStructureManager(), id)) {
            throw new BuildTools.Refused("piece_failed");
        }
    }

    /** Copie le fichier d'un morceau du joueur dans le dossier d'export, pour le partager ou le livrer avec le mod. */
    static Path export(ServerLevel level, Identifier id) throws BuildTools.Refused {
        requireOwn(level, id);
        Path target = MapShare.exportDir(level)
                .resolve(id.getNamespace() + "__" + id.getPath().replace('/', '_') + ".nbt");
        try {
            Files.createDirectories(target.getParent());
            Files.copy(MapRegistry.worldFile(level.getStructureManager(), id), target, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException exception) {
            throw new BuildTools.Refused("piece_failed");
        }
        return target;
    }

    private static StructureTemplate piece(ServerLevel level, Identifier id) throws BuildTools.Refused {
        if (!id.getPath().startsWith(PREFIX)) {
            throw new BuildTools.Refused("piece_unknown");
        }
        return level.getStructureManager().get(id).orElseThrow(() -> new BuildTools.Refused("piece_unknown"));
    }

    private static void requireOwn(ServerLevel level, Identifier id) throws BuildTools.Refused {
        piece(level, id);
        if (!MapRegistry.isFromWorld(level.getStructureManager(), id)) {
            throw new BuildTools.Refused("piece_locked");
        }
    }
}
