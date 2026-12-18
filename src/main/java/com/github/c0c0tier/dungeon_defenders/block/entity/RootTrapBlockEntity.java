package com.github.c0c0tier.dungeon_defenders.block.entity;

import com.github.c0c0tier.dungeon_defenders.DungeonDefendersMod;
import com.github.c0c0tier.dungeon_defenders.ambreval.AmberFreeze;
import com.github.c0c0tier.dungeon_defenders.ambreval.AmbrevalEffects;
import com.github.c0c0tier.dungeon_defenders.init.EnemyBehavior;
import com.github.c0c0tier.dungeon_defenders.init.EnemyDefinition;
import com.github.c0c0tier.dungeon_defenders.init.EnemyRegistry;
import com.github.c0c0tier.dungeon_defenders.init.GamePhase;
import com.github.c0c0tier.dungeon_defenders.init.ModAttachments;
import com.github.c0c0tier.dungeon_defenders.init.TowerDefinition;
import com.github.c0c0tier.dungeon_defenders.init.TowerStat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

// "Racine-piège" (Résinière, Ambreval) : immobilise net le premier monstre qui passe tout près (racines qui sortent du
// sol), puis doit se recharger. Un seul à la fois, mais longtemps : de quoi bloquer une tête de file devant les autres
// tours. Les boss s'en dégagent.
public class RootTrapBlockEntity extends AbstractPulseTowerBlockEntity {

    private static final int CHECK_TICKS = 5;
    private long readyAt;

    public RootTrapBlockEntity(BlockPos pos, BlockState state) {
        super(DungeonDefendersMod.ROOT_TRAP_BE.get(), pos, state, TowerDefinition.ROOT_TRAP);
    }

    @Override
    protected int pulseIntervalTicks() {
        return CHECK_TICKS;
    }

    @Override
    protected void pulse(ServerLevel level) {
        if (level.getGameTime() < this.readyAt) {
            return;
        }
        Vec3 here = Vec3.atCenterOf(this.worldPosition);
        monstersInRange(level, stats().get(TowerStat.RANGE)).stream()
                .filter(monster -> !AmberFreeze.isFrozen(monster))
                .min(Comparator.comparingDouble(monster -> monster.position().distanceToSqr(here)))
                .ifPresent(monster -> {
                    if (AmberFreeze.freeze(monster, stats().intValue(TowerStat.LINGER_TICKS))) {
                        animateAttack(level, monster);
                        level.sendParticles(ParticleTypes.COMPOSTER, monster.getX(), monster.getY() + 0.3D, monster.getZ(),
                                12, 0.3D, 0.3D, 0.3D, 0.0D);
                        this.readyAt = level.getGameTime() + stats().intValue(TowerStat.ATTACK_INTERVAL_TICKS);
                    }
                });
    }
}
