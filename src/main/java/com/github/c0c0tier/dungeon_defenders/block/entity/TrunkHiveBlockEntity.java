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

// "Ruche de troncs" (Résinière, Ambreval) : un essaim qui va chercher ses cibles, sans ligne de vue : derrière un mur, au
// détour d'un couloir. Plusieurs abeilles par salve, chacune sur un monstre différent si elle le peut.
public class TrunkHiveBlockEntity extends AbstractPulseTowerBlockEntity {

    public TrunkHiveBlockEntity(BlockPos pos, BlockState state) {
        super(DungeonDefendersMod.TRUNK_HIVE_BE.get(), pos, state, TowerDefinition.TRUNK_HIVE);
    }

    @Override
    protected int pulseIntervalTicks() {
        return stats().intValue(TowerStat.ATTACK_INTERVAL_TICKS);
    }

    @Override
    protected void pulse(ServerLevel level) {
        Vec3 home = Vec3.atCenterOf(this.worldPosition);
        List<Monster> targets = new ArrayList<>(monstersInRange(level, stats().get(TowerStat.RANGE)));
        if (targets.isEmpty()) {
            return;
        }
        targets.sort(Comparator.comparingDouble(monster -> monster.position().distanceToSqr(home)));
        animateAttack(level, targets.getFirst());
        float damage = (float) (stats().get(TowerStat.DAMAGE) * damageMultiplier());
        int bees = stats().intValue(TowerStat.CHAIN_TARGETS);
        for (int i = 0; i < bees; i++) {
            Monster target = targets.get(i % targets.size());
            target.hurt(level.damageSources().magic(), damage);
            Vec3 to = target.position().add(0, target.getBbHeight() / 2, 0);
            for (int step = 1; step <= 6; step++) {
                Vec3 at = home.lerp(to, step / 6.0D).add(0, Math.sin(step * Math.PI / 6) * 1.2D, 0);
                level.sendParticles(ParticleTypes.FALLING_NECTAR, at.x, at.y, at.z, 1, 0, 0, 0, 0);
            }
        }
        level.playSound(null, this.worldPosition, SoundEvents.BEE_LOOP_AGGRESSIVE, SoundSource.BLOCKS, 0.6F, 1.2F);
    }
}
