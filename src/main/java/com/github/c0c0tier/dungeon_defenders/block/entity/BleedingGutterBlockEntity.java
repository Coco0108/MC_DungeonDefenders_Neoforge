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

// "Gouttière de saignée" (Résinière, Ambreval) : une flaque de sève qui ne fait rien au départ et qui grandit d'un cran à
// chaque nouveau monstre qui la traverse : plus large et plus collante, jusqu'à trois fois sa taille. Elle se vide quand
// la vague se termine. Plus la vague passe par là, plus elle tient : l'inverse d'une tour qui faiblit sous le nombre.
public class BleedingGutterBlockEntity extends AbstractPulseTowerBlockEntity {

    /** Crans de croissance : le rayon va de 1 à 3 fois sa valeur, la lenteur de rien à Lenteur IV. */
    private static final int MAX_GROWTH = 8;

    private final Set<UUID> counted = new HashSet<>();
    private int growth;
    private int session = -1;

    public BleedingGutterBlockEntity(BlockPos pos, BlockState state) {
        super(DungeonDefendersMod.BLEEDING_GUTTER_BE.get(), pos, state, TowerDefinition.BLEEDING_GUTTER);
    }

    public int growth() {
        return this.growth;
    }

    @Override
    protected int pulseIntervalTicks() {
        return stats().intValue(TowerStat.ATTACK_INTERVAL_TICKS);
    }

    @Override
    protected void pulse(ServerLevel level) {
        // Une nouvelle vague (ou la Construction) : la flaque s'est vidée.
        int now = level.getData(ModAttachments.COMBAT_SESSION);
        if (now != this.session || level.getData(ModAttachments.GAME_PHASE) != GamePhase.COMBAT.ordinal()) {
            this.session = now;
            this.growth = 0;
            this.counted.clear();
        }
        double radius = stats().get(TowerStat.RANGE) * (1.0D + 2.0D * this.growth / MAX_GROWTH);
        List<Monster> inside = monstersInRange(level, radius);
        int amplifier = this.growth / 2 - 1;
        for (Monster monster : inside) {
            if (this.counted.add(monster.getUUID()) && this.growth < MAX_GROWTH) {
                this.growth++;
            }
            if (amplifier >= 0) {
                monster.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, pulseIntervalTicks() + 5, amplifier), null);
            }
        }
        if (this.growth > 0) {
            Vec3 c = Vec3.atBottomCenterOf(this.worldPosition);
            level.sendParticles(ParticleTypes.DRIPPING_HONEY, c.x, c.y + 0.2D, c.z, 2 + this.growth, radius / 2, 0.05D, radius / 2, 0.0D);
        }
        if (!inside.isEmpty()) {
            animateAttack(level, null);
        }
    }
}
