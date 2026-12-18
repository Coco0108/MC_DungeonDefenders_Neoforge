package com.github.c0c0tier.dungeon_defenders.ambreval;

import com.github.c0c0tier.dungeon_defenders.block.entity.AbstractTowerBlockEntity;
import com.github.c0c0tier.dungeon_defenders.block.entity.TowerScan;
import com.github.c0c0tier.dungeon_defenders.entity.ai.AnimatedAttacker;
import com.github.c0c0tier.dungeon_defenders.init.EnemyBehavior;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import java.util.Comparator;
import java.util.EnumSet;

/**
 * Le Résinier figé : une tour à {@code seekRange} blocs de lui le détourne du cristal. Il va la toucher (son coup,
 * animation {@code attack}) et la fige {@code freezeTicks}, puis reprend sa route ; il recommence après
 * {@code cooldownTicks}. Une tour déjà figée ne l'intéresse pas.
 */
public final class FreezeTowerGoal extends Goal {

    private static final double REACH = 2.5D;
    /** Au-delà, il renonce (tour inaccessible) et reprend sa route jusqu'au prochain essai. */
    private static final int GIVE_UP_TICKS = 160;

    private final PathfinderMob mob;
    private final EnemyBehavior.TowerFreezer settings;
    private @Nullable AbstractTowerBlockEntity target;
    private long nextTry;
    private int ticks;

    public FreezeTowerGoal(PathfinderMob mob, EnemyBehavior.TowerFreezer settings) {
        this.mob = mob;
        this.settings = settings;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (!(this.mob.level() instanceof ServerLevel level) || level.getGameTime() < this.nextTry || this.mob.tickCount % 10 >= 2) {
            return false;
        }
        Vec3 here = this.mob.position();
        this.target = TowerScan.towersNear(level, here, this.settings.seekRange()).stream()
                .filter(tower -> !tower.isDisabled())
                .min(Comparator.comparingDouble(tower -> Vec3.atCenterOf(tower.getBlockPos()).distanceToSqr(here)))
                .orElse(null);
        return this.target != null;
    }

    @Override
    public boolean canContinueToUse() {
        return this.target != null && !this.target.isRemoved() && !this.target.isDisabled() && this.ticks < GIVE_UP_TICKS;
    }

    @Override
    public void start() {
        this.ticks = 0;
    }

    @Override
    public void stop() {
        this.target = null;
        this.mob.getNavigation().stop();
        if (this.mob.level() instanceof ServerLevel level) {
            this.nextTry = level.getGameTime() + 40;
        }
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        AbstractTowerBlockEntity tower = this.target;
        if (tower == null || !(this.mob.level() instanceof ServerLevel level)) {
            return;
        }
        this.ticks++;
        Vec3 center = Vec3.atCenterOf(tower.getBlockPos());
        this.mob.getLookControl().setLookAt(center);
        if (this.mob.position().distanceTo(center) > REACH) {
            if (this.ticks % 10 == 1) {
                this.mob.getNavigation().moveTo(center.x, center.y, center.z, 1.0D);
            }
            return;
        }
        this.mob.getNavigation().stop();
        boolean started = AnimatedAttacker.strike(this.mob, () -> {
            if (!tower.isRemoved()) {
                tower.freeze(level, this.settings.freezeTicks());
                AmbrevalEffects.amberBurst(level, center, 20);
            }
        });
        if (started) {
            this.nextTry = level.getGameTime() + this.settings.cooldownTicks();
            this.target = null;
        }
    }
}
