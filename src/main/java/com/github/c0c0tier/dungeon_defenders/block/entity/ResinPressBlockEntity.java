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

// "Presse à résine" (Résinière, Ambreval) : un seul gros coup, sur le monstre de tête, celui qui est le plus près du
// cristal parmi ceux à sa portée. Les autres tours visent le plus proche d'elles ; celle-ci arrête celui qui va arriver.
public class ResinPressBlockEntity extends AbstractPulseTowerBlockEntity {

    public ResinPressBlockEntity(BlockPos pos, BlockState state) {
        super(DungeonDefendersMod.RESIN_PRESS_BE.get(), pos, state, TowerDefinition.RESIN_PRESS);
    }

    @Override
    protected int pulseIntervalTicks() {
        return stats().intValue(TowerStat.ATTACK_INTERVAL_TICKS);
    }

    @Override
    protected void pulse(ServerLevel level) {
        Vec3 goal = level.hasData(ModAttachments.CRYSTAL_POS)
                ? Vec3.atCenterOf(level.getData(ModAttachments.CRYSTAL_POS)) : Vec3.atCenterOf(this.worldPosition);
        Monster head = monstersInRange(level, stats().get(TowerStat.RANGE)).stream()
                .min(Comparator.comparingDouble(monster -> monster.position().distanceToSqr(goal)))
                .orElse(null);
        if (head == null) {
            return;
        }
        animateAttack(level, head);
        head.hurt(level.damageSources().generic(), (float) (stats().get(TowerStat.DAMAGE) * damageMultiplier()));
        AmbrevalEffects.amberBurst(level, head.position().add(0, 0.5D, 0), 15);
    }
}
