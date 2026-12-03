package com.github.c0c0tier.dungeon_defenders;

import com.github.c0c0tier.dungeon_defenders.init.ModFluids;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import org.jspecify.annotations.Nullable;

import java.util.Map;

/**
 * Transforme les blocs de décor « eau » des maps (puits_eau, jardins_eau, livrés par l'Atelier) en vraie eau de map
 * (ModFluids) juste après la pose d'une structure. Faite côté mod pour ne jamais toucher aux fichiers de l'Atelier ;
 * si l'Atelier pose un jour le fluide directement dans ses structures, ce remplacement ne trouvera plus rien à faire.
 */
public final class MapWater {

    /** Les blocs de décor qui représentent de l'eau (chemins dans le namespace du mod) et l'eau qui les remplace. */
    private static final Map<String, ModFluids.Liquid> DECOR_BLOCKS =
            Map.of("puits_eau", ModFluids.WELL_WATER, "jardins_eau", ModFluids.MAP_WATER);

    /** @return le nombre de blocs remplacés */
    public static int replaceDecor(ServerLevel level, BlockPos from, Vec3i size) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        int count = 0;
        for (int x = 0; x < size.getX(); x++) {
            for (int y = 0; y < size.getY(); y++) {
                for (int z = 0; z < size.getZ(); z++) {
                    pos.set(from.getX() + x, from.getY() + y, from.getZ() + z);
                    ModFluids.Liquid water = replacement(level.getBlockState(pos).getBlock());
                    if (water != null) {
                        // UPDATE_ALL : le fluide planifie ses ticks et se met à couler.
                        level.setBlock(pos, water.block().defaultBlockState(), Block.UPDATE_ALL);
                        count++;
                    }
                }
            }
        }
        return count;
    }

    private static ModFluids.@Nullable Liquid replacement(Block block) {
        var key = BuiltInRegistries.BLOCK.getKey(block);
        return key.getNamespace().equals(DungeonDefendersMod.MODID) ? DECOR_BLOCKS.get(key.getPath()) : null;
    }

    private MapWater() {
    }
}
