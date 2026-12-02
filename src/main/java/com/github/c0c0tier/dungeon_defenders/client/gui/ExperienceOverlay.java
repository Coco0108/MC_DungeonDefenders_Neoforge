package com.github.c0c0tier.dungeon_defenders.client.gui;

import com.github.c0c0tier.dungeon_defenders.init.BalanceValue;
import com.github.c0c0tier.dungeon_defenders.init.GameBalance;
import com.github.c0c0tier.dungeon_defenders.init.ModAttachments;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.client.gui.GuiLayer;

// Barre d'expérience en laiton et chêne (style v6, voir HudStyle). C'est une expérience custom, pas l'XP vanilla : rien ne la
// fait encore varier (voir ModAttachments.EXPERIENCE), elle démarre donc vide.
//
// Barre horizontale ancrée en bas à gauche de l'écran, sous les colonnes mana/vie
// (ManaOverlay/HealthOverlay s'appuient sur barTop(...) ci-dessous pour se placer juste
// au-dessus).
public class ExperienceOverlay implements GuiLayer {
    // Le cadre de laiton (104 × 10) dépasse la barre (100 × 6) de 2 px de chaque côté ; le libellé suit à 4 px.
    private static final int FRAME_PADDING = 2;
    private static final int LABEL_GAP = 4;

    @Override
    public void render(GuiGraphicsExtractor guiGraphics, DeltaTracker deltaTracker) {
        Minecraft minecraft = Minecraft.getInstance();
        Player player = minecraft.player;
        if (player == null || minecraft.options.hideGui) {
            return;
        }

        int currentExperience = player.getData(ModAttachments.EXPERIENCE);
        // Copie CLIENT du réglage data-driven (balance/progression.json), reçue du serveur.
        int maxExperience = GameBalance.getInt(BalanceValue.XP_PER_LEVEL, true);

        int barY = barTop(guiGraphics);
        int barWidth = HudLayout.EXPERIENCE_BAR_WIDTH;
        int filledWidth = maxExperience <= 0 ? 0 : (int) Math.min(barWidth, (long) barWidth * currentExperience / maxExperience);

        TableDeGuerre.dessiner(guiGraphics, HudStyle.XP_CADRE, HudLayout.MARGIN, barY - FRAME_PADDING,
                barWidth + 2 * FRAME_PADDING, HudLayout.EXPERIENCE_BAR_HEIGHT + 2 * FRAME_PADDING);
        HudStyle.coupeeADroite(guiGraphics, HudStyle.XP_PLEIN, HudLayout.MARGIN + FRAME_PADDING, barY, filledWidth);

        guiGraphics.text(minecraft.font, label(player), labelLeft(), labelTop(guiGraphics, minecraft), HudStyle.CREME);
    }

    private static Component label(Player player) {
        return Component.translatable("dungeon_defenders.hud.experience",
                player.getData(ModAttachments.EXPERIENCE), GameBalance.getInt(BalanceValue.XP_PER_LEVEL, true));
    }

    private static int labelLeft() {
        return HudLayout.MARGIN + HudLayout.EXPERIENCE_BAR_WIDTH + 2 * FRAME_PADDING + LABEL_GAP;
    }

    // Les deux méthodes ci-dessous servent aussi à ProgressionFeedbackOverlay, qui pose son
    // "+X XP" juste à droite de ce libellé, sur la même ligne.
    static int labelTop(GuiGraphicsExtractor guiGraphics, Minecraft minecraft) {
        return barTop(guiGraphics) + HudLayout.EXPERIENCE_BAR_HEIGHT / 2 - minecraft.font.lineHeight / 2;
    }

    static int labelRight(Minecraft minecraft, Player player) {
        return labelLeft() + minecraft.font.width(label(player));
    }

    // Position Y du haut de la barre (sans son cadre), à 2 px du bas de l'écran : le cadre de 10 px touche le bord.
    static int barTop(GuiGraphicsExtractor guiGraphics) {
        return guiGraphics.guiHeight() - FRAME_PADDING - HudLayout.EXPERIENCE_BAR_HEIGHT;
    }
}
