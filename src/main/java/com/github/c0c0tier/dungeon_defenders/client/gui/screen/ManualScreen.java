package com.github.c0c0tier.dungeon_defenders.client.gui.screen;

import com.github.c0c0tier.dungeon_defenders.client.gui.BoutonTableDeGuerre;
import com.github.c0c0tier.dungeon_defenders.client.gui.TableDeGuerre;
import com.github.c0c0tier.dungeon_defenders.init.ModBlocks;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Util;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;

/**
 * Le manuel du cartographe : une page par geste, avec un petit schéma animé vu de dessus (des cases de blocs) au-dessus
 * du texte. Tout est dessiné avec les icônes du jeu : aucune texture à fournir. Les flèches du clavier tournent les pages.
 */
public class ManualScreen extends Screen {

    private static final int PANEL_W = 380;
    private static final int PANEL_H = 232;
    private static final int COLS = 28;
    private static final int ROWS = 7;
    private static final int CELL = 12;
    private static final String KEY = "dungeon_defenders.manual.";

    private enum Page {
        WELCOME, WORKSHOP, SELECT, FILL, SHAPES, BRUSH, COPY, STACK, LIBRARY, MARKERS, CHECK, SAVE
    }

    private static final int[][] PATH = {{4, 1}, {6, 1}, {8, 1}, {10, 2}, {11, 3}, {12, 4}, {13, 5}, {14, 5}, {15, 4},
            {16, 3}, {18, 2}, {20, 1}, {22, 1}};

    private static int page;
    private int left;
    private int top;
    private int gridX;
    private int gridY;

    public ManualScreen() {
        super(Component.translatable("item.dungeon_defenders.build_manual"));
    }

    @Override
    protected void init() {
        super.init();
        this.left = (this.width - PANEL_W) / 2;
        this.top = Math.max(4, (this.height - PANEL_H) / 2);
        this.gridX = this.left + (PANEL_W - COLS * CELL) / 2;
        this.gridY = this.top + 34;
        int y = this.top + PANEL_H - 24;
        this.addRenderableWidget(new BoutonTableDeGuerre(this.left + 12, y, 90, 18, Component.translatable(KEY + "previous"),
                BoutonTableDeGuerre.Sorte.PLANCHE, TableDeGuerre.BOUTON, () -> false, () -> turn(-1)));
        this.addRenderableWidget(new BoutonTableDeGuerre(this.left + PANEL_W - 104, y, 90, 18, Component.translatable(KEY + "next"),
                BoutonTableDeGuerre.Sorte.PLANCHE, TableDeGuerre.BOUTON, () -> false, () -> turn(1)));
    }

    private void turn(int step) {
        page = Math.floorMod(page + step, Page.values().length);
    }

    @Override
    public boolean keyPressed(net.minecraft.client.input.KeyEvent event) {
        if (event.key() == org.lwjgl.glfw.GLFW.GLFW_KEY_LEFT) {
            turn(-1);
            return true;
        }
        if (event.key() == org.lwjgl.glfw.GLFW.GLFW_KEY_RIGHT) {
            turn(1);
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        turn(scrollY < 0 ? 1 : -1);
        return true;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(g, mouseX, mouseY, partialTick);
        TableDeGuerre.ombre(g, this.left, this.top, PANEL_W, PANEL_H, 4);
        TableDeGuerre.dessiner(g, TableDeGuerre.FOND_BOIS, this.left, this.top, PANEL_W, PANEL_H);
        TableDeGuerre.dessiner(g, TableDeGuerre.CADRE_LAITON, this.left, this.top, PANEL_W, PANEL_H);
        TableDeGuerre.dessiner(g, TableDeGuerre.CREUX, this.gridX - 4, this.gridY - 4, COLS * CELL + 8, ROWS * CELL + 8);
        TableDeGuerre.dessiner(g, TableDeGuerre.PARCHEMIN, this.left + 10, this.top + 126, PANEL_W - 20, 78);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(g, mouseX, mouseY, partialTick);
        Page current = Page.values()[page];
        String key = KEY + current.name().toLowerCase(java.util.Locale.ROOT);
        Component title = Component.translatable(key + ".title");
        g.text(this.font, title, this.left + (PANEL_W - this.font.width(title)) / 2, this.top + 10, TableDeGuerre.TEXTE_CHOISI, true);
        // Un cycle de six secondes, que chaque schéma découpe à sa façon.
        float t = (Util.getMillis() % 6000L) / 6000.0F;
        draw(g, current, t);
        g.textWithWordWrap(this.font, Component.translatable(key + ".text"), this.left + 20, this.top + 133, PANEL_W - 40,
                TableDeGuerre.ENCRE, false);
        String number = (page + 1) + " / " + Page.values().length;
        g.text(this.font, number, this.left + (PANEL_W - this.font.width(number)) / 2, this.top + PANEL_H - 19,
                TableDeGuerre.TEXTE_GRISE, true);
    }

    private void draw(GuiGraphicsExtractor g, Page current, float t) {
        switch (current) {
            case WELCOME -> {
                // Les objets de la trousse arrivent un à un.
                ItemLike[] kit = {ModBlocks.BUILD_MANUAL.get(), ModBlocks.BUILD_WAND.get(), ModBlocks.BUILD_BRUSH.get(),
                        ModBlocks.PLAYER_SPAWN_ITEM.get(), ModBlocks.SPAWNER_ITEM.get(), ModBlocks.ETERNIA_CRYSTAL_ITEM.get(),
                        ModBlocks.MAP_CONFIG_ITEM.get()};
                for (int i = 0; i < kit.length && i < t * 14; i++) {
                    tile(g, 2 + i * 4, 2, kit[i], 2.0F);
                }
            }
            case WORKSHOP -> {
                tile(g, 4, 2, ModBlocks.MAP_EDITOR_TABLE_ITEM.get(), 2.5F);
                label(g, 4, 6, Component.literal("M"));
                if (t > 0.3F) {
                    label(g, 11, 3, Component.literal("→"));
                    tile(g, 14, 2, Items.FILLED_MAP, 2.5F);
                }
                if (t > 0.6F) {
                    label(g, 20, 3, Component.literal("→"));
                    tile(g, 23, 2, Items.GRASS_BLOCK, 2.5F);
                }
            }
            case SELECT -> {
                ground(g);
                if (t > 0.15F) {
                    tile(g, 7, 1, Items.GOLD_BLOCK, 1.0F);
                    label(g, 6, 1, Component.literal("①"));
                }
                if (t > 0.4F) {
                    tile(g, 19, 5, Items.DIAMOND_BLOCK, 1.0F);
                    label(g, 20, 5, Component.literal("②"));
                }
                if (t > 0.55F) {
                    outline(g, 7, 1, 19, 5);
                }
            }
            case FILL -> {
                ground(g);
                outline(g, 7, 1, 19, 5);
                for (int x = 7; x <= 19; x++) {
                    for (int y = 1; y <= 5; y++) {
                        boolean wall = x == 7 || x == 19 || y == 1 || y == 5;
                        // Remplir, puis murs, puis vider.
                        if ((t < 0.35F && (x - 7) < t / 0.3F * 13) || (t >= 0.35F && t < 0.7F && wall)) {
                            tile(g, x, y, Items.STONE_BRICKS, 1.0F);
                        }
                    }
                }
            }
            case SHAPES -> {
                ground(g);
                float grow = Math.min(1.0F, t * 1.6F) * 3.4F;
                for (int x = -4; x <= 4; x++) {
                    for (int y = -3; y <= 3; y++) {
                        double d = Math.sqrt(x * x + y * y);
                        if (d <= grow) {
                            tile(g, 7 + x, 3 + y, Items.COBBLESTONE, 1.0F);
                        }
                        if (d <= grow && d > grow - 1.1F) {
                            tile(g, 20 + x, 3 + y, Items.OAK_PLANKS, 1.0F);
                        }
                    }
                }
            }
            case BRUSH -> {
                ground(g);
                int head = (int) (t * 24) + 2;
                for (int x = 2; x <= head; x++) {
                    int y = 3 + (int) Math.round(Math.sin(x / 4.0D) * 2);
                    tile(g, x, y, Items.DIRT_PATH, 1.0F);
                    tile(g, x, y + 1, x % 3 == 0 ? Items.GRAVEL : Items.DIRT_PATH, 1.0F);
                }
                tile(g, head, 1 + (int) Math.round(Math.sin(head / 4.0D) * 2), ModBlocks.BUILD_BRUSH.get(), 1.5F);
            }
            case COPY -> {
                ground(g);
                house(g, 3, 1, false);
                if (t > 0.3F) {
                    house(g, 12, 1, false);
                }
                if (t > 0.6F) {
                    house(g, 21, 1, true);
                }
            }
            case STACK -> {
                ground(g);
                int copies = 1 + Math.min(4, (int) (t * 7));
                for (int i = 0; i < copies; i++) {
                    for (int y = 1; y <= 5; y++) {
                        tile(g, 2 + i * 5, y, Items.OAK_LOG, 1.0F);
                    }
                    for (int x = 1; x <= 4; x++) {
                        tile(g, 2 + i * 5 + x, 2, Items.OAK_FENCE, 1.0F);
                    }
                }
            }
            case LIBRARY -> {
                ground(g);
                house(g, 2, 1, false);
                if (t > 0.25F) {
                    label(g, 8, 3, Component.literal("→"));
                    tile(g, 11, 2, Items.BOOKSHELF, 3.0F);
                }
                if (t > 0.55F) {
                    label(g, 16, 3, Component.literal("→"));
                    house(g, 19, 1, false);
                }
                if (t > 0.75F) {
                    house(g, 24, 1, true);
                }
            }
            case MARKERS -> {
                ItemLike[] markers = {ModBlocks.PLAYER_SPAWN_ITEM.get(), ModBlocks.SPAWNER_ITEM.get(),
                        ModBlocks.ETERNIA_CRYSTAL_ITEM.get(), ModBlocks.MAP_CONFIG_ITEM.get(), ModBlocks.MANA_CHEST_ITEM.get(),
                        ModBlocks.NO_BUILD_ZONE_ITEM.get()};
                int shown = (int) (t * markers.length);
                for (int i = 0; i < markers.length; i++) {
                    tile(g, 2 + i * 4, i == shown ? 1 : 2, markers[i], i == shown ? 2.5F : 2.0F);
                }
                label(g, 2, 5, new ItemStack(markers[shown]).getHoverName());
            }
            case CHECK -> {
                ground(g);
                for (int y = 0; y <= 4; y++) {
                    tile(g, 13, y, Items.STONE_BRICKS, 1.0F);
                }
                tile(g, 2, 1, ModBlocks.SPAWNER_ITEM.get(), 1.0F);
                tile(g, 24, 1, ModBlocks.ETERNIA_CRYSTAL_ITEM.get(), 1.0F);
                // Le chemin contourne le mur par le bas, case après case.
                int steps = (int) (t * 30);
                for (int i = 0; i < Math.min(steps, PATH.length); i++) {
                    tile(g, PATH[i][0], PATH[i][1], Items.GLOWSTONE_DUST, 1.0F);
                }
            }
            case SAVE -> {
                ground(g);
                outline(g, 8, 1, 17, 5);
                for (int x = 9; x <= 16; x++) {
                    for (int y = 2; y <= 4; y++) {
                        tile(g, x, y, Items.STONE_BRICKS, 1.0F);
                    }
                }
                outline(g, 4, 0, 21, 6);
                // Ce qui dépasse de la marge clignote : il serait perdu.
                if ((int) (t * 12) % 2 == 0) {
                    tile(g, 25, 3, Items.OAK_PLANKS, 1.0F);
                    label(g, 26, 3, Component.literal("!"));
                }
            }
        }
    }

    private void ground(GuiGraphicsExtractor g) {
        for (int x = 0; x < COLS; x++) {
            for (int y = 0; y < ROWS; y++) {
                g.fill(this.gridX + x * CELL, this.gridY + y * CELL, this.gridX + x * CELL + CELL - 1,
                        this.gridY + y * CELL + CELL - 1, 0x30FFFFFF);
            }
        }
    }

    /** Une petite maison de 4 × 5 cases, éventuellement en miroir. */
    private void house(GuiGraphicsExtractor g, int x, int y, boolean mirrored) {
        for (int dx = 0; dx < 4; dx++) {
            for (int dy = 0; dy < 5; dy++) {
                int column = mirrored ? 3 - dx : dx;
                if (dy == 0 && column == 3) {
                    continue;
                }
                tile(g, x + dx, y + dy, dy < 2 ? Items.BRICKS : column == 0 && dy > 2 ? Items.OAK_DOOR : Items.OAK_PLANKS, 1.0F);
            }
        }
    }

    private void tile(GuiGraphicsExtractor g, int x, int y, ItemLike item, float cells) {
        float scale = CELL * cells / 16.0F;
        g.pose().pushMatrix();
        g.pose().translate(this.gridX + x * CELL, this.gridY + y * CELL);
        g.pose().scale(scale, scale);
        g.item(new ItemStack(item), 0, 0);
        g.pose().popMatrix();
    }

    private void label(GuiGraphicsExtractor g, int x, int y, Component text) {
        g.text(this.font, text, this.gridX + x * CELL, this.gridY + y * CELL + 2, TableDeGuerre.TEXTE_CHOISI, true);
    }

    private void outline(GuiGraphicsExtractor g, int x1, int y1, int x2, int y2) {
        int left = this.gridX + x1 * CELL - 1;
        int top = this.gridY + y1 * CELL - 1;
        int right = this.gridX + (x2 + 1) * CELL;
        int bottom = this.gridY + (y2 + 1) * CELL;
        g.fill(left, top, right, top + 1, 0xFF00FFB4);
        g.fill(left, bottom - 1, right, bottom, 0xFF00FFB4);
        g.fill(left, top, left + 1, bottom, 0xFF00FFB4);
        g.fill(right - 1, top, right, bottom, 0xFF00FFB4);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
