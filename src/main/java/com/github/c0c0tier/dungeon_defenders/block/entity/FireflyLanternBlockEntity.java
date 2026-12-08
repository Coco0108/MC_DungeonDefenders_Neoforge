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

// "Lanterne à lucioles" (Résinière, Ambreval) : de faibles dégâts continus à tous les monstres autour d'elle. Les
// Chrysalides d'ambre (celles qui éclosent) sont marquées d'un contour lumineux et prennent le double : la réponse à
// l'éclosion, qu'il faut empêcher.
public class FireflyLanternBlockEntity extends AbstractPulseTowerBlockEntity {

    public FireflyLanternBlockEntity(BlockPos pos, BlockState state) {
        super(DungeonDefendersMod.FIREFLY_LANTERN_BE.get(), pos, state, TowerDefinition.FIREFLY_LANTERN);
    }

    @Override
    protected int pulseIntervalTicks() {
        return stats().intValue(TowerStat.ATTACK_INTERVAL_TICKS);
    }

    @Override
    protected void pulse(ServerLevel level) {
        List<Monster> inside = monstersInRange(level, stats().get(TowerStat.RANGE));
        if (inside.isEmpty()) {
            return;
        }
        animateAttack(level, null);
        float damage = (float) (stats().get(TowerStat.DAMAGE) * damageMultiplier());
        for (Monster monster : inside) {
            boolean hatching = EnemyRegistry.definitionFor(monster).map(EnemyDefinition::behavior)
                    .filter(EnemyBehavior.Hatching.class::isInstance).isPresent();
            if (hatching) {
                monster.addEffect(new MobEffectInstance(MobEffects.GLOWING, pulseIntervalTicks() + 10, 0, false, false), null);
            }
            monster.hurt(level.damageSources().magic(), hatching ? damage * 2.0F : damage);
            level.sendParticles(ParticleTypes.WAX_ON, monster.getX(), monster.getY() + monster.getBbHeight() / 2, monster.getZ(),
                    3, 0.3D, 0.3D, 0.3D, 0.0D);
        }
    }
}
