package com.github.c0c0tier.dungeon_defenders;

import com.github.c0c0tier.dungeon_defenders.init.ModFluids;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Set;

/**
 * Transforme les blocs de décor « eau » des maps (puits_eau, jardins_eau, livrés par l'Atelier) en vraie eau de map
 * (ModFluids) juste après la pose d'une structure. Faite côté mod pour ne jamais toucher aux fichiers de l'Atelier ;
 * si l'Atelier pose un jour le fluide directement dans ses structures, ce remplacement ne trouvera plus rien à faire.
 */
public final class MapWater {

    /** Chemins (dans le namespace du mod) des blocs de décor qui représentent de l'eau. */
    static final Set<String> DECOR_BLOCKS = Set.of("puits_eau", "jardins_eau");

    /** @return le nombre de blocs remplacés */
    public static int replaceDecor(ServerLevel level, BlockPos from, Vec3i size) {
        BlockState water = ModFluids.MAP_WATER_BLOCK.get().defaultBlockState();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        int count = 0;
        for (int x = 0; x < size.getX(); x++) {
            for (int y = 0; y < size.getY(); y++) {
                for (int z = 0; z < size.getZ(); z++) {
                    pos.set(from.getX() + x, from.getY() + y, from.getZ() + z);
                    if (isDecorWater(level.getBlockState(pos).getBlock())) {
                        // UPDATE_ALL : le fluide planifie ses ticks et se met à couler.
                        level.setBlock(pos, water, Block.UPDATE_ALL);
                        count++;
                    }
                }
            }
        }
        return count;
    }

    static boolean isDecorWater(Block block) {
        var key = BuiltInRegistries.BLOCK.getKey(block);
        return key.getNamespace().equals(com.github.c0c0tier.dungeon_defenders.DungeonDefendersMod.MODID)
                && DECOR_BLOCKS.contains(key.getPath());
    }

    private MapWater() {
    }
}
