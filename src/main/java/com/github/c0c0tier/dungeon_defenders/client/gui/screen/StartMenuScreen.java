package com.github.c0c0tier.dungeon_defenders.client.gui.screen;

import com.github.c0c0tier.dungeon_defenders.client.gui.BoutonTableDeGuerre;
import com.github.c0c0tier.dungeon_defenders.client.gui.TableDeGuerre;
import com.github.c0c0tier.dungeon_defenders.network.EnterEditorPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * Le menu de départ (2026-12-14), à la connexion de qui peut modéliser des maps : « Jouer » ferme le menu (on est à la
 * taverne), « Modéliser des maps » envoie au vide de l'éditeur (MapEditor#enter).
 */
public class StartMenuScreen extends Screen {

    private static final int PANEL_W = 230;
    private static final int PANEL_H = 130;
    private int left;
    private int top;

    public StartMenuScreen() {
        super(Component.translatable("dungeon_defenders.start_menu.title"));
    }

    @Override
    protected void init() {
        super.init();
        this.left = (this.width - PANEL_W) / 2;
        this.top = (this.height - PANEL_H) / 2;
        this.addRenderableWidget(new BoutonTableDeGuerre(this.left + 25, this.top + 38, PANEL_W - 50, 24,
                Component.translatable("dungeon_defenders.start_menu.play"), BoutonTableDeGuerre.Sorte.GRANDE_PLANCHE,
                TableDeGuerre.BOUTON_GRAND, () -> false, this::onClose));
        this.addRenderableWidget(new BoutonTableDeGuerre(this.left + 25, this.top + 70, PANEL_W - 50, 24,
                Component.translatable("dungeon_defenders.start_menu.edit"), BoutonTableDeGuerre.Sorte.GRANDE_PLANCHE,
                TableDeGuerre.BOUTON_GRAND, () -> false, this::onEdit));
    }

    private void onEdit() {
        var connection = Minecraft.getInstance().getConnection();
        if (connection != null) {
            connection.send(new EnterEditorPayload().toVanillaServerbound());
        }
        this.onClose();
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(g, mouseX, mouseY, partialTick);
        TableDeGuerre.ombre(g, this.left, this.top, PANEL_W, PANEL_H, 4);
        TableDeGuerre.dessiner(g, TableDeGuerre.FOND_BOIS, this.left, this.top, PANEL_W, PANEL_H);
        TableDeGuerre.dessiner(g, TableDeGuerre.CADRE_LAITON, this.left, this.top, PANEL_W, PANEL_H);
        int titreL = 160;
        int titreX = this.left + (PANEL_W - titreL) / 2;
        TableDeGuerre.dessiner(g, TableDeGuerre.RUBAN_TITRE, titreX, this.top - 6, titreL, 18);
        g.text(this.font, this.getTitle(), titreX + (titreL - this.font.width(this.getTitle())) / 2, this.top - 2,
                TableDeGuerre.TEXTE_SURVOL, true);
        Component hint = Component.translatable("dungeon_defenders.start_menu.hint");
        g.text(this.font, hint, this.left + (PANEL_W - this.font.width(hint)) / 2, this.top + PANEL_H - 22, TableDeGuerre.TEXTE_GRISE, true);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
