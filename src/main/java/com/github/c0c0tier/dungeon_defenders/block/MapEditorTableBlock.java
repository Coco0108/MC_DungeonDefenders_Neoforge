package com.github.c0c0tier.dungeon_defenders.block;

import com.github.c0c0tier.dungeon_defenders.MapEditor;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * La table du cartographe : le seul bloc du vide où l'éditeur de maps accueille le joueur. Clic droit : ouvre l'interface
 * (MapEditor#open ; le paquet qui l'ouvre vient du serveur, voir OpenMapSelectionPayload pour la raison).
 */
public class MapEditorTableBlock extends Block {

    public MapEditorTableBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (player instanceof ServerPlayer serverPlayer) {
            MapEditor.open(serverPlayer);
        }
        return InteractionResult.SUCCESS;
    }
}
