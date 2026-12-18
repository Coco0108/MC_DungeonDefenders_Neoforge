package com.github.c0c0tier.dungeon_defenders.client.gui;

import com.github.c0c0tier.dungeon_defenders.init.GamePhase;
import com.github.c0c0tier.dungeon_defenders.init.ModAttachments;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.client.gui.GuiLayer;

// Overlay minimal : juste du texte (pas de jauge, contrairement au mana/vie/expérience), en
// haut à droite. Le déroulement des vagues (déclenchement, victoire/défaite) n'existe pas
// encore, voir 05-etat-et-problemes-connus.md. C'est un état du monde (Level), pas du
// joueur : lu depuis Minecraft.level, pas Minecraft.player.
public class WaveOverlay implements GuiLayer {
    // Plaque (w − 107, 23, 104, 22) : « 3/10 » sur une touche à l'encre, « Vague » à côté, la phase dessous (PhaseOverlay).
    static final int PLAQUE_LARGEUR = 104;
    static final int PLAQUE_HAUTEUR = 22;
    static final int PLAQUE_Y = 23;
    static final int PLAQUE_MARGE_DROITE = 3;

    static int plaqueX(GuiGraphicsExtractor guiGraphics) {
        return guiGraphics.guiWidth() - PLAQUE_LARGEUR - PLAQUE_MARGE_DROITE;
    }

    @Override
    public void render(GuiGraphicsExtractor guiGraphics, DeltaTracker deltaTracker) {
        Minecraft minecraft = Minecraft.getInstance();
        Level level = minecraft.level;
        if (level == null || minecraft.options.hideGui) {
            return;
        }

        int plaqueX = plaqueX(guiGraphics);
        // La plaque reste à la Taverne : la phase s'y écrit aussi.
        TableDeGuerre.dessiner(guiGraphics, HudStyle.PLAQUE, plaqueX, PLAQUE_Y, PLAQUE_LARGEUR, PLAQUE_HAUTEUR);

        // Pas de vague à la Taverne : il n'y a pas de partie en cours.
        if (!GamePhase.of(level).isInGame()) {
            return;
        }

        int currentWave = level.getData(ModAttachments.CURRENT_WAVE);
        int maxWave = ModAttachments.waveCount(level);
        String count = currentWave + "/" + maxWave;
        TableDeGuerre.dessiner(guiGraphics, HudStyle.TOUCHE, plaqueX + 5, PLAQUE_Y + 2, 30, 12);
        guiGraphics.centeredText(minecraft.font, count, plaqueX + 5 + 15, PLAQUE_Y + 4, TableDeGuerre.ENCRE);
        guiGraphics.text(minecraft.font, Component.translatable("dungeon_defenders.hud.wave_label"),
                plaqueX + 38, PLAQUE_Y + 4, HudStyle.CREME);
    }
}
