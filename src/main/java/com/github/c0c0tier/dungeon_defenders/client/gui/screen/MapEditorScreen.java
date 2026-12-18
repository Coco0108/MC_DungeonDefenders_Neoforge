package com.github.c0c0tier.dungeon_defenders.client.gui.screen;

import com.github.c0c0tier.dungeon_defenders.MapEditor;
import com.github.c0c0tier.dungeon_defenders.MapEditorRules;
import com.github.c0c0tier.dungeon_defenders.client.gui.BoutonTableDeGuerre;
import com.github.c0c0tier.dungeon_defenders.client.gui.TableDeGuerre;
import com.github.c0c0tier.dungeon_defenders.init.MapDefinition;
import com.github.c0c0tier.dungeon_defenders.network.MapEditorActionPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import java.util.List;

/**
 * L'interface de l'éditeur de maps (2026-12-14, ouverte par MapEditor#open) : prendre une map existante comme base,
 * repartir du vide, enregistrer (dans la map en cours si elle n'est pas de campagne) ou enregistrer sous un nom. Les maps
 * de campagne portent un cadenas : on les reprend comme base, on n'y enregistre pas. Le serveur applique et revérifie
 * tout (MapEditor#handle), qui renvoie l'interface rafraîchie après chaque action.
 */
public class MapEditorScreen extends Screen {

    private static final int PANEL_W = 380;
    private static final int PANEL_H = 214;
    private static final int ROW_H = 12;
    private static final int LIST_W = 170;
    private static final int LIST_ROWS = 13;

    private final List<MapDefinition> maps;
    private final String currentMap;
    private int left;
    private int top;
    private int scroll;
    private int selected = -1;
    private EditBox nameField;
    private BoutonTableDeGuerre baseButton;
    private BoutonTableDeGuerre saveButton;
    private BoutonTableDeGuerre saveAsButton;

    public MapEditorScreen(List<MapDefinition> maps, String currentMap) {
        super(Component.translatable("dungeon_defenders.map_editor.title"));
        this.maps = maps;
        this.currentMap = currentMap;
        for (int i = 0; i < maps.size(); i++) {
            if (maps.get(i).structureId().toString().equals(currentMap)) {
                this.selected = i;
                this.scroll = Math.max(0, i - LIST_ROWS / 2);
            }
        }
    }

    private boolean hasCurrent() {
        return !this.currentMap.isEmpty();
    }

    private boolean currentIsCampaign() {
        Identifier id = Identifier.tryParse(this.currentMap);
        return id != null && MapEditorRules.isCampaign(id);
    }

    @Override
    protected void init() {
        super.init();
        this.left = (this.width - PANEL_W) / 2;
        this.top = Math.max(6, (this.height - PANEL_H - 20) / 2);
        int rx = this.left + 200;
        int rw = PANEL_W - 200 - 14;

        this.baseButton = this.addRenderableWidget(new BoutonTableDeGuerre(rx, this.top + 88, rw, 18,
                Component.translatable("dungeon_defenders.map_editor.take_base"), BoutonTableDeGuerre.Sorte.PLANCHE,
                TableDeGuerre.BOUTON, () -> false, this::onTakeBase));
        this.addRenderableWidget(new BoutonTableDeGuerre(rx, this.top + 110, rw, 18,
                Component.translatable("dungeon_defenders.map_editor.new_blank"), BoutonTableDeGuerre.Sorte.PLANCHE,
                TableDeGuerre.BOUTON, () -> false, this::onNewBlank));

        this.nameField = new EditBox(this.font, rx + 2, this.top + 146, rw - 4, 16, Component.empty());
        this.nameField.setMaxLength(MapEditorRules.MAX_NAME_LENGTH);
        this.nameField.setHint(Component.translatable("dungeon_defenders.map_editor.name_hint"));
        this.nameField.setResponder(text -> updateButtons());
        this.addRenderableWidget(this.nameField);
        this.saveAsButton = this.addRenderableWidget(new BoutonTableDeGuerre(rx, this.top + 166, rw / 2 + 12, 18,
                Component.translatable("dungeon_defenders.map_editor.save_as"), BoutonTableDeGuerre.Sorte.PLANCHE,
                TableDeGuerre.BOUTON, () -> false, this::onSaveAs));
        this.saveButton = this.addRenderableWidget(new BoutonTableDeGuerre(rx + rw / 2 + 14, this.top + 166, rw - rw / 2 - 14, 18,
                Component.translatable("dungeon_defenders.map_editor.save"), BoutonTableDeGuerre.Sorte.PLANCHE,
                TableDeGuerre.BOUTON, () -> false, () -> send(MapEditor.Action.SAVE, "")));
        this.addRenderableWidget(new BoutonTableDeGuerre(this.left + 14, this.top + PANEL_H - 24, 110, 18,
                Component.translatable("dungeon_defenders.map_editor.leave"), BoutonTableDeGuerre.Sorte.DANGER,
                TableDeGuerre.BOUTON_DANGER, () -> false, this::onLeave));
        BoutonTableDeGuerre testButton = this.addRenderableWidget(new BoutonTableDeGuerre(this.left + 128, this.top + PANEL_H - 24, 68, 18,
                Component.translatable("dungeon_defenders.map_editor.test"), BoutonTableDeGuerre.Sorte.PLANCHE,
                TableDeGuerre.BOUTON, () -> false, () -> {
                    send(MapEditor.Action.TEST, "");
                    Minecraft.getInstance().setScreen(null);
                }));
        testButton.active = hasCurrent() && !currentIsCampaign();
        this.addRenderableWidget(new BoutonTableDeGuerre(rx, this.top + PANEL_H - 24, rw, 18,
                Component.translatable("gui.done"), BoutonTableDeGuerre.Sorte.PLANCHE,
                TableDeGuerre.BOUTON, () -> false, this::onClose));
        // Sous le panneau : les menus de construction et le manuel.
        this.addRenderableWidget(new BoutonTableDeGuerre(this.left + 14, this.top + PANEL_H + 2, 170, 18,
                Component.translatable("dungeon_defenders.build_menu.open"), BoutonTableDeGuerre.Sorte.PLANCHE,
                TableDeGuerre.BOUTON, () -> false, () -> Minecraft.getInstance().setScreen(new BuildMenuScreen())));
        this.addRenderableWidget(new BoutonTableDeGuerre(this.left + 200, this.top + PANEL_H + 2, PANEL_W - 214, 18,
                Component.translatable("item.dungeon_defenders.build_manual"), BoutonTableDeGuerre.Sorte.PLANCHE,
                TableDeGuerre.BOUTON, () -> false, () -> Minecraft.getInstance().setScreen(new ManualScreen())));
        updateButtons();
    }

    private void updateButtons() {
        this.baseButton.active = this.selected >= 0;
        this.saveButton.active = hasCurrent() && !currentIsCampaign();
        Identifier target = MapEditorRules.userMapId(this.nameField.getValue());
        this.saveAsButton.active = target != null;
        boolean replaces = target != null && this.maps.stream().anyMatch(map -> map.structureId().equals(target));
        this.saveAsButton.setMessage(Component.translatable(replaces
                ? "dungeon_defenders.map_editor.replace" : "dungeon_defenders.map_editor.save_as"));
    }

    private void send(MapEditor.Action action, String argument) {
        var connection = Minecraft.getInstance().getConnection();
        if (connection != null) {
            connection.send(new MapEditorActionPayload(action, argument).toVanillaServerbound());
        }
    }

    private void confirm(String key, Runnable onYes) {
        Minecraft minecraft = Minecraft.getInstance();
        minecraft.setScreen(new ConfirmScreen(yes -> {
            if (yes) {
                onYes.run();
            } else {
                minecraft.setScreen(this);
            }
        }, Component.translatable(key + ".title"), Component.translatable(key + ".message")));
    }

    private void onTakeBase() {
        if (this.selected < 0) {
            return;
        }
        String id = this.maps.get(this.selected).structureId().toString();
        confirm("dungeon_defenders.map_editor.confirm_base", () -> send(MapEditor.Action.LOAD_BASE, id));
    }

    private void onNewBlank() {
        confirm("dungeon_defenders.map_editor.confirm_blank", () -> send(MapEditor.Action.NEW_BLANK, ""));
    }

    private void onSaveAs() {
        Identifier target = MapEditorRules.userMapId(this.nameField.getValue());
        if (target == null) {
            return;
        }
        boolean replaces = this.maps.stream().anyMatch(map -> map.structureId().equals(target));
        Runnable action = () -> send(MapEditor.Action.SAVE_AS, this.nameField.getValue());
        if (replaces) {
            confirm("dungeon_defenders.map_editor.confirm_replace", action);
        } else {
            action.run();
        }
    }

    private void onLeave() {
        confirm("dungeon_defenders.map_editor.confirm_leave", () -> {
            send(MapEditor.Action.LEAVE, "");
            Minecraft.getInstance().setScreen(null);
        });
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        int listX = this.left + 14;
        int listY = this.top + 34;
        if (event.x() >= listX && event.x() < listX + LIST_W && event.y() >= listY && event.y() < listY + LIST_ROWS * ROW_H) {
            int index = this.scroll + (int) ((event.y() - listY) / ROW_H);
            if (index < this.maps.size()) {
                this.selected = index;
                updateButtons();
                if (doubleClick) {
                    onTakeBase();
                }
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        int max = Math.max(0, this.maps.size() - LIST_ROWS);
        this.scroll = Math.clamp(this.scroll - (int) Math.signum(scrollY), 0, max);
        return true;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(g, mouseX, mouseY, partialTick);
        TableDeGuerre.ombre(g, this.left, this.top, PANEL_W, PANEL_H, 4);
        TableDeGuerre.dessiner(g, TableDeGuerre.FOND_BOIS, this.left, this.top, PANEL_W, PANEL_H);
        TableDeGuerre.dessiner(g, TableDeGuerre.CADRE_LAITON, this.left, this.top, PANEL_W, PANEL_H);
        int titreL = 180;
        int titreX = this.left + (PANEL_W - titreL) / 2;
        TableDeGuerre.dessiner(g, TableDeGuerre.RUBAN_TITRE, titreX, this.top - 4, titreL, 18);
        g.text(this.font, this.getTitle(), titreX + (titreL - this.font.width(this.getTitle())) / 2, this.top, TableDeGuerre.TEXTE_SURVOL, true);

        TableDeGuerre.dessiner(g, TableDeGuerre.CREUX, this.left + 12, this.top + 32, LIST_W + 4, LIST_ROWS * ROW_H + 4);
        TableDeGuerre.dessiner(g, TableDeGuerre.PARCHEMIN, this.left + 194, this.top + 28, PANEL_W - 194 - 8, 56);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(g, mouseX, mouseY, partialTick);
        int listX = this.left + 14;
        int listY = this.top + 34;
        for (int row = 0; row < LIST_ROWS; row++) {
            int index = this.scroll + row;
            if (index >= this.maps.size()) {
                break;
            }
            MapDefinition map = this.maps.get(index);
            int y = listY + row * ROW_H;
            boolean hovered = mouseX >= listX && mouseX < listX + LIST_W && mouseY >= y && mouseY < y + ROW_H;
            if (index == this.selected) {
                g.fill(listX, y, listX + LIST_W, y + ROW_H, 0x66FFD86B);
            } else if (hovered) {
                g.fill(listX, y, listX + LIST_W, y + ROW_H, 0x33FFFFFF);
            }
            boolean campaign = MapEditorRules.isCampaign(map.structureId());
            boolean current = map.structureId().toString().equals(this.currentMap);
            Component label = Component.literal((campaign ? "❖ " : "") + map.mapDisplayName().getString());
            int color = current ? TableDeGuerre.TEXTE_CHOISI : (campaign ? TableDeGuerre.TEXTE_GRISE : TableDeGuerre.TEXTE_NORMAL);
            g.text(this.font, fit(label, LIST_W - 4), listX + 2, y + 2, color, true);
        }

        int ix = this.left + 202;
        if (this.selected >= 0 && this.selected < this.maps.size()) {
            MapDefinition map = this.maps.get(this.selected);
            boolean campaign = MapEditorRules.isCampaign(map.structureId());
            g.text(this.font, fit(map.mapDisplayName(), PANEL_W - 214), ix, this.top + 33, TableDeGuerre.ENCRE, false);
            g.text(this.font, map.packDisplayName(), ix, this.top + 45, TableDeGuerre.ENCRE_PALE, false);
            g.text(this.font, Component.translatable(campaign ? "dungeon_defenders.map_editor.read_only" : "dungeon_defenders.map_editor.editable"),
                    ix, this.top + 60, campaign ? 0xFF8A2B1E : 0xFF2F6B2A, false);
        } else {
            g.text(this.font, Component.translatable("dungeon_defenders.map_editor.pick"), ix, this.top + 38, TableDeGuerre.ENCRE_PALE, false);
        }
        Component current = hasCurrent()
                ? Component.translatable("dungeon_defenders.map_editor.current", this.currentMap)
                : Component.translatable("dungeon_defenders.map_editor.current_blank");
        g.text(this.font, fit(current, PANEL_W - 214), ix, this.top + 132, TableDeGuerre.TEXTE_NORMAL, true);
        Component hint = Component.translatable(hasCurrent() && currentIsCampaign()
                ? "dungeon_defenders.map_editor.campaign_hint" : "dungeon_defenders.map_editor.save_hint");
        g.text(this.font, fit(hint, PANEL_W - 214), ix, this.top + 189 - 1, TableDeGuerre.TEXTE_GRISE, true);
    }

    private net.minecraft.util.FormattedCharSequence fit(Component text, int width) {
        return net.minecraft.locale.Language.getInstance().getVisualOrder(this.font.substrByWidth(text, width));
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
