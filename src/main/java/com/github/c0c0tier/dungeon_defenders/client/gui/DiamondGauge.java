package com.github.c0c0tier.dungeon_defenders.client.gui;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

// Le texte au centre d'un losange de jauge (HudStyle.losange) : la valeur en blanc, puis « /max » en crème dessous. Le
// nombre est dans le losange parce que « Vie : 80/100 » et « Mana : 120/500 » ne tiennent pas côte à côte au-dessus de
// losanges espacés de 54 px (art/ui/hud/decoupe.md).
final class DiamondGauge {

    private DiamondGauge() {
    }

    // (x, y) : coin haut gauche du losange (48 × 48).
    static void valeur(GuiGraphicsExtractor guiGraphics, Font font, int x, int y, int current, int max) {
        int centerX = x + 24;
        guiGraphics.centeredText(font, Integer.toString(current), centerX, y + 15, HudStyle.BLANC);
        guiGraphics.centeredText(font, "/" + max, centerX, y + 25, HudStyle.CREME);
    }
}
