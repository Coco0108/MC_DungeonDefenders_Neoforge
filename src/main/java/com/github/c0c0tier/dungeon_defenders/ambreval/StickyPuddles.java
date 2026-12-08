package com.github.c0c0tier.dungeon_defenders.ambreval;

import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * Les flaques de sève qui ralentissent les monstres (jamais les joueurs) : celle que laisse un Résinier figé à sa mort.
 * Juste en mémoire, comme les bonus des tours : elles durent quelques secondes.
 */
public final class StickyPuddles {

    private record Puddle(ServerLevel level, Vec3 center, double radius, long until, int slowness) {
    }

    private static final List<Puddle> PUDDLES = new ArrayList<>();

    private StickyPuddles() {
    }

    public static void add(ServerLevel level, Vec3 center, double radius, int ticks, int slowness) {
        PUDDLES.add(new Puddle(level, center, radius, level.getGameTime() + ticks, slowness));
    }

    /** Appelé à chaque tick serveur du monde. */
    public static void tick(ServerLevel level) {
        if (PUDDLES.isEmpty()) {
            return;
        }
        long now = level.getGameTime();
        PUDDLES.removeIf(puddle -> puddle.level() == level && now >= puddle.until());
        if (now % 5 != 0) {
            return;
        }
        for (Puddle puddle : PUDDLES) {
            if (puddle.level() != level) {
                continue;
            }
            Vec3 c = puddle.center();
            double r = puddle.radius();
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.HONEY_BLOCK.defaultBlockState()),
                    c.x, c.y + 0.1, c.z, 3, r / 2, 0.05, r / 2, 0.0);
            for (Monster monster : level.getEntitiesOfClass(Monster.class, new AABB(c, c).inflate(r, 1.0, r),
                    monster -> monster.position().distanceToSqr(c.x, monster.getY(), c.z) <= r * r)) {
                monster.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 10, puddle.slowness(), false, false));
            }
        }
    }
}
