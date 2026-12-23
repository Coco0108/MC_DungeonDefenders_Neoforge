package com.github.c0c0tier.dungeon_defenders.client.gui.screen;

import com.github.c0c0tier.dungeon_defenders.build.VersionListPayload;
import com.github.c0c0tier.dungeon_defenders.client.gui.BoutonTableDeGuerre;
import com.github.c0c0tier.dungeon_defenders.client.gui.TableDeGuerre;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.List;

/**
 * Les versions gardées de la map en cours d'édition : une copie toutes les cinq minutes, une avant chaque action qui
 * efface la construction. « Restaurer » remet la construction dans l'état choisi (l'état actuel est gardé d'abord).
 */
public class VersionsScreen extends Screen {

    private static final int PANEL_W = 300;
    private static final int PANEL_H = 214;
    private static final int ROWS = 11;
    private static final String KEY = "dungeon_defenders.versions.";

    private static int scroll;
    private List<VersionListPayload.Version> versions;
    private String picked = "";
    private int left;
    private int top;

    public VersionsScreen(List<VersionListPayload.Version> versions) {
        super(Component.translatable(KEY + "title"));
        this.versions = versions;
    }

    /** La liste arrivée du serveur : met à jour l'écran ouvert, ou l'ouvre. */
    public static void received(List<VersionListPayload.Version> versions) {
        if (Minecraft.getInstance().screen instanceof VersionsScreen open) {
            open.versions = versions;
            open.rebuildWidgets();
        } else {
            Minecraft.getInstance().setScreen(new VersionsScreen(versions));
        }
    }

    @Override
    protected void init() {
        super.init();
        this.left = (this.width - PANEL_W) / 2;
        this.top = Math.max(6, (this.height - PANEL_H) / 2);
        int y = this.top + PANEL_H - 24;
        button(10, y, 96, "keep", () -> command("version garder"), true);
        button(110, y, 96, "restore", () -> {
            String file = this.picked;
            Minecraft.getInstance().setScreen(new ConfirmScreen(answer -> {
                Minecraft.getInstance().setScreen(null);
                if (answer) {
                    command("version restaurer \"" + file + "\"");
                }
            }, Component.translatable(KEY + "confirm", format(file)), Component.translatable(KEY + "confirm_detail")));
        }, !this.picked.isEmpty());
        button(PANEL_W - 86, y, 76, "close", this::onClose, true);
    }

    private void button(int dx, int y, int width, String key, Runnable action, boolean active) {
        BoutonTableDeGuerre button = this.addRenderableWidget(new BoutonTableDeGuerre(this.left + dx, y, width, 18,
                Component.translatable(KEY + key), BoutonTableDeGuerre.Sorte.PLANCHE, TableDeGuerre.BOUTON, () -> false, action));
        button.active = active;
    }

    private static void command(String text) {
        var player = Minecraft.getInstance().player;
        if (player != null) {
            player.connection.sendCommand("dd_build " + text);
        }
    }

    /** « 20261223-141500 » → « 23/12 14:15:00 ». */
    private static String format(String fileOrStamp) {
        String s = fileOrStamp.length() >= 15 ? fileOrStamp : "00000000-000000";
        return s.substring(6, 8) + "/" + s.substring(4, 6) + " " + s.substring(9, 11) + ":" + s.substring(11, 13) + ":" + s.substring(13, 15);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.x() >= this.left + 14 && event.x() < this.left + PANEL_W - 14 && event.y() >= this.top + 44
                && event.y() < this.top + 44 + ROWS * 12) {
            int index = scroll + (int) ((event.y() - this.top - 44) / 12);
            if (index < this.versions.size()) {
                this.picked = this.versions.get(index).file();
                this.rebuildWidgets();
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        scroll = Math.clamp(scroll - (int) Math.signum(scrollY), 0, Math.max(0, this.versions.size() - ROWS));
        return true;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(g, mouseX, mouseY, partialTick);
        TableDeGuerre.ombre(g, this.left, this.top, PANEL_W, PANEL_H, 4);
        TableDeGuerre.dessiner(g, TableDeGuerre.FOND_BOIS, this.left, this.top, PANEL_W, PANEL_H);
        TableDeGuerre.dessiner(g, TableDeGuerre.CADRE_LAITON, this.left, this.top, PANEL_W, PANEL_H);
        TableDeGuerre.dessiner(g, TableDeGuerre.CREUX, this.left + 12, this.top + 42, PANEL_W - 24, ROWS * 12 + 4);
        g.text(this.font, this.getTitle(), this.left + (PANEL_W - this.font.width(this.getTitle())) / 2, this.top + 7,
                TableDeGuerre.TEXTE_CHOISI, true);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(g, mouseX, mouseY, partialTick);
        g.textWithWordWrap(this.font, Component.translatable(KEY + "help"), this.left + 14, this.top + 20, PANEL_W - 28,
                TableDeGuerre.TEXTE_GRISE);
        scroll = Math.clamp(scroll, 0, Math.max(0, this.versions.size() - ROWS));
        if (this.versions.isEmpty()) {
            g.textWithWordWrap(this.font, Component.translatable(KEY + "empty"), this.left + 18, this.top + 48, PANEL_W - 36,
                    TableDeGuerre.TEXTE_GRISE);
            return;
        }
        for (int row = 0; row < ROWS && scroll + row < this.versions.size(); row++) {
            VersionListPayload.Version version = this.versions.get(scroll + row);
            int x = this.left + 14;
            int y = this.top + 44 + row * 12;
            if (version.file().equals(this.picked)) {
                g.fill(x, y, x + PANEL_W - 28, y + 12, 0x66FFD86B);
            } else if (mouseX >= x && mouseX < x + PANEL_W - 28 && mouseY >= y && mouseY < y + 12) {
                g.fill(x, y, x + PANEL_W - 28, y + 12, 0x33FFFFFF);
            }
            g.text(this.font, format(version.stamp()) + "   " + Component.translatable(KEY + "reason." + version.reason()).getString(),
                    x + 2, y + 2, TableDeGuerre.TEXTE_NORMAL, true);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
