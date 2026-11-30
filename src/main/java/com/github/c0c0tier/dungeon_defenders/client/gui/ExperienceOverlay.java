package com.github.c0c0tier.dungeon_defenders.client.gui;

import com.github.c0c0tier.dungeon_defenders.init.ExperienceCurve;
import com.github.c0c0tier.dungeon_defenders.init.ModAttachments;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.client.gui.GuiLayer;

// Overlay volontairement minimal (jauge + texte), même principe que ManaOverlay /
// HealthOverlay : à remplacer par une vraie texture quand le reste du HUD sera dessiné, voir
// 05-etat-et-problemes-connus.md. C'est une expérience custom, pas l'XP vanilla : le palier
// du niveau suit ExperienceCurve, les grands nombres sont abrégés (12.3 k, 4.26 M).
//
// Barre horizontale ancrée en bas à gauche de l'écran, sous les colonnes mana/vie
// (ManaOverlay/HealthOverlay s'appuient sur barTop(...) ci-dessous pour se placer juste
// au-dessus).
public class ExperienceOverlay implements GuiLayer {
    private static final int BAR_WIDTH = 100;
    private static final int LABEL_GAP = 6;
    private static final int FILLED_COLOR = 0xFF22C55E;
    private static final int EMPTY_COLOR = 0xFF2B2B2B;
    private static final int TEXT_COLOR = 0xFFFFFFFF;

    @Override
    public void render(GuiGraphicsExtractor guiGraphics, DeltaTracker deltaTracker) {
        Minecraft minecraft = Minecraft.getInstance();
        Player player = minecraft.player;
        if (player == null || minecraft.options.hideGui) {
            return;
        }

        int currentExperience = player.getData(ModAttachments.EXPERIENCE);
        // Copie CLIENT de la courbe data-driven (balance/progression.json), reçue du serveur.
        int level = player.getData(ModAttachments.LEVEL);
        int maxExperience = ExperienceCurve.required(level, true);

        int barY = barTop(guiGraphics);
        // Niveau maximum : barre pleine.
        int filledWidth = maxExperience <= 0 ? BAR_WIDTH
                : (int) Math.min(BAR_WIDTH, (long) BAR_WIDTH * currentExperience / maxExperience);

        guiGraphics.fill(HudLayout.MARGIN, barY, HudLayout.MARGIN + BAR_WIDTH, barY + HudLayout.EXPERIENCE_BAR_HEIGHT, EMPTY_COLOR);
        if (filledWidth > 0) {
            guiGraphics.fill(HudLayout.MARGIN, barY, HudLayout.MARGIN + filledWidth, barY + HudLayout.EXPERIENCE_BAR_HEIGHT, FILLED_COLOR);
        }

        guiGraphics.text(minecraft.font, label(player), labelLeft(), labelTop(guiGraphics, minecraft), TEXT_COLOR);
    }

    private static Component label(Player player) {
        int level = player.getData(ModAttachments.LEVEL);
        if (ExperienceCurve.isMaxLevel(level, true)) {
            return Component.translatable("dungeon_defenders.hud.experience_max");
        }
        return Component.translatable("dungeon_defenders.hud.experience",
                ExperienceCurve.compact(player.getData(ModAttachments.EXPERIENCE)),
                ExperienceCurve.compact(ExperienceCurve.required(level, true)));
    }

    private static int labelLeft() {
        return HudLayout.MARGIN + BAR_WIDTH + LABEL_GAP;
    }

    // Les deux méthodes ci-dessous servent aussi à ProgressionFeedbackOverlay, qui pose son
    // "+X XP" juste à droite de ce libellé, sur la même ligne.
    static int labelTop(GuiGraphicsExtractor guiGraphics, Minecraft minecraft) {
        return barTop(guiGraphics) + HudLayout.EXPERIENCE_BAR_HEIGHT / 2 - minecraft.font.lineHeight / 2;
    }

    static int labelRight(Minecraft minecraft, Player player) {
        return labelLeft() + minecraft.font.width(label(player));
    }

    // Position Y du haut de cette barre, ancrée en bas de l'écran.
    static int barTop(GuiGraphicsExtractor guiGraphics) {
        return guiGraphics.guiHeight() - HudLayout.MARGIN - HudLayout.EXPERIENCE_BAR_HEIGHT;
    }
}
