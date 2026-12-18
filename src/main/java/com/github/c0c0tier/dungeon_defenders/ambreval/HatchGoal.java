package com.github.c0c0tier.dungeon_defenders.ambreval;

import com.github.c0c0tier.dungeon_defenders.atelier.AtelierMonster;
import com.github.c0c0tier.dungeon_defenders.init.EnemyBehavior;
import com.github.c0c0tier.dungeon_defenders.init.EnemyDefinition;
import com.github.c0c0tier.dungeon_defenders.init.EnemyRegistry;
import com.github.c0c0tier.dungeon_defenders.init.PhaseTransitions;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.block.Blocks;

import java.util.EnumSet;

/**
 * La Chrysalide d'ambre : pas tuée à temps, elle éclot. Elle s'arrête, joue {@code eclosion}, puis laisse place à
 * {@code count} monstres {@code into} ; la vague les attend (elle-même disparaît sans compter comme tuée).
 * L'instant de sa naissance est gardé dans le monstre : un rechargement de chunk ne remet pas le compte à zéro.
 */
public final class HatchGoal extends Goal {

    private static final String BORN = "AmbrevalBorn";
    /** Durée du geste d'éclosion avant que les monstres sortent. */
    private static final int HATCH_ANIMATION_TICKS = 20;

    private final PathfinderMob mob;
    private final EnemyBehavior.Hatching settings;
    private int hatchingFor = -1;

    public HatchGoal(PathfinderMob mob, EnemyBehavior.Hatching settings) {
        this.mob = mob;
        this.settings = settings;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
    }

    @Override
    public boolean canUse() {
        long now = this.mob.level().getGameTime();
        var data = this.mob.getPersistentData();
        if (!data.contains(BORN)) {
            data.putLong(BORN, now);
        }
        return now - data.getLongOr(BORN, now) >= this.settings.hatchTicks();
    }

    @Override
    public boolean canContinueToUse() {
        return this.mob.isAlive();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void start() {
        this.hatchingFor = 0;
        this.mob.getNavigation().stop();
        if (this.mob instanceof AtelierMonster atelier) {
            atelier.playAnimation("eclosion");
        }
    }

    @Override
    public void tick() {
        if (!(this.mob.level() instanceof ServerLevel level)) {
            return;
        }
        this.mob.getNavigation().stop();
        if (++this.hatchingFor % 5 == 0) {
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.HONEY_BLOCK.defaultBlockState()),
                    this.mob.getX(), this.mob.getY() + this.mob.getBbHeight() / 2, this.mob.getZ(), 6, 0.3, 0.3, 0.3, 0.05);
        }
        if (this.hatchingFor < HATCH_ANIMATION_TICKS) {
            return;
        }
        EnemyDefinition into = EnemyRegistry.byId(this.settings.into());
        int born = 0;
        if (into != null) {
            for (int i = 0; i < this.settings.count(); i++) {
                if (into.spawn(level, this.settings.into(), this.mob.blockPosition()) != null) {
                    born++;
                }
            }
        }
        // Elle disparaît sans mourir (ni butin, ni XP, ni « tué ») : la vague attend ses petits à sa place.
        PhaseTransitions.addWaveEnemies(level, born - 1);
        this.mob.discard();
    }
}
