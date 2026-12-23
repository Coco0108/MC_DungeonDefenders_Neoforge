package com.github.c0c0tier.dungeon_defenders.client.gui.screen;

import com.github.c0c0tier.dungeon_defenders.MapEditor;
import com.github.c0c0tier.dungeon_defenders.MapEditorRules;
import com.github.c0c0tier.dungeon_defenders.build.PieceListPayload;
import com.github.c0c0tier.dungeon_defenders.client.BuildClientEvents;
import com.github.c0c0tier.dungeon_defenders.client.gui.BoutonTableDeGuerre;
import com.github.c0c0tier.dungeon_defenders.client.gui.TableDeGuerre;
import com.github.c0c0tier.dungeon_defenders.network.MapEditorActionPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;
import java.util.stream.Collectors;

/**
 * Les outils de construction en menus : un onglet par famille, les blocs choisis à l'image. Chaque bouton lance la
 * commande {@code /dd_build} correspondante puis ferme l'écran, pour voir le résultat (et le message du serveur) ;
 * l'onglet et les réglages sont retenus d'une ouverture à l'autre.
 */
public class BuildMenuScreen extends Screen {

    public enum Tab {
        SELECTION, SHAPES, BRUSH, COPY, LIBRARY, MAP
    }

    private static final int PANEL_W = 380;
    private static final int PANEL_H = 224;
    private static final int SLOTS = 4;
    private static final String KEY = "dungeon_defenders.build_menu.";
    private static final String[] ORIENTATIONS = {"", "90", "180", "270", "miroir_x", "miroir_z"};
    private static final String[] DIRECTIONS = {"", "haut", "bas", "nord", "sud", "est", "ouest"};

    // Les réglages, gardés tant que le jeu tourne.
    private static Tab tab = Tab.SELECTION;
    private static final BlockPickerScreen.@Nullable Choice[] palette = new BlockPickerScreen.Choice[SLOTS];
    private static final int[] weights = {1, 1, 1, 1};
    private static int pathWidth = 3;
    private static int smoothPasses = 1;
    private static int radius = 6;
    private static int height = 6;
    private static boolean hollow;
    private static int brushRadius = 3;
    private static int count = 2;
    private static int orientation;
    private static int direction;
    private static String mapName = "";
    // La bibliothèque : reçue du serveur, avec le morceau choisi et le nom tapé.
    private static List<PieceListPayload.Piece> library = List.of();
    private static String pickedPiece = "";
    private static String pieceName = "";
    private static int pieceScroll;
    private static final int PIECE_ROWS = 10;

    /** Un réglage « − valeur + » : les boutons sont posés par init, le texte dessiné à chaque image. */
    private record Stepper(int x, int y, String key, IntSupplier value) {
    }

    private final List<Stepper> steppers = new ArrayList<>();
    private int left;
    private int top;

    public BuildMenuScreen() {
        super(Component.translatable(KEY + "title"));
    }

    public BuildMenuScreen(Tab start) {
        this();
        tab = start;
    }

    @Override
    public void added() {
        super.added();
        if (tab == Tab.LIBRARY) {
            askLibrary();
        }
    }

    private boolean usesPalette() {
        return tab == Tab.SELECTION || tab == Tab.SHAPES || tab == Tab.BRUSH;
    }

    @Override
    protected void init() {
        super.init();
        this.left = (this.width - PANEL_W) / 2;
        this.top = Math.max(6, (this.height - PANEL_H) / 2);
        this.steppers.clear();
        for (Tab each : Tab.values()) {
            this.addRenderableWidget(new BoutonTableDeGuerre(this.left + 10 + each.ordinal() * 60, this.top + 18, 60, 18,
                    Component.translatable(KEY + "tab." + each.name().toLowerCase(java.util.Locale.ROOT)),
                    BoutonTableDeGuerre.Sorte.PLANCHE, TableDeGuerre.BOUTON, () -> tab == each, () -> {
                        tab = each;
                        this.rebuildWidgets();
                        if (each == Tab.LIBRARY) {
                            askLibrary();
                        }
                    }));
        }
        switch (tab) {
            case SELECTION -> initSelection();
            case SHAPES -> initShapes();
            case BRUSH -> initBrush();
            case COPY -> initCopy();
            case LIBRARY -> initLibrary();
            case MAP -> initMap();
        }
        int footer = this.top + PANEL_H - 24;
        button(0, footer, 86, "undo", () -> run("annuler"));
        button(90, footer, 86, "redo", () -> run("refaire"));
        button(180, footer, 86, "manual", () -> Minecraft.getInstance().setScreen(new ManualScreen()));
        button(270, footer, 86, "close", this::onClose);
    }

    /** Un bouton à (dx depuis la marge gauche, y), libellé {@code build_menu.<key>}. */
    private BoutonTableDeGuerre button(int dx, int y, int width, String key, Runnable action) {
        return button(dx, y, width, Component.translatable(KEY + key), action);
    }

    private BoutonTableDeGuerre button(int dx, int y, int width, Component label, Runnable action) {
        return this.addRenderableWidget(new BoutonTableDeGuerre(this.left + 12 + dx, y, width, 18, label,
                BoutonTableDeGuerre.Sorte.PLANCHE, TableDeGuerre.BOUTON, () -> false, action));
    }

    private void stepper(int dx, int y, String key, IntSupplier value, IntConsumer set, int min, int max) {
        int x = this.left + 12 + dx;
        this.steppers.add(new Stepper(x + 20, y, key, value));
        button(dx, y, 18, Component.literal("−"), () -> set.accept(Math.max(min, value.getAsInt() - (this.minecraft.hasShiftDown() ? 5 : 1))));
        button(dx + 96, y, 18, Component.literal("+"), () -> set.accept(Math.min(max, value.getAsInt() + (this.minecraft.hasShiftDown() ? 5 : 1))));
    }

    private void initSelection() {
        int y = this.top + 74;
        button(0, y, 116, "corner1", () -> run("pos1"));
        button(120, y, 116, "corner2", () -> run("pos2"));
        y += 24;
        withBlocks(button(0, y, 116, "fill", () -> run("remplir " + blocks())));
        withBlocks(button(120, y, 116, "walls", () -> run("murs " + blocks())));
        button(240, y, 116, "clear", () -> run("vider"));
        y += 22;
        // Le bloc à remplacer se choisit à la volée ; les blocs de remplacement sont ceux de la palette.
        withBlocks(button(0, y, 116, "replace", () -> Minecraft.getInstance().setScreen(
                new BlockPickerScreen(this, choice -> run("remplacer " + choice.id() + " " + blocks())))));
        button(120, y, 116, "naturalize", () -> run("habiller"));
        button(240, y, 116, "smooth", () -> run("lisser " + smoothPasses));
        y += 22;
        withBlocks(button(0, y, 116, "line", () -> run("ligne " + blocks())));
        withBlocks(button(120, y, 116, "path", () -> run("chemin " + pathWidth + " " + blocks())));
        y += 22;
        stepper(120, y, "width", () -> pathWidth, v -> pathWidth = v, 1, 8);
        stepper(240, y, "passes", () -> smoothPasses, v -> smoothPasses = v, 1, 10);
    }

    private void initShapes() {
        int y = this.top + 74;
        stepper(0, y, "radius", () -> radius, v -> radius = v, 1, 64);
        stepper(120, y, "height", () -> height, v -> height = v, 1, 256);
        button(240, y, 116, hollow ? "hollow" : "solid", () -> {
            hollow = !hollow;
            this.rebuildWidgets();
        });
        y += 28;
        String suffix = hollow ? "_creuse " : " ";
        withBlocks(button(0, y, 176, "sphere", () -> run("sphere" + suffix + radius + " " + blocks())));
        withBlocks(button(180, y, 176, "cylinder", () -> run("cylindre" + suffix + radius + " " + height + " " + blocks())));
    }

    private void initBrush() {
        int y = this.top + 74;
        stepper(0, y, "radius", () -> brushRadius, v -> brushRadius = v, 1, 24);
        withBlocks(button(120, y, 236, "set_brush", () -> run("pinceau " + brushRadius + " " + blocks())));
    }

    private void initCopy() {
        int y = this.top + 48;
        button(0, y, 116, "copy", () -> run("copier"));
        button(120, y, 116, "paste", () -> run("coller " + ORIENTATIONS[orientation]));
        button(240, y, 116, Component.translatable(KEY + "orientation." + orientation), () -> {
            orientation = (orientation + 1) % ORIENTATIONS.length;
            this.rebuildWidgets();
        });
        y += 28;
        button(0, y, 176, "mirror_x", () -> run("symetrie x"));
        button(180, y, 176, "mirror_z", () -> run("symetrie z"));
        y += 28;
        stepper(0, y, "count", () -> count, v -> count = v, 1, 256);
        button(120, y, 236, Component.translatable(KEY + "direction." + direction), () -> {
            direction = (direction + 1) % DIRECTIONS.length;
            this.rebuildWidgets();
        });
        y += 22;
        button(0, y, 176, "stack", () -> run("empiler " + count + " " + DIRECTIONS[direction]));
        button(180, y, 176, "move", () -> run("deplacer " + count + " " + DIRECTIONS[direction]));
    }

    /** La liste arrivée du serveur : rafraîchit l'onglet s'il est ouvert. */
    public static void pieces(List<PieceListPayload.Piece> received) {
        library = received;
        if (Minecraft.getInstance().screen instanceof BuildMenuScreen menu) {
            menu.rebuildWidgets();
        }
    }

    private static void askLibrary() {
        var player = Minecraft.getInstance().player;
        if (player != null) {
            player.connection.sendCommand("dd_build morceau liste");
        }
    }

    private static PieceListPayload.@Nullable Piece picked() {
        return library.stream().filter(piece -> piece.id().equals(pickedPiece)).findFirst().orElse(null);
    }

    private static String shortName(String id) {
        return id.substring(id.lastIndexOf('/') + 1).replace('_', ' ');
    }

    private void initLibrary() {
        PieceListPayload.Piece piece = picked();
        int y = this.top + 84;
        button(184, y, 172, Component.translatable(KEY + "orientation." + orientation), () -> {
            orientation = (orientation + 1) % ORIENTATIONS.length;
            this.rebuildWidgets();
        });
        y += 22;
        button(184, y, 172, "place", () -> run("morceau poser " + pickedPiece + " " + ORIENTATIONS[orientation]))
                .active = piece != null;
        y += 22;
        button(184, y, 84, "export_piece", () -> run("morceau exporter " + pickedPiece))
                .active = piece != null && !piece.locked();
        button(272, y, 84, "delete", () -> confirm("delete_piece", shortName(pickedPiece),
                () -> run("morceau supprimer " + pickedPiece))).active = piece != null && !piece.locked();

        y = this.top + 167;
        EditBox name = new EditBox(this.font, this.left + 14, y + 1, 172, 16, Component.empty());
        name.setMaxLength(MapEditorRules.MAX_NAME_LENGTH);
        name.setHint(Component.translatable(KEY + "piece_name"));
        name.setValue(pieceName);
        this.addRenderableWidget(name);
        BoutonTableDeGuerre save = button(180, y, 176, "save_piece", () -> {
            boolean taken = library.stream().anyMatch(other -> !other.locked()
                    && other.id().equals(pieceId(pieceName)));
            if (taken) {
                confirm("replace_piece", pieceName, () -> run("morceau enregistrer " + pieceName));
            } else {
                run("morceau enregistrer " + pieceName);
            }
        });
        save.active = !pieceId(pieceName).isEmpty();
        name.setResponder(text -> {
            pieceName = text;
            save.active = !pieceId(text).isEmpty();
        });
    }

    /** L'identifiant que prendrait un morceau de ce nom, ou vide si le nom ne convient pas. */
    private static String pieceId(String typed) {
        var id = MapEditorRules.userMapId(typed);
        return id == null ? "" : id.toString().replace(":map/", ":morceau/");
    }

    private void confirm(String key, String name, Runnable yes) {
        Minecraft.getInstance().setScreen(new ConfirmScreen(answer -> {
            if (answer) {
                yes.run();
            } else {
                Minecraft.getInstance().setScreen(this);
            }
        }, Component.translatable(KEY + key, name), Component.empty()));
    }

    private void initMap() {
        int y = this.top + 48;
        button(0, y, 116, "check", () -> run("verifier"));
        button(120, y, 116, "test", () -> run("tester"));
        button(240, y, 116, "workshop", () -> {
            var connection = Minecraft.getInstance().getConnection();
            if (connection != null) {
                connection.send(new MapEditorActionPayload(MapEditor.Action.OPEN, "").toVanillaServerbound());
            }
            this.onClose();
        });
        y += 28;
        button(0, y, 176, "export", () -> run("exporter"));
        button(180, y, 176, "import", () -> run("importer"));
        y += 22;
        button(0, y, 116, "waves", () -> run("vagues"));
        button(120, y, 116, "versions", () -> run("version liste"));
        button(240, y, 116, Component.translatable(KEY + (BuildClientEvents.showLimits() ? "limits_on" : "limits_off")), () -> {
            BuildClientEvents.toggleLimits();
            this.rebuildWidgets();
        });
        y += 28;
        EditBox name = new EditBox(this.font, this.left + 14, y + 1, 172, 16, Component.empty());
        name.setMaxLength(MapEditorRules.MAX_NAME_LENGTH);
        name.setHint(Component.translatable("dungeon_defenders.map_editor.name_hint"));
        name.setValue(mapName);
        this.addRenderableWidget(name);
        BoutonTableDeGuerre save = button(180, y, 176, "save_selection", () -> run("enregistrer " + mapName));
        save.active = MapEditorRules.userMapId(mapName) != null;
        name.setResponder(text -> {
            mapName = text;
            save.active = MapEditorRules.userMapId(text) != null;
        });
    }

    /** Grise un bouton qui a besoin de blocs tant que la palette est vide. */
    private void withBlocks(BoutonTableDeGuerre button) {
        button.active = !blocks().isEmpty();
    }

    /** La palette au format de la commande : « 3%minecraft:stone,1%minecraft:andesite ». */
    private static String blocks() {
        return java.util.stream.IntStream.range(0, SLOTS)
                .filter(i -> palette[i] != null)
                .mapToObj(i -> weights[i] + "%" + palette[i].id())
                .collect(Collectors.joining(","));
    }

    private void run(String command) {
        var player = Minecraft.getInstance().player;
        if (player != null) {
            player.connection.sendCommand(("dd_build " + command).strip());
        }
        Minecraft.getInstance().setScreen(null);
    }

    private int slotAt(double x, double y) {
        if (!usesPalette() || y < this.top + 44 || y >= this.top + 64) {
            return -1;
        }
        int dx = (int) Math.floor(x - this.left - 60);
        return dx >= 0 && dx < SLOTS * 24 && dx % 24 < 20 ? dx / 24 : -1;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (tab == Tab.LIBRARY && event.x() >= this.left + 14 && event.x() < this.left + 188
                && event.y() >= this.top + 44 && event.y() < this.top + 44 + PIECE_ROWS * 12) {
            int index = pieceScroll + (int) ((event.y() - this.top - 44) / 12);
            if (index < library.size()) {
                pickedPiece = library.get(index).id();
                this.rebuildWidgets();
                return true;
            }
        }
        int slot = slotAt(event.x(), event.y());
        if (slot < 0) {
            return super.mouseClicked(event, doubleClick);
        }
        if (event.button() == 1) {
            palette[slot] = null;
            weights[slot] = 1;
            this.rebuildWidgets();
        } else {
            Minecraft.getInstance().setScreen(new BlockPickerScreen(this, choice -> {
                palette[slot] = choice;
                Minecraft.getInstance().setScreen(this);
            }));
        }
        return true;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (tab == Tab.LIBRARY) {
            pieceScroll = Math.clamp(pieceScroll - (int) Math.signum(scrollY), 0, Math.max(0, library.size() - PIECE_ROWS));
            return true;
        }
        int slot = slotAt(mouseX, mouseY);
        if (slot >= 0 && palette[slot] != null) {
            weights[slot] = Math.clamp(weights[slot] + (int) Math.signum(scrollY), 1, 99);
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(g, mouseX, mouseY, partialTick);
        TableDeGuerre.ombre(g, this.left, this.top, PANEL_W, PANEL_H, 4);
        TableDeGuerre.dessiner(g, TableDeGuerre.FOND_BOIS, this.left, this.top, PANEL_W, PANEL_H);
        TableDeGuerre.dessiner(g, TableDeGuerre.CADRE_LAITON, this.left, this.top, PANEL_W, PANEL_H);
        g.text(this.font, this.getTitle(), this.left + (PANEL_W - this.font.width(this.getTitle())) / 2, this.top + 7,
                TableDeGuerre.TEXTE_CHOISI, true);
        if (tab == Tab.LIBRARY) {
            TableDeGuerre.dessiner(g, TableDeGuerre.CREUX, this.left + 12, this.top + 42, 178, PIECE_ROWS * 12 + 4);
            TableDeGuerre.dessiner(g, TableDeGuerre.PARCHEMIN, this.left + 194, this.top + 42, PANEL_W - 202, 38);
        }
        if (usesPalette()) {
            for (int i = 0; i < SLOTS; i++) {
                TableDeGuerre.dessiner(g, TableDeGuerre.CREUX, this.left + 60 + i * 24, this.top + 44, 20, 20);
            }
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(g, mouseX, mouseY, partialTick);
        if (usesPalette()) {
            g.text(this.font, Component.translatable(KEY + "blocks"), this.left + 14, this.top + 50, TableDeGuerre.TEXTE_NORMAL, true);
            for (int i = 0; i < SLOTS; i++) {
                int x = this.left + 62 + i * 24;
                if (palette[i] == null) {
                    g.text(this.font, "+", x + 5, this.top + 50, TableDeGuerre.TEXTE_GRISE, true);
                } else {
                    g.item(palette[i].icon(), x, this.top + 46);
                    if (weights[i] > 1) {
                        g.text(this.font, "×" + weights[i], x + 6, this.top + 58, TableDeGuerre.TEXTE_CHOISI, true);
                    }
                }
            }
            g.textWithWordWrap(this.font, Component.translatable(KEY + "palette_hint"), this.left + 160, this.top + 45,
                    PANEL_W - 172, TableDeGuerre.TEXTE_GRISE);
        }
        for (Stepper stepper : this.steppers) {
            Component text = Component.translatable(KEY + stepper.key(), stepper.value().getAsInt());
            g.text(this.font, text, stepper.x() + (74 - this.font.width(text)) / 2, stepper.y() + 5, TableDeGuerre.TEXTE_NORMAL, true);
        }
        if (tab == Tab.BRUSH) {
            g.textWithWordWrap(this.font, Component.translatable(KEY + "brush_help"), this.left + 14, this.top + 106,
                    PANEL_W - 28, TableDeGuerre.TEXTE_NORMAL);
        } else if (tab == Tab.MAP) {
            g.textWithWordWrap(this.font, Component.translatable(KEY + "save_selection_help"), this.left + 14, this.top + 150,
                    PANEL_W - 28, TableDeGuerre.TEXTE_NORMAL);
        }
        if (tab == Tab.LIBRARY) {
            drawLibrary(g, mouseX, mouseY);
        }
        String size = BuildClientEvents.selectionSize();
        Component status = size == null ? Component.translatable(KEY + "no_selection")
                : Component.translatable(KEY + "selection", size);
        g.text(this.font, status, this.left + 14, this.top + PANEL_H - 36, TableDeGuerre.TEXTE_GRISE, true);

        int slot = slotAt(mouseX, mouseY);
        if (slot >= 0 && palette[slot] != null) {
            g.setTooltipForNextFrame(this.font, palette[slot].block().getName(), mouseX, mouseY);
        }
    }

    private void drawLibrary(GuiGraphicsExtractor g, int mouseX, int mouseY) {
        pieceScroll = Math.clamp(pieceScroll, 0, Math.max(0, library.size() - PIECE_ROWS));
        for (int row = 0; row < PIECE_ROWS && pieceScroll + row < library.size(); row++) {
            PieceListPayload.Piece piece = library.get(pieceScroll + row);
            int x = this.left + 14;
            int y = this.top + 44 + row * 12;
            if (piece.id().equals(pickedPiece)) {
                g.fill(x, y, x + 174, y + 12, 0x66FFD86B);
            } else if (mouseX >= x && mouseX < x + 174 && mouseY >= y && mouseY < y + 12) {
                g.fill(x, y, x + 174, y + 12, 0x33FFFFFF);
            }
            String label = (piece.locked() ? "❖ " : "") + shortName(piece.id());
            g.text(this.font, this.font.plainSubstrByWidth(label, 170), x + 2, y + 2,
                    piece.locked() ? TableDeGuerre.TEXTE_GRISE : TableDeGuerre.TEXTE_NORMAL, true);
        }
        if (library.isEmpty()) {
            g.textWithWordWrap(this.font, Component.translatable(KEY + "library_empty"), this.left + 18, this.top + 48, 164,
                    TableDeGuerre.TEXTE_GRISE);
        }
        PieceListPayload.Piece piece = picked();
        int x = this.left + 202;
        if (piece == null) {
            g.textWithWordWrap(this.font, Component.translatable(KEY + "pick_piece"), x, this.top + 50, PANEL_W - 218,
                    TableDeGuerre.ENCRE_PALE, false);
        } else {
            g.text(this.font, this.font.plainSubstrByWidth(shortName(piece.id()), PANEL_W - 218), x, this.top + 48,
                    TableDeGuerre.ENCRE, false);
            g.text(this.font, piece.x() + " × " + piece.y() + " × " + piece.z()
                    + (piece.locked() ? "  ❖" : ""), x, this.top + 62, TableDeGuerre.ENCRE_PALE, false);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
