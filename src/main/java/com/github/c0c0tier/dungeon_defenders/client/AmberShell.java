package com.github.c0c0tier.dungeon_defenders.client;

import com.github.c0c0tier.dungeon_defenders.init.ModBlocks;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.RandomSource;

import java.util.ArrayList;
import java.util.List;

/** La coque d'ambre dessinée par-dessus une tour figée par un Résinier figé (modèle du bloc {@code coque_ambre}). */
public final class AmberShell {

    private AmberShell() {
    }

    @SuppressWarnings("deprecation")
    public static void submit(PoseStack poseStack, SubmitNodeCollector collector, int lightCoords) {
        var model = Minecraft.getInstance().getModelManager().getBlockStateModelSet()
                .get(ModBlocks.COQUE_AMBRE.get().defaultBlockState());
        List<BlockStateModelPart> parts = new ArrayList<>();
        model.collectParts(RandomSource.create(42L), parts);
        collector.submitBlockModel(poseStack, Sheets.translucentBlockSheet(), parts, BlockModelRenderState.EMPTY_TINTS,
                lightCoords, OverlayTexture.NO_OVERLAY, 0);
    }
}
