package com.github.c0c0tier.dungeon_defenders.block.entity;

import com.github.c0c0tier.dungeon_defenders.DungeonDefendersMod;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

/**
 * Les tours qui jouent leur animation {@code destroy} avant de disparaître (voir AbstractTowerBlockEntity#startDying) :
 * à l'impact de l'animation, son effet (l'explosion de la Cuve instable) ; un tick avant sa fin, le bloc est retiré. Les
 * tours n'ont pas toutes un ticker : la file est tenue ici, à chaque tick du monde.
 */
@EventBusSubscriber(modid = DungeonDefendersMod.MODID)
public final class TowerDestructions {
    private record Pending(ResourceKey<Level> dimension, BlockPos pos, long impactAt, long removeAt, boolean[] impactDone) {
    }

    private static final List<Pending> PENDING = new ArrayList<>();

    private TowerDestructions() {
    }

    static void schedule(ServerLevel level, BlockPos pos, long impactAt, long removeAt) {
        PENDING.add(new Pending(level.dimension(), pos.immutable(), impactAt, removeAt, new boolean[1]));
    }

    @SubscribeEvent
    static void onLevelTick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level) || PENDING.isEmpty()) {
            return;
        }
        long now = level.getGameTime();
        for (Iterator<Pending> it = PENDING.iterator(); it.hasNext(); ) {
            Pending pending = it.next();
            if (pending.dimension() != level.dimension()) {
                continue;
            }
            if (!(level.getBlockEntity(pending.pos()) instanceof AbstractTowerBlockEntity tower) || !tower.isDying()) {
                // Retirée entre-temps (fin de partie, nettoyage de la map) : plus rien à faire.
                it.remove();
                continue;
            }
            if (!pending.impactDone()[0] && now >= pending.impactAt()) {
                pending.impactDone()[0] = true;
                tower.destroyImpact(level);
            }
            if (now >= pending.removeAt()) {
                it.remove();
                level.destroyBlock(pending.pos(), false);
            }
        }
    }

    @SubscribeEvent
    static void onServerStopped(ServerStoppedEvent event) {
        PENDING.clear();
    }
}
