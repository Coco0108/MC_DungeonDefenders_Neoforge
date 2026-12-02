package com.github.c0c0tier.dungeon_defenders.client.gui;

import com.github.c0c0tier.dungeon_defenders.init.ModAttachments;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.client.gui.GuiLayer;

// La plaque du joueur en haut à gauche (style v6, voir HudStyle) et sa ligne « Score : x » en or ; CharacterOverlay écrit
// le nom et le niveau sur la ligne du dessus, par-dessus cette plaque (elle est dessinée ici, en premier). "Score" =
// ModAttachments.SCORE, état de la Level (comme current_wave), pas du joueur.
public class ScoreOverlay implements GuiLayer {
    // Plaque (3, 23, 132, 22), textes en (8, 26) et (8, 35) : art/ui/hud/decoupe.md.
    static final int PLAQUE_X = 3;
    static final int PLAQUE_Y = 23;
    static final int PLAQUE_LARGEUR = 132;
    static final int PLAQUE_HAUTEUR = 22;
    static final int TEXTE_X = 8;
    static final int NOM_Y = 26;
    static final int SCORE_Y = 35;

    @Override
    public void render(GuiGraphicsExtractor guiGraphics, DeltaTracker deltaTracker) {
        Minecraft minecraft = Minecraft.getInstance();
        Level level = minecraft.level;
        if (level == null || minecraft.options.hideGui) {
            return;
        }

        TableDeGuerre.dessiner(guiGraphics, HudStyle.PLAQUE, PLAQUE_X, PLAQUE_Y, PLAQUE_LARGEUR, PLAQUE_HAUTEUR);
        int score = level.getData(ModAttachments.SCORE);
        Component text = Component.translatable("dungeon_defenders.hud.score", score);
        guiGraphics.text(minecraft.font, text, TEXTE_X, SCORE_Y, HudStyle.OR);
    }
}
