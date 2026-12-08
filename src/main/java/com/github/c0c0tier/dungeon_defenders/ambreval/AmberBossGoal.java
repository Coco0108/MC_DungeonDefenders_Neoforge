package com.github.c0c0tier.dungeon_defenders.ambreval;

import com.github.c0c0tier.dungeon_defenders.atelier.AtelierMonster;
import com.github.c0c0tier.dungeon_defenders.block.entity.AbstractTowerBlockEntity;
import com.github.c0c0tier.dungeon_defenders.block.entity.TowerScan;
import com.github.c0c0tier.dungeon_defenders.init.EnemyBehavior;
import com.github.c0c0tier.dungeon_defenders.init.EnemyDefinition;
import com.github.c0c0tier.dungeon_defenders.init.EnemyRegistry;
import com.github.c0c0tier.dungeon_defenders.init.PhaseTransitions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;

/**
 * Le Scarabée-Reliquaire, boss d'Ambreval. Ne prend aucun drapeau : il tourne à côté de la marche vers le cristal.
 *
 * <ul>
 *   <li>Phase 1 : il crache sur la tour la plus proche (rôle {@code crachat}) ; les tours autour de l'impact tirent
 *       deux fois moins vite un moment. Il appelle des Chrysalides (rôle {@code invocation}).</li>
 *   <li>Sous la moitié de ses PV : {@code transition} (la carapace éclate, invulnérable le temps du geste), puis il
 *       avance par bonds le long de son chemin (rôle {@code saut}) ; jamais par-dessus un mur.</li>
 * </ul>
 * La barre de boss est tenue par {@link AmbrevalBossBars}.
 */
public final class AmberBossGoal extends Goal {

    private static final String PHASE = "AmbrevalPhase";
    private static final int SPIT_DELAY_TICKS = 15;
    private static final int TRANSITION_TICKS = 40;
    private static final double SPIT_RANGE = 12.0D;
    private static final double SPIT_SPLASH = 3.0D;
    private static final double LEAP_RANGE = 8.0D;
    private static final int LEAP_MAX_RISE = 3;

    private final PathfinderMob mob;
    private final EnemyBehavior.AmberBoss settings;
    private long nextSpit;
    private long nextCall;
    private long nextLeap;
    private long spitAt = -1;
    private Vec3 spitTarget = Vec3.ZERO;
    private long transitionEnds = -1;

    public AmberBossGoal(PathfinderMob mob, EnemyBehavior.AmberBoss settings) {
        this.mob = mob;
        this.settings = settings;
        setFlags(EnumSet.noneOf(Flag.class));
    }

    private int phase() {
        return this.mob.getPersistentData().getIntOr(PHASE, 1);
    }

    @Override
    public boolean canUse() {
        return this.mob.isAlive();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void start() {
        if (this.mob instanceof AtelierMonster atelier) {
            atelier.setSecondStance(phase() == 2);
        }
        // Son entrée en scène (il sort de l'ambre), une seule fois.
        if (!this.mob.getPersistentData().getBooleanOr("AmbrevalArrived", false)) {
            this.mob.getPersistentData().putBoolean("AmbrevalArrived", true);
            play("spawn");
        }
        if (this.mob.level() instanceof ServerLevel level) {
            long now = level.getGameTime();
            this.nextSpit = now + this.settings.spitIntervalTicks() / 2;
            this.nextCall = now + this.settings.callIntervalTicks();
            this.nextLeap = now + this.settings.leapIntervalTicks();
        }
    }

    @Override
    public void tick() {
        if (!(this.mob.level() instanceof ServerLevel level)) {
            return;
        }
        AmbrevalBossBars.update(level, this.mob);
        long now = level.getGameTime();

        if (this.transitionEnds >= 0) {
            this.mob.getNavigation().stop();
            if (now >= this.transitionEnds) {
                this.transitionEnds = -1;
                this.mob.setInvulnerable(false);
                if (this.mob instanceof AtelierMonster atelier) {
                    atelier.setSecondStance(true);
                }
                this.nextLeap = now + 20;
            }
            return;
        }
        if (phase() == 1 && this.mob.getHealth() <= this.mob.getMaxHealth() / 2) {
            this.mob.getPersistentData().putInt(PHASE, 2);
            this.mob.setInvulnerable(true);
            this.transitionEnds = now + TRANSITION_TICKS;
            play("transition");
            AmbrevalEffects.amberBurst(level, this.mob.position().add(0, this.mob.getBbHeight() / 2, 0), 60);
            return;
        }

        if (this.spitAt >= 0 && now >= this.spitAt) {
            this.spitAt = -1;
            AmbrevalEffects.amberBurst(level, this.spitTarget, 30);
            long until = now + this.settings.slowTicks();
            for (AbstractTowerBlockEntity tower : TowerScan.towersNear(level, this.spitTarget, SPIT_SPLASH)) {
                tower.slowAttacks(2.0D, until);
            }
        }

        if (phase() == 1) {
            if (now >= this.nextSpit) {
                this.nextSpit = now + this.settings.spitIntervalTicks();
                Vec3 here = this.mob.position();
                TowerScan.towersNear(level, here, SPIT_RANGE).stream()
                        .filter(tower -> !tower.isDisabled())
                        .min(Comparator.comparingDouble(tower -> Vec3.atCenterOf(tower.getBlockPos()).distanceToSqr(here)))
                        .ifPresent(tower -> {
                            this.spitTarget = Vec3.atCenterOf(tower.getBlockPos());
                            this.spitAt = now + SPIT_DELAY_TICKS;
                            this.mob.getLookControl().setLookAt(this.spitTarget);
                            play("crachat");
                        });
            }
            if (now >= this.nextCall) {
                this.nextCall = now + this.settings.callIntervalTicks();
                call(level);
            }
        } else if (now >= this.nextLeap && this.mob.onGround()) {
            this.nextLeap = now + this.settings.leapIntervalTicks();
            leap();
        }
        if (phase() == 2) {
            this.mob.resetFallDistance();
        }
    }

    private void call(ServerLevel level) {
        EnemyDefinition called = EnemyRegistry.byId(this.settings.calls());
        if (called == null) {
            return;
        }
        play("invocation");
        int born = 0;
        for (int i = 0; i < this.settings.callCount(); i++) {
            if (called.spawn(level, this.settings.calls(), this.mob.blockPosition()) != null) {
                born++;
            }
        }
        PhaseTransitions.addWaveEnemies(level, born);
    }

    /** Un bond vers le point le plus lointain de son chemin à portée, à peu près à sa hauteur. */
    private void leap() {
        Path path = this.mob.getNavigation().getPath();
        if (path == null || path.isDone()) {
            return;
        }
        Vec3 here = this.mob.position();
        Node landing = null;
        for (int i = path.getNextNodeIndex(); i < path.getNodeCount(); i++) {
            Node node = path.getNode(i);
            double dx = node.x + 0.5 - here.x;
            double dz = node.z + 0.5 - here.z;
            if (Math.sqrt(dx * dx + dz * dz) > LEAP_RANGE || Math.abs(node.y - here.y) > LEAP_MAX_RISE) {
                break;
            }
            landing = node;
        }
        if (landing == null) {
            return;
        }
        double dx = landing.x + 0.5 - here.x;
        double dz = landing.z + 0.5 - here.z;
        double dy = landing.y - here.y;
        // Environ 20 ticks en l'air ; la résistance de l'air sur l'horizontale est rattrapée à la louche (× 1,4).
        this.mob.setDeltaMovement(dx / 20.0D * 1.4D, 0.75D + Math.max(0, dy) * 0.1D, dz / 20.0D * 1.4D);
        this.mob.hurtMarked = true;
        play("saut");
    }

    private void play(String role) {
        if (this.mob instanceof AtelierMonster atelier) {
            atelier.playAnimation(role);
        }
    }

    /** Les rôles d'animation propres au boss, pour la vérification des fiches. */
    public static final List<String> ROLES = List.of("crachat", "invocation", "transition", "saut");
}
