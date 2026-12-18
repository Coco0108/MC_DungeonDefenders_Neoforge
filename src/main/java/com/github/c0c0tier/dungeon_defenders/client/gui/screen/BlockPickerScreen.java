package com.github.c0c0tier.dungeon_defenders.client.gui.screen;

import com.github.c0c0tier.dungeon_defenders.client.gui.BoutonTableDeGuerre;
import com.github.c0c0tier.dungeon_defenders.client.gui.TableDeGuerre;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

/** Choisir un bloc à l'image : ceux de l'inventaire d'abord, puis tous ; la recherche accepte le nom ou l'identifiant. */
public class BlockPickerScreen extends Screen {

    private static final int COLS = 12;
    private static final int ROWS = 6;
    private static final int CELL = 20;
    private static final int PANEL_W = COLS * CELL + 20;
    private static final int PANEL_H = ROWS * CELL + 80;

    /** Un choix : le bloc et l'image qui le montre (l'eau, la lave et l'air n'ont pas d'objet à eux). */
    public record Choice(Block block, ItemStack icon) {
        public String id() {
            return BuiltInRegistries.BLOCK.getKey(this.block).toString();
        }

        public static Choice of(Block block) {
            ItemStack icon = block == Blocks.WATER ? new ItemStack(Items.WATER_BUCKET)
                    : block == Blocks.LAVA ? new ItemStack(Items.LAVA_BUCKET)
                    : block == Blocks.AIR ? new ItemStack(Items.BARRIER) : new ItemStack(block);
            return new Choice(block, icon);
        }
    }

    private final Screen parent;
    private final Consumer<Choice> onPick;
    private final List<Choice> all = new ArrayList<>();
    private List<Choice> shown = new ArrayList<>();
    private int left;
    private int top;
    private int scroll;

    public BlockPickerScreen(Screen parent, Consumer<Choice> onPick) {
        super(Component.translatable("dungeon_defenders.build_menu.pick_block"));
        this.parent = parent;
        this.onPick = onPick;
        var player = Minecraft.getInstance().player;
        if (player != null) {
            var inventory = player.getInventory();
            for (int i = 0; i < inventory.getContainerSize(); i++) {
                if (inventory.getItem(i).getItem() instanceof BlockItem item) {
                    add(item.getBlock());
                }
            }
        }
        add(Blocks.AIR);
        add(Blocks.WATER);
        add(Blocks.LAVA);
        for (Block block : BuiltInRegistries.BLOCK) {
            if (block.asItem() != Items.AIR) {
                add(block);
            }
        }
        this.shown = this.all;
    }

    private void add(Block block) {
        if (this.all.stream().noneMatch(choice -> choice.block() == block)) {
            this.all.add(Choice.of(block));
        }
    }

    @Override
    protected void init() {
        super.init();
        this.left = (this.width - PANEL_W) / 2;
        this.top = Math.max(6, (this.height - PANEL_H) / 2);
        EditBox search = new EditBox(this.font, this.left + 12, this.top + 22, PANEL_W - 24, 16, Component.empty());
        search.setHint(Component.translatable("dungeon_defenders.build_menu.search"));
        search.setResponder(this::filter);
        this.addRenderableWidget(search);
        this.setInitialFocus(search);
        this.addRenderableWidget(new BoutonTableDeGuerre(this.left + PANEL_W / 2 - 45, this.top + PANEL_H - 24, 90, 18,
                Component.translatable("gui.back"), BoutonTableDeGuerre.Sorte.PLANCHE, TableDeGuerre.BOUTON, () -> false,
                this::onClose));
    }

    private void filter(String text) {
        String needle = text.strip().toLowerCase(Locale.ROOT);
        this.scroll = 0;
        this.shown = this.all.stream().filter(choice -> choice.id().contains(needle)
                || choice.block().getName().getString().toLowerCase(Locale.ROOT).contains(needle)).toList();
    }

    private int indexAt(double x, double y) {
        int col = (int) Math.floor((x - this.left - 10) / CELL);
        int row = (int) Math.floor((y - this.top - 44) / CELL);
        if (col < 0 || col >= COLS || row < 0 || row >= ROWS) {
            return -1;
        }
        int index = (this.scroll + row) * COLS + col;
        return index < this.shown.size() ? index : -1;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        int index = indexAt(event.x(), event.y());
        if (index >= 0) {
            this.onPick.accept(this.shown.get(index));
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        int max = Math.max(0, (this.shown.size() + COLS - 1) / COLS - ROWS);
        this.scroll = Math.clamp(this.scroll - (int) Math.signum(scrollY), 0, max);
        return true;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(g, mouseX, mouseY, partialTick);
        TableDeGuerre.ombre(g, this.left, this.top, PANEL_W, PANEL_H, 4);
        TableDeGuerre.dessiner(g, TableDeGuerre.FOND_BOIS, this.left, this.top, PANEL_W, PANEL_H);
        TableDeGuerre.dessiner(g, TableDeGuerre.CADRE_LAITON, this.left, this.top, PANEL_W, PANEL_H);
        TableDeGuerre.dessiner(g, TableDeGuerre.CREUX, this.left + 8, this.top + 42, COLS * CELL + 4, ROWS * CELL + 4);
        g.text(this.font, this.getTitle(), this.left + (PANEL_W - this.font.width(this.getTitle())) / 2, this.top + 9,
                TableDeGuerre.TEXTE_CHOISI, true);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(g, mouseX, mouseY, partialTick);
        int hovered = indexAt(mouseX, mouseY);
        for (int i = this.scroll * COLS; i < Math.min(this.shown.size(), (this.scroll + ROWS) * COLS); i++) {
            int x = this.left + 10 + (i % COLS) * CELL;
            int y = this.top + 44 + (i / COLS - this.scroll) * CELL;
            if (i == hovered) {
                g.fill(x, y, x + CELL, y + CELL, 0x66FFD86B);
            }
            g.item(this.shown.get(i).icon(), x + 2, y + 2);
        }
        if (hovered >= 0) {
            g.setTooltipForNextFrame(this.font, this.shown.get(hovered).block().getName(), mouseX, mouseY);
        }
    }

    @Override
    public void onClose() {
        Minecraft.getInstance().setScreen(this.parent);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
