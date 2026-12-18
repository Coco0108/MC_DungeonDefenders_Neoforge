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

// "Bouture" (Résinière, Ambreval) : une fois par vague, la première tour voisine qui tombe sous les coups repousse à
// neuf (PV pleins) au lieu d'être détruite. Ensuite la bouture « repart en sève » jusqu'à la vague suivante : rôle
// d'animation repousse au moment où elle sert. Elle ne se sauve pas elle-même, et ne sauve que les tours du même joueur
// (toutes les tours d'une partie sont celles des joueurs présents : ici, toute tour voisine).
public class CuttingBlockEntity extends AbstractPulseTowerBlockEntity {

    private int usedInSession = -1;

    public CuttingBlockEntity(BlockPos pos, BlockState state) {
        super(DungeonDefendersMod.CUTTING_BE.get(), pos, state, TowerDefinition.CUTTING);
    }

    @Override
    protected int pulseIntervalTicks() {
        return 20;
    }

    public boolean isCharged(ServerLevel level) {
        return !isDisabled() && this.usedInSession != level.getData(ModAttachments.COMBAT_SESSION);
    }

    @Override
    protected void pulse(ServerLevel level) {
        if (isCharged(level)) {
            Vec3 c = Vec3.atCenterOf(this.worldPosition);
            level.sendParticles(ParticleTypes.HAPPY_VILLAGER, c.x, c.y + 0.6D, c.z, 1, 0.3D, 0.3D, 0.3D, 0.0D);
        }
    }

    /**
     * Une tour vient de tomber à 0 PV : une bouture chargée à portée la fait repousser. Vrai si elle est sauvée (ses PV
     * sont alors pleins).
     */
    public static boolean trySave(ServerLevel level, AbstractTowerBlockEntity fallen) {
        if (fallen instanceof CuttingBlockEntity) {
            return false;
        }
        Vec3 at = Vec3.atCenterOf(fallen.getBlockPos());
        for (AbstractTowerBlockEntity tower : TowerScan.towersNear(level, at, TowerDefinition.CUTTING.defaultStats().get(TowerStat.RANGE) + 0.5D)) {
            if (tower instanceof CuttingBlockEntity cutting && cutting.isCharged(level)
                    && Vec3.atCenterOf(cutting.getBlockPos()).distanceTo(at) <= cutting.stats().get(TowerStat.RANGE)) {
                cutting.usedInSession = level.getData(ModAttachments.COMBAT_SESSION);
                cutting.playRole("repousse");
                cutting.animateAttack(level, null);
                level.sendParticles(ParticleTypes.HAPPY_VILLAGER, at.x, at.y + 0.5D, at.z, 25, 0.5D, 0.6D, 0.5D, 0.0D);
                level.playSound(null, fallen.getBlockPos(), SoundEvents.AZALEA_LEAVES_PLACE, SoundSource.BLOCKS, 1.0F, 0.8F);
                return true;
            }
        }
        return false;
    }
}
