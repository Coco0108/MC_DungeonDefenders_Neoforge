package com.github.c0c0tier.dungeon_defenders.client.gui;

import com.github.c0c0tier.dungeon_defenders.init.GamePhase;
import com.github.c0c0tier.dungeon_defenders.init.ModAttachments;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.client.gui.GuiLayer;

// Overlay minimal (jauge + texte), même principe que ManaOverlay/HealthOverlay/
// ExperienceOverlay, mais volontairement plus imposant et centré tout en haut de l'écran —
// c'est l'info la plus visible du jeu original (une grande barre en haut-centre), donc elle
// mérite plus de place que le reste du HUD. Le texte est superposé au centre de la jauge,
// pas à côté, pour rester compact malgré la largeur. "Tués/Total" : la jauge se remplit au
// fil des ennemis abattus. État de la Level (comme current_wave), voir ModAttachments et
// 05-etat-et-problemes-connus.md — rien ne fait encore varier ces valeurs.
public class WaveEnemiesOverlay implements GuiLayer {
    private static final int MAX_WIDTH = 240;
    private static final int SIDE_SPACE = 120;
    private static final int TOP = 2;
    private static final int FILL_HEIGHT = 12;

    @Override
    public void render(GuiGraphicsExtractor guiGraphics, DeltaTracker deltaTracker) {
        Minecraft minecraft = Minecraft.getInstance();
        Level level = minecraft.level;
        if (level == null || minecraft.options.hideGui) {
            return;
        }

        // Rien à afficher à la Taverne : il n'y a pas de partie en cours, donc pas de vague.
        if (!GamePhase.of(level).isInGame()) {
            return;
        }

        int killed = level.getData(ModAttachments.WAVE_ENEMIES_KILLED);
        int total = level.getData(ModAttachments.WAVE_ENEMIES_TOTAL);

        // Cadre de laiton de (l + 6) × 18 autour de la barre l × 12, avec une pointe de laiton de chaque côté
        // (art/ui/hud/decoupe.md). La barre grandit avec l'écran jusqu'à 240 px.
        int width = Math.min(MAX_WIDTH, guiGraphics.guiWidth() - SIDE_SPACE);
        int left = (guiGraphics.guiWidth() - width) / 2;
        int filledWidth = total <= 0 ? 0 : (int) Math.min(width, (long) width * killed / total);

        TableDeGuerre.dessiner(guiGraphics, HudStyle.VAGUE_CADRE, left - 3, TOP, width + 6, 18);
        TableDeGuerre.dessiner(guiGraphics, HudStyle.VAGUE_EMBOUT_GAUCHE, left - 10, TOP, 8, 18);
        TableDeGuerre.dessiner(guiGraphics, HudStyle.VAGUE_EMBOUT_DROITE, left + width + 3, TOP, 8, 18);
        HudStyle.coupeeADroite(guiGraphics, HudStyle.VAGUE_PLEIN, left, TOP + 3, filledWidth);

        Component text = Component.translatable("dungeon_defenders.hud.wave_enemies", killed, total);
        guiGraphics.centeredText(minecraft.font, text, guiGraphics.guiWidth() / 2, TOP + 5, HudStyle.BLANC);
    }
}
