package com.github.c0c0tier.dungeon_defenders.ambreval;

import com.github.c0c0tier.dungeon_defenders.init.EnemyBehavior;
import com.github.c0c0tier.dungeon_defenders.init.EnemyDefinition;
import com.github.c0c0tier.dungeon_defenders.init.EnemyRegistry;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Mob;

/**
 * Un monstre figé dans l'ambre par la Résinière (Coulée d'ambre, gouge, Racine-piège) : il ne bouge plus et ne frappe
 * plus jusqu'à la fin ({@link com.github.c0c0tier.dungeon_defenders.entity.ai.AnimatedAttacker#strike} le refuse). Un
 * boss ne se fige jamais.
 */
public final class AmberFreeze {

    private static final String UNTIL = "AmberFrozenUntil";
    private static final int ROOT_AMPLIFIER = 9;

    private AmberFreeze() {
    }

    public static boolean isBoss(Mob mob) {
        return EnemyRegistry.definitionFor(mob).map(EnemyDefinition::behavior)
                .filter(EnemyBehavior.AmberBoss.class::isInstance).isPresent();
    }

    /** Fige {@code mob} pendant {@code ticks}. Faux pour un boss, qui ne se fige pas. */
    public static boolean freeze(Mob mob, int ticks) {
        if (isBoss(mob) || !(mob.level() instanceof ServerLevel level)) {
            return false;
        }
        long until = Math.max(mob.getPersistentData().getLongOr(UNTIL, 0L), level.getGameTime() + ticks);
        mob.getPersistentData().putLong(UNTIL, until);
        mob.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, ticks, ROOT_AMPLIFIER, false, false), null);
        mob.getNavigation().stop();
        level.sendParticles(ParticleTypes.WAX_ON, mob.getX(), mob.getY() + mob.getBbHeight() / 2, mob.getZ(),
                10, 0.3D, 0.4D, 0.3D, 0.0D);
        return true;
    }

    public static boolean isFrozen(Mob mob) {
        return mob.level().getGameTime() < mob.getPersistentData().getLongOr(UNTIL, 0L);
    }
}
