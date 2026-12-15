package com.github.c0c0tier.dungeon_defenders.block.entity;

import com.github.c0c0tier.dungeon_defenders.DungeonDefendersMod;
import com.github.c0c0tier.dungeon_defenders.ambreval.AmbrevalEffects;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * La carapace de la Mue (sort de la Résinière) : une cible de provocation, que les monstres de mêlée attaquent avant
 * tout le reste. Elle se brise quand ses PV tombent à zéro, à la fin de la mue (5 s) ou quand la Résinière lâche la
 * touche. Jamais sauvegardée longtemps : rechargée, elle se brise aussitôt.
 */
public class MoltShellBlockEntity extends BlockEntity implements AiAttackTarget {

    private static final int HEALTH = 30;
    /** Fin de vie de la carapace de chaque joueur, prolongée tant qu'il maintient le sort. */
    private static final Map<UUID, Long> KEEP_ALIVE = new HashMap<>();

    private int health = HEALTH;
    private long endsAt = Long.MIN_VALUE;
    private UUID owner = new UUID(0, 0);

    public MoltShellBlockEntity(BlockPos pos, BlockState state) {
        super(DungeonDefendersMod.MOLT_SHELL_BE.get(), pos, state);
    }

    public void start(UUID owner, long endsAt) {
        this.owner = owner;
        this.endsAt = endsAt;
    }

    public static void keepAlive(ServerLevel level, UUID player, long until) {
        KEEP_ALIVE.put(player, until);
    }

    @Override
    public int getAiPriority() {
        return AiAttackTarget.PRIORITY_TAUNT;
    }

    @Override
    public void damage(int amount) {
        this.health -= amount;
        if (this.level instanceof ServerLevel level) {
            if (this.health <= 0) {
                shatter(level);
            } else {
                level.playSound(null, this.worldPosition, SoundEvents.ARMADILLO_HURT, SoundSource.BLOCKS, 0.8F, 0.7F);
            }
        }
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, MoltShellBlockEntity shell) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        long now = serverLevel.getGameTime();
        long held = KEEP_ALIVE.getOrDefault(shell.owner, Long.MIN_VALUE);
        if (now >= shell.endsAt || now >= held) {
            shell.shatter(serverLevel);
        }
    }

    private void shatter(ServerLevel level) {
        level.playSound(null, this.worldPosition, SoundEvents.SHIELD_BREAK.value(), SoundSource.BLOCKS, 1.0F, 0.8F);
        AmbrevalEffects.amberBurst(level, Vec3.atCenterOf(this.worldPosition), 25);
        level.setBlockAndUpdate(this.worldPosition, Blocks.AIR.defaultBlockState());
    }
}
