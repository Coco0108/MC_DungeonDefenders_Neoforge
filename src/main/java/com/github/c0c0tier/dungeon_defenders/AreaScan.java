package com.github.c0c0tier.dungeon_defenders;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;

/**
 * Parcourt une boîte du monde en sautant les sections de 16 blocs entièrement vides : l'éditeur enregistre et nettoie
 * 64 blocs autour de la map, soit des millions de positions presque toutes vides, qu'un balayage bloc par bloc mettrait
 * plusieurs secondes à lire.
 */
public final class AreaScan {

    private AreaScan() {
    }

    /** Appelle {@code action} pour chaque bloc non vide de la boîte (bornes incluses). */
    public static void forEachSolid(ServerLevel level, BlockPos min, BlockPos max, BiConsumer<BlockPos, BlockState> action) {
        int minY = Math.max(min.getY(), level.getMinY());
        int maxY = Math.min(max.getY(), level.getMaxY());
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int chunkX = min.getX() >> 4; chunkX <= max.getX() >> 4; chunkX++) {
            for (int chunkZ = min.getZ() >> 4; chunkZ <= max.getZ() >> 4; chunkZ++) {
                LevelChunk chunk = level.getChunk(chunkX, chunkZ);
                for (int sectionY = minY >> 4; sectionY <= maxY >> 4; sectionY++) {
                    int index = chunk.getSectionIndex(sectionY << 4);
                    if (index < 0 || index >= chunk.getSections().length) {
                        continue;
                    }
                    LevelChunkSection section = chunk.getSection(index);
                    if (section.hasOnlyAir()) {
                        continue;
                    }
                    int fromX = Math.max(min.getX(), chunkX << 4);
                    int toX = Math.min(max.getX(), (chunkX << 4) + 15);
                    int fromZ = Math.max(min.getZ(), chunkZ << 4);
                    int toZ = Math.min(max.getZ(), (chunkZ << 4) + 15);
                    int fromY = Math.max(minY, sectionY << 4);
                    int toY = Math.min(maxY, (sectionY << 4) + 15);
                    for (int x = fromX; x <= toX; x++) {
                        for (int y = fromY; y <= toY; y++) {
                            for (int z = fromZ; z <= toZ; z++) {
                                BlockState state = section.getBlockState(x & 15, y & 15, z & 15);
                                if (!state.isAir()) {
                                    pos.set(x, y, z);
                                    action.accept(pos, state);
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    /** Les blocs à données (spawners, configuration, coffres…) de la boîte, bornes incluses. */
    public static List<BlockEntity> blockEntities(ServerLevel level, BlockPos min, BlockPos max) {
        List<BlockEntity> found = new ArrayList<>();
        for (int chunkX = min.getX() >> 4; chunkX <= max.getX() >> 4; chunkX++) {
            for (int chunkZ = min.getZ() >> 4; chunkZ <= max.getZ() >> 4; chunkZ++) {
                if (!level.hasChunk(chunkX, chunkZ)) {
                    continue;
                }
                for (BlockEntity entity : level.getChunk(chunkX, chunkZ).getBlockEntities().values()) {
                    BlockPos at = entity.getBlockPos();
                    if (at.getX() >= min.getX() && at.getX() <= max.getX() && at.getY() >= min.getY() && at.getY() <= max.getY()
                            && at.getZ() >= min.getZ() && at.getZ() <= max.getZ()) {
                        found.add(entity);
                    }
                }
            }
        }
        return found;
    }

}
