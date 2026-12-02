package com.github.c0c0tier.dungeon_defenders.client.gui;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.client.gui.GuiLayer;

// Losange de vie (style v6, voir HudStyle) : à gauche du groupe bas-gauche, le nombre dans le losange. La vie est un
// état vanilla synchronisé (getHealth/getMaxHealth), le maximum à 100 est fixé dans ModEvents.
public class HealthOverlay implements GuiLayer {

    @Override
    public void render(GuiGraphicsExtractor guiGraphics, DeltaTracker deltaTracker) {
        Minecraft minecraft = Minecraft.getInstance();
        Player player = minecraft.player;
        if (player == null || minecraft.options.hideGui) {
            return;
        }

        int currentHealth = Math.round(player.getHealth());
        int maxHealth = Math.round(player.getMaxHealth());
        int x = HudLayout.MARGIN;
        int y = ExperienceOverlay.barTop(guiGraphics) - HudLayout.ROW_GAP - HudLayout.DIAMOND_RADIUS * 2;
        HudStyle.losange(guiGraphics, HudStyle.LOSANGE_VIE, x, y, maxHealth <= 0 ? 0 : (double) currentHealth / maxHealth);
        DiamondGauge.valeur(guiGraphics, minecraft.font, x, y, currentHealth, maxHealth);
    }
}
