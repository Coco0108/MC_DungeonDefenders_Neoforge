package com.github.c0c0tier.dungeon_defenders.client.gui;

import com.github.c0c0tier.dungeon_defenders.init.ModAttachments;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.client.gui.GuiLayer;

// Losange de mana (style v6, voir HudStyle) : à droite de celui de la vie, le nombre dans le losange, se remplit du bas
// vers le haut.
public class ManaOverlay implements GuiLayer {

    @Override
    public void render(GuiGraphicsExtractor guiGraphics, DeltaTracker deltaTracker) {
        Minecraft minecraft = Minecraft.getInstance();
        Player player = minecraft.player;
        if (player == null || minecraft.options.hideGui) {
            return;
        }

        int currentMana = player.getData(ModAttachments.MANA);
        int maxMana = ModAttachments.MAX_MANA;
        int x = HudLayout.MARGIN + HudLayout.DIAMOND_RADIUS * 2 + HudLayout.DIAMOND_GAP;
        int y = ExperienceOverlay.barTop(guiGraphics) - HudLayout.ROW_GAP - HudLayout.DIAMOND_RADIUS * 2;
        HudStyle.losange(guiGraphics, HudStyle.LOSANGE_MANA, x, y, maxMana <= 0 ? 0 : (double) currentMana / maxMana);
        DiamondGauge.valeur(guiGraphics, minecraft.font, x, y, currentMana, maxMana);
    }
}
