package com.github.c0c0tier.dungeon_defenders.build;

import com.github.c0c0tier.dungeon_defenders.DungeonDefendersMod;
import com.github.c0c0tier.dungeon_defenders.MapEditor;
import com.github.c0c0tier.dungeon_defenders.init.ModBlocks;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/**
 * La baguette du bâtisseur : clic gauche sur un bloc pour le premier coin de la sélection, clic droit pour le second.
 * Elle ne casse ni ne pose rien. Les opérations sur la sélection sont les commandes {@code /dd_build}.
 */
public class BuildWandItem extends Item {

    public BuildWandItem(Properties properties) {
        super(properties);
    }

    @EventBusSubscriber(modid = DungeonDefendersMod.MODID)
    public static final class Events {
        private Events() {
        }

        @SubscribeEvent
        static void onLeftClick(PlayerInteractEvent.LeftClickBlock event) {
            if (event.getEntity().getMainHandItem().is(ModBlocks.BUILD_WAND.get())) {
                // Cassé ou pas, la baguette ne sert qu'à choisir : l'événement est toujours annulé.
                event.setCanceled(true);
                if (event.getEntity() instanceof ServerPlayer player && MapEditor.canBuild(player)) {
                    BuildCommands.select(player, event.getPos(), true);
                }
            }
        }

        @SubscribeEvent
        static void onRightClick(PlayerInteractEvent.RightClickBlock event) {
            if (event.getHand() == InteractionHand.MAIN_HAND && event.getEntity().getMainHandItem().is(ModBlocks.BUILD_WAND.get())) {
                event.setCanceled(true);
                if (event.getEntity() instanceof ServerPlayer player && MapEditor.canBuild(player)) {
                    BuildCommands.select(player, event.getPos(), false);
                }
            }
        }
    }
}
