package com.github.c0c0tier.dungeon_defenders.ambreval;

import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** Les éclats d'ambre des mécaniques d'Ambreval, en attendant les effets de l'Atelier. */
public final class AmbrevalEffects {

    private AmbrevalEffects() {
    }

    public static void amberBurst(ServerLevel level, Vec3 at, int count) {
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.HONEY_BLOCK.defaultBlockState()),
                at.x, at.y, at.z, count, 0.4, 0.4, 0.4, 0.1);
        level.playSound(null, at.x, at.y, at.z, SoundEvents.HONEY_BLOCK_PLACE, SoundSource.HOSTILE, 1.0F, 0.8F);
    }
}
