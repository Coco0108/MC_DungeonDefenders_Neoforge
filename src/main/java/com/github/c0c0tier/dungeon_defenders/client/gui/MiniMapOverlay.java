package com.github.c0c0tier.dungeon_defenders.client.gui;

import com.github.c0c0tier.dungeon_defenders.client.ClientDisplayConfig;
import com.github.c0c0tier.dungeon_defenders.client.MapMiniatures;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.client.gui.GuiLayer;

// Petite carte de la map en cours, en haut à gauche, avec un point par joueur. Image et repère viennent de
// l'Atelier (MapMiniatures) ; pas de minimap à la taverne ni pour une map sans image. Le plan plein écran
// (MapOverlay, touche maintenue) réutilise la même image en grand.
public class MiniMapOverlay implements GuiLayer {

    private static final int SIZE = 80;
    private static final int MARGIN = 4;
    private static final int BORDER = 0xFFE8D9B0;
    private static final int BACKING = 0xA0101010;

    @Override
    public void render(GuiGraphicsExtractor g, DeltaTracker deltaTracker) {
        Minecraft minecraft = Minecraft.getInstance();
        Level level = minecraft.level;
        if (level == null || minecraft.player == null || minecraft.options.hideGui
                || !ClientDisplayConfig.SHOW_MINIMAP.get()) {
            return;
        }
        MapMiniatures.Frame frame = MapMiniatures.current(minecraft.level);
        if (frame == null) {
            return;
        }

        int x = MARGIN;
        int y = MARGIN;
        g.fill(x - 1, y - 1, x + SIZE + 1, y + SIZE + 1, BORDER);
        g.fill(x, y, x + SIZE, y + SIZE, BACKING);
        draw(g, frame, x, y, SIZE, 3, level, minecraft.player);
    }

    /** Dessine l'image de la map dans un carré et y place les joueurs (utilisé aussi par le plan plein écran). */
    static void draw(GuiGraphicsExtractor g, MapMiniatures.Frame frame, int x, int y, int side, int dotRadius,
                     Level level, Player self) {
        RenderPipeline pipeline = RenderPipelines.GUI_TEXTURED;
        g.blit(pipeline, frame.texture(), x, y, 0, 0, side, side, MapMiniatures.IMAGE, MapMiniatures.IMAGE);
        for (Player player : level.players()) {
            double u = Mth.clamp(frame.pixelX(player.getX()) / MapMiniatures.IMAGE, 0.0D, 1.0D);
            double v = Mth.clamp(frame.pixelZ(player.getZ()) / MapMiniatures.IMAGE, 0.0D, 1.0D);
            int color = player == self ? 0xFF33DD55 : 0xFF3388FF;
            CircleSlot.render(g, x + (int) Math.round(u * side), y + (int) Math.round(v * side), dotRadius, color, 0xFF000000);
        }
    }
}
