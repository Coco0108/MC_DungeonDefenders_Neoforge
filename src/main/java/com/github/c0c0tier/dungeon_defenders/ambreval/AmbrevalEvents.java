package com.github.c0c0tier.dungeon_defenders.ambreval;

import com.github.c0c0tier.dungeon_defenders.DungeonDefendersMod;
import com.github.c0c0tier.dungeon_defenders.init.EnemyBehavior;
import com.github.c0c0tier.dungeon_defenders.init.EnemyDefinition;
import com.github.c0c0tier.dungeon_defenders.init.EnemyRegistry;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.monster.Monster;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

/** Ce qui arrive aux monstres d'Ambreval hors de leurs goals : la flaque du Résinier, la barre du boss. */
@EventBusSubscriber(modid = DungeonDefendersMod.MODID)
public final class AmbrevalEvents {

    private AmbrevalEvents() {
    }

    @SubscribeEvent
    static void onDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof Monster monster) || !(monster.level() instanceof ServerLevel level)) {
            return;
        }
        EnemyRegistry.definitionFor(monster).map(EnemyDefinition::behavior).ifPresent(behavior -> {
            if (behavior instanceof EnemyBehavior.TowerFreezer freezer) {
                StickyPuddles.add(level, monster.position(), freezer.puddleRadius(), freezer.puddleTicks(), 1);
            }
        });
    }

    @SubscribeEvent
    static void onLeave(EntityLeaveLevelEvent event) {
        if (!event.getLevel().isClientSide()) {
            AmbrevalBossBars.remove(event.getEntity().getUUID());
        }
    }

    @SubscribeEvent
    static void onLevelTick(LevelTickEvent.Post event) {
        if (event.getLevel() instanceof ServerLevel level) {
            StickyPuddles.tick(level);
        }
    }
}
