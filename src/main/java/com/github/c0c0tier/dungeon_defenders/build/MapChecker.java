package com.github.c0c0tier.dungeon_defenders.build;

import com.github.c0c0tier.dungeon_defenders.MapInstance;
import com.github.c0c0tier.dungeon_defenders.block.SpawnerBlock;
import com.github.c0c0tier.dungeon_defenders.block.entity.EterniaCrystalBlockEntity;
import com.github.c0c0tier.dungeon_defenders.init.ModAttachments;
import com.github.c0c0tier.dungeon_defenders.init.ModBlocks;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.tags.FluidTags;
import org.jspecify.annotations.Nullable;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Vérifie une map en cours d'édition : y a-t-il un cristal, des apparitions, et un chemin à pied de chacune au cristal ?
 * Un modèle simplifié de la marche d'un monstre (une case de dénivelé vers le haut, jusqu'à trois vers le bas, deux
 * blocs de haut) : un avertissement fort, pas une preuve. Le vrai chemin dépend aussi de l'IA ; les tests de maps du
 * jeu restent la référence.
 */
public final class MapChecker {

    private static final int MAX_NODES = 4_000_000;
    private static final int STEP_UP = 1;
    private static final int STEP_DOWN = 3;

    private MapChecker() {
    }

    /** Résultat : les apparitions trouvées, le cristal, et pour chacune le chemin (vide si bloquée). */
    public record Report(List<BlockPos> spawners, @Nullable BlockPos crystal, Map<BlockPos, List<BlockPos>> paths,
                         boolean truncated, boolean hasPlayerSpawn, boolean hasConfig) {
        public List<BlockPos> blocked() {
            return this.spawners.stream().filter(s -> this.paths.get(s) == null || this.paths.get(s).isEmpty()).toList();
        }
    }

    public static Report check(ServerLevel level) {
        BoundingBox area = area(level);
        List<BlockPos> spawners = new ArrayList<>();
        BlockPos crystal = null;
        boolean config = false;
        for (int cx = area.minX() >> 4; cx <= area.maxX() >> 4; cx++) {
            for (int cz = area.minZ() >> 4; cz <= area.maxZ() >> 4; cz++) {
                LevelChunk chunk = level.getChunkSource().getChunkNow(cx, cz);
                if (chunk == null) {
                    continue;
                }
                for (BlockEntity entity : chunk.getBlockEntities().values()) {
                    BlockPos pos = entity.getBlockPos();
                    if (!area.isInside(pos)) {
                        continue;
                    }
                    config |= entity.getBlockState().is(ModBlocks.MAP_CONFIG.get());
                    if (entity.getBlockState().getBlock() instanceof SpawnerBlock) {
                        spawners.add(pos);
                    } else if (entity instanceof EterniaCrystalBlockEntity && crystal == null) {
                        crystal = pos;
                    }
                }
            }
        }
        Map<BlockPos, List<BlockPos>> paths = new HashMap<>();
        boolean truncated = false;
        if (crystal != null) {
            for (BlockPos spawner : spawners) {
                Search search = new Search(level, area);
                List<BlockPos> path = search.find(spawner, crystal);
                paths.put(spawner, path);
                truncated |= search.truncated;
            }
        }
        return new Report(spawners, crystal, paths, truncated, hasPlayerSpawn(level), config);
    }

    // Le marqueur d'arrivée est retiré du monde à la pose : il compte s'il est dans la structure ou reposé près du départ.
    private static boolean hasPlayerSpawn(ServerLevel level) {
        Identifier id = Identifier.tryParse(level.getData(ModAttachments.CURRENT_MAP));
        if (id != null && !id.getPath().isEmpty()) {
            var template = level.getStructureManager().get(id);
            if (template.isPresent() && !template.get().filterBlocks(BlockPos.ZERO, new StructurePlaceSettings(),
                    ModBlocks.PLAYER_SPAWN.get()).isEmpty()) {
                return true;
            }
        }
        BoundingBox area = area(level);
        int x = MapInstance.MAP_POS.getX();
        int y = MapInstance.MAP_POS.getY();
        int z = MapInstance.MAP_POS.getZ();
        for (BlockPos pos : BlockPos.betweenClosed(Math.max(area.minX(), x - 64), y - 8, Math.max(area.minZ(), z - 64),
                Math.min(area.maxX(), x + 64), y + 48, Math.min(area.maxZ(), z + 64))) {
            if (level.getBlockState(pos).is(ModBlocks.PLAYER_SPAWN.get())) {
                return true;
            }
        }
        return false;
    }

    /** L'emprise de la map posée, ou la zone de l'éditeur autour du point de départ quand c'est le vide. */
    static BoundingBox area(ServerLevel level) {
        var placed = level.getData(ModAttachments.MAP_PLACED_SIZE);
        int sx = placed.getX() > 0 ? placed.getX() : 129;
        int sy = placed.getY() > 0 ? placed.getY() : 129;
        int sz = placed.getZ() > 0 ? placed.getZ() : 129;
        int x = MapInstance.MAP_POS.getX() - sx / 2;
        int z = MapInstance.MAP_POS.getZ() - sz / 2;
        int y = MapInstance.MAP_POS.getY() - 1;
        return new BoundingBox(x, y - 64, z, x + sx, y + sy + 64, z + sz);
    }

    private static final class Search {
        private final ServerLevel level;
        private final BoundingBox area;
        private boolean truncated;

        Search(ServerLevel level, BoundingBox area) {
            this.level = level;
            this.area = area;
        }

        boolean standable(BlockPos pos) {
            if (!this.area.isInside(pos)) {
                return false;
            }
            BlockState feet = this.level.getBlockState(pos);
            BlockState head = this.level.getBlockState(pos.above());
            BlockState ground = this.level.getBlockState(pos.below());
            FluidState fluid = feet.getFluidState();
            return feet.getCollisionShape(this.level, pos).isEmpty() && head.getCollisionShape(this.level, pos.above()).isEmpty()
                    && !ground.getCollisionShape(this.level, pos.below()).isEmpty() && !fluid.is(FluidTags.LAVA);
        }

        /** La case où un monstre se tiendrait pour ce bloc : lui-même, ou la plus proche au-dessus ou au-dessous. */
        @Nullable BlockPos stand(BlockPos near) {
            for (int dy : new int[] {0, 1, 2, -1, -2, 3}) {
                BlockPos candidate = near.above(dy);
                if (standable(candidate)) {
                    return candidate;
                }
            }
            return null;
        }

        List<BlockPos> find(BlockPos from, BlockPos crystal) {
            BlockPos start = stand(from);
            if (start == null) {
                return List.of();
            }
            Map<BlockPos, BlockPos> came = new HashMap<>();
            ArrayDeque<BlockPos> queue = new ArrayDeque<>();
            came.put(start, start);
            queue.add(start);
            while (!queue.isEmpty()) {
                BlockPos at = queue.poll();
                if (Math.abs(at.getX() - crystal.getX()) <= 2 && Math.abs(at.getZ() - crystal.getZ()) <= 2
                        && Math.abs(at.getY() - crystal.getY()) <= 3) {
                    List<BlockPos> path = new ArrayList<>();
                    for (BlockPos step = at; !step.equals(start); step = came.get(step)) {
                        path.add(step);
                    }
                    path.add(start);
                    java.util.Collections.reverse(path);
                    return path;
                }
                if (came.size() > MAX_NODES) {
                    this.truncated = true;
                    return List.of();
                }
                for (Direction direction : Direction.Plane.HORIZONTAL) {
                    for (int dy = STEP_UP; dy >= -STEP_DOWN; dy--) {
                        BlockPos next = at.relative(direction).above(dy);
                        if (came.containsKey(next) || !standable(next)) {
                            continue;
                        }
                        // Monter d'une case demande de la place au-dessus de la case de départ.
                        if (dy > 0 && !this.level.getBlockState(at.above(2)).getCollisionShape(this.level, at.above(2)).isEmpty()) {
                            continue;
                        }
                        came.put(next, at);
                        queue.add(next);
                        break;
                    }
                }
            }
            return List.of();
        }
    }
}
