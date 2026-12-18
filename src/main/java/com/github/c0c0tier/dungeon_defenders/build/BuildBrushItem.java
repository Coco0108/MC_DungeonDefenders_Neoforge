package com.github.c0c0tier.dungeon_defenders.build;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

/** Le pinceau du bâtisseur : clic droit pour poser une boule de blocs à l'endroit visé (réglée dans les menus, qu'ouvre Maj + clic droit). */
public class BuildBrushItem extends Item {

    public BuildBrushItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (player instanceof ServerPlayer serverPlayer && !player.isShiftKeyDown()) {
            BuildCommands.paint(serverPlayer);
        }
        return InteractionResult.SUCCESS;
    }
}
