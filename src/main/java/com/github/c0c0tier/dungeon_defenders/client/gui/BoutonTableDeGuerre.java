package com.github.c0c0tier.dungeon_defenders.client.gui;

import java.util.function.BooleanSupplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.network.chat.Component;

/**
 * Un bouton du style « table de guerre » ({@link TableDeGuerre}) : planche de bois, ruban de difficulté ou flèche, dans
 * l'état normal, survolé, choisi ou grisé. Son rectangle comprend l'ombre peinte (2 px à droite et en bas).
 */
public class BoutonTableDeGuerre extends AbstractButton {
    /** La forme du bouton : la texture, et si elle a un état « choisi » qui décale le libellé. */
    public enum Sorte {
        PLANCHE, GRANDE_PLANCHE, DANGER, RUBAN, FLECHE
    }

    private final Sorte sorte;
    private final TableDeGuerre.Texture texture;
    private final BooleanSupplier choisi;
    private final Runnable action;

    public BoutonTableDeGuerre(int x, int y, int l, int h, Component libelle, Sorte sorte, TableDeGuerre.Texture texture,
            BooleanSupplier choisi, Runnable action) {
        super(x, y, l, h, libelle);
        this.sorte = sorte;
        this.texture = texture;
        this.choisi = choisi;
        this.action = action;
    }

    @Override
    public void onPress(InputWithModifiers input) {
        this.action.run();
    }

    @Override
    protected void extractContents(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        boolean estChoisi = this.active && this.choisi.getAsBoolean() && this.sorte != Sorte.DANGER;
        boolean survol = this.active && !estChoisi && this.isHoveredOrFocused();
        String etat = !this.active ? "grise" : estChoisi ? "choisi" : survol ? "survol" : "normal";
        // Grisé, le bouton danger est le bouton grisé ordinaire.
        TableDeGuerre.Texture t = this.sorte == Sorte.DANGER && !this.active ? TableDeGuerre.BOUTON : this.texture;
        TableDeGuerre.dessiner(g, t.etat(etat), getX(), getY(), getWidth(), getHeight());
        if (this.sorte == Sorte.FLECHE || getMessage().getString().isEmpty()) {
            return;
        }
        int couleur = !this.active ? TableDeGuerre.TEXTE_GRISE
                : estChoisi ? (this.sorte == Sorte.RUBAN ? TableDeGuerre.TEXTE_SURVOL : TableDeGuerre.TEXTE_CHOISI)
                : survol ? TableDeGuerre.TEXTE_SURVOL : TableDeGuerre.TEXTE_NORMAL;
        Font font = Minecraft.getInstance().font;
        // Taille utile : sans l'ombre peinte. Choisi : enfoncé d'1 px ; un ruban choisi laisse la place à sa rosette.
        int utileL = getWidth() - 2;
        int utileH = getHeight() - 2;
        int decalageX = estChoisi && this.sorte == Sorte.RUBAN ? 5 : 0;
        int decalageY = estChoisi ? 1 : 0;
        int largeurTexte = font.width(getMessage());
        int x = getX() + (utileL - largeurTexte) / 2 + decalageX;
        int y = getY() + (utileH - font.lineHeight) / 2 + 1 + decalageY;
        g.text(font, getMessage(), x, y, couleur, true);
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        defaultButtonNarrationText(output);
    }
}
