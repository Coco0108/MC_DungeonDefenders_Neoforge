package com.github.c0c0tier.dungeon_defenders.client.gui.screen;

import com.github.c0c0tier.dungeon_defenders.build.WaveBoardPayload;
import com.github.c0c0tier.dungeon_defenders.client.ClientEnemyDefinitions;
import com.github.c0c0tier.dungeon_defenders.client.gui.BoutonTableDeGuerre;
import com.github.c0c0tier.dungeon_defenders.client.gui.TableDeGuerre;
import com.github.c0c0tier.dungeon_defenders.block.entity.SpawnerBlockEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.level.material.MapColor;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Le tableau des vagues de l'éditeur de maps : qui sort, combien, à quelle vague. Deux vues, sur les mêmes spawners :
 * « Tableau » (une ligne par spawner, une colonne par vague, totaux en bas) et « Plan » (la map vue de dessus, les
 * spawners dessus). Un clic sur un spawner, dans l'une ou l'autre, ouvre sa configuration.
 */
public class WaveBoardScreen extends Screen {

    private static final int PANEL_W = 400;
    private static final int PANEL_H = 244;
    private static final String KEY = "dungeon_defenders.waves.";
    private static final int NAME_W = 118;
    private static final int CELL_W = 22;
    private static final int ROW_H = 13;
    private static final int TABLE_ROWS = 10;

    private static boolean plan;
    private static int firstWave;
    private static int firstRow;
    /** 0 : toutes les vagues ; sinon, la vague dont le plan montre les spawners actifs. */
    private static int planWave;

    private WaveBoardPayload data;
    private int left;
    private int top;

    public WaveBoardScreen(WaveBoardPayload data) {
        super(Component.translatable(KEY + "title"));
        this.data = data;
    }

    /** Nouvelles données du serveur (après une modification) : l'écran reste là où il est. */
    public void refresh(WaveBoardPayload fresh) {
        this.data = fresh;
        this.rebuildWidgets();
    }

    @Override
    protected void init() {
        super.init();
        this.left = (this.width - PANEL_W) / 2;
        this.top = Math.max(6, (this.height - PANEL_H) / 2);
        button(10, 18, 70, Component.translatable(KEY + "tab.table"), () -> plan, false, () -> switchTo(false));
        button(82, 18, 70, Component.translatable(KEY + "tab.plan"), () -> plan, true, () -> switchTo(true));
        if (plan) {
            button(PANEL_W - 130, 18, 18, Component.literal("◄"), () -> false, false, () -> moveWave(-1));
            button(PANEL_W - 30, 18, 18, Component.literal("►"), () -> false, false, () -> moveWave(1));
        } else {
            button(PANEL_W - 130, 18, 18, Component.literal("◄"), () -> false, false, () -> scrollWaves(-4));
            button(PANEL_W - 30, 18, 18, Component.literal("►"), () -> false, false, () -> scrollWaves(4));
        }
        button(PANEL_W - 110, PANEL_H - 24, 100, Component.translatable(KEY + "close"), () -> false, false, this::onClose);
        button(10, PANEL_H - 24, 140, Component.translatable(KEY + "refresh"), () -> false, false, () -> ask());
    }

    private void button(int dx, int dy, int width, Component label, java.util.function.BooleanSupplier current, boolean when,
            Runnable action) {
        this.addRenderableWidget(new BoutonTableDeGuerre(this.left + dx, this.top + dy, width, 18, label,
                BoutonTableDeGuerre.Sorte.PLANCHE, TableDeGuerre.BOUTON, () -> current.getAsBoolean() == when, action));
    }

    private void switchTo(boolean showPlan) {
        plan = showPlan;
        this.rebuildWidgets();
    }

    private void moveWave(int delta) {
        planWave = Math.floorMod(planWave + delta, this.data.waveCount() + 1);
    }

    private void scrollWaves(int delta) {
        firstWave = Math.clamp(firstWave + delta, 0, Math.max(0, this.data.waveCount() - visibleWaves()));
    }

    private int visibleWaves() {
        return (PANEL_W - 24 - NAME_W) / CELL_W;
    }

    private static void ask() {
        var player = Minecraft.getInstance().player;
        if (player != null) {
            player.connection.sendCommand("dd_build vagues");
        }
    }

    /** Ce qu'un spawner fait sortir à cette vague (1 à N) : le nombre par ennemi connu, avec la difficulté choisie. */
    private int enemies(WaveBoardPayload.Spawner spawner, int wave, boolean real) {
        if (!SpawnerBlockEntity.isActiveOnWave(wave, spawner.start(), spawner.end(), spawner.step())) {
            return 0;
        }
        double multiplier = real ? this.data.multipliers().get(wave - 1) : 1.0D;
        int total = 0;
        for (var entry : spawner.entries()) {
            if (ClientEnemyDefinitions.isKnown(entry.enemy())) {
                total += real ? Math.max(1, (int) Math.round(entry.baseCount() * multiplier)) : entry.baseCount();
            }
        }
        return total;
    }

    private static Component label(WaveBoardPayload.Spawner spawner) {
        return spawner.name().isEmpty()
                ? Component.translatable(KEY + "unnamed", spawner.pos().getX(), spawner.pos().getZ())
                : Component.literal(spawner.name());
    }

    private List<FormattedCharSequence> tooltip(WaveBoardPayload.Spawner spawner, int wave) {
        List<FormattedCharSequence> lines = new ArrayList<>();
        lines.add(label(spawner).copy().withStyle(ChatFormatting.GOLD).getVisualOrderText());
        lines.add(Component.translatable(KEY + "range", spawner.start(), spawner.end(), spawner.step(),
                spawner.pos().getX(), spawner.pos().getY(), spawner.pos().getZ()).withStyle(ChatFormatting.GRAY).getVisualOrderText());
        double multiplier = wave > 0 ? this.data.multipliers().get(wave - 1) : 1.0D;
        for (var entry : spawner.entries()) {
            int count = wave > 0 ? Math.max(1, (int) Math.round(entry.baseCount() * multiplier)) : entry.baseCount();
            lines.add(Component.translatable("dungeon_defenders.spawner.preview_entry",
                    ClientEnemyDefinitions.displayName(entry.enemy()), count).getVisualOrderText());
        }
        lines.add(Component.translatable(KEY + "click").withStyle(ChatFormatting.DARK_GRAY).getVisualOrderText());
        return lines;
    }

    private void configure(WaveBoardPayload.Spawner spawner) {
        Minecraft.getInstance().setScreen(new SpawnerConfigScreen(spawner, this));
    }

    // --- Tableau ---

    private int tableTop() {
        return this.top + 62;
    }

    private WaveBoardPayload.@Nullable Spawner rowAt(double x, double y) {
        if (x < this.left + 14 || x >= this.left + 14 + NAME_W || y < tableTop() || y >= tableTop() + TABLE_ROWS * ROW_H) {
            return null;
        }
        int index = firstRow + (int) ((y - tableTop()) / ROW_H);
        return index < this.data.spawners().size() ? this.data.spawners().get(index) : null;
    }

    /** Spawner et vague (1 à N) sous la souris dans le tableau. */
    private int[] cellAt(double x, double y) {
        double startX = this.left + 14 + NAME_W;
        if (x < startX || y < tableTop() || y >= tableTop() + TABLE_ROWS * ROW_H) {
            return null;
        }
        int column = (int) ((x - startX) / CELL_W);
        int wave = firstWave + column + 1;
        int row = firstRow + (int) ((y - tableTop()) / ROW_H);
        if (column >= visibleWaves() || wave > this.data.waveCount() || row >= this.data.spawners().size()) {
            return null;
        }
        return new int[] {row, wave};
    }

    // --- Plan ---

    private int planX() {
        return this.left + 14;
    }

    private int planY() {
        return this.top + 44;
    }

    private int planScale() {
        int availableW = PANEL_W - 28;
        int availableH = PANEL_H - 44 - 30;
        return Math.clamp(Math.min(availableW / Math.max(1, this.data.columns()), availableH / Math.max(1, this.data.rows())), 1, 8);
    }

    private int[] markerAt(WaveBoardPayload.Spawner spawner) {
        int scale = planScale();
        int column = Math.clamp(Math.floorDiv(spawner.pos().getX() - this.data.originX(), this.data.cell()), 0, this.data.columns() - 1);
        int row = Math.clamp(Math.floorDiv(spawner.pos().getZ() - this.data.originZ(), this.data.cell()), 0, this.data.rows() - 1);
        return new int[] {planX() + column * scale + scale / 2, planY() + row * scale + scale / 2};
    }

    private WaveBoardPayload.@Nullable Spawner markerUnder(double x, double y) {
        WaveBoardPayload.Spawner best = null;
        double bestDistance = 7 * 7;
        for (var spawner : this.data.spawners()) {
            int[] at = markerAt(spawner);
            double distance = (at[0] - x) * (at[0] - x) + (at[1] - y) * (at[1] - y);
            if (distance <= bestDistance) {
                bestDistance = distance;
                best = spawner;
            }
        }
        return best;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (super.mouseClicked(event, doubleClick)) {
            return true;
        }
        WaveBoardPayload.Spawner picked;
        if (plan) {
            picked = markerUnder(event.x(), event.y());
        } else {
            picked = rowAt(event.x(), event.y());
            int[] cell = cellAt(event.x(), event.y());
            if (picked == null && cell != null) {
                picked = this.data.spawners().get(cell[0]);
            }
        }
        if (picked != null) {
            configure(picked);
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (!plan) {
            if (this.minecraft.hasShiftDown()) {
                scrollWaves(-(int) Math.signum(scrollY) * 2);
            } else {
                firstRow = Math.clamp(firstRow - (int) Math.signum(scrollY), 0, Math.max(0, this.data.spawners().size() - TABLE_ROWS));
            }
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
        if (plan) {
            TableDeGuerre.dessiner(g, TableDeGuerre.CREUX, this.left + 12, this.top + 42, PANEL_W - 24, PANEL_H - 44 - 28);
        } else {
            TableDeGuerre.dessiner(g, TableDeGuerre.PARCHEMIN, this.left + 10, this.top + 42, PANEL_W - 20, PANEL_H - 44 - 28);
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(g, mouseX, mouseY, partialTick);
        if (this.data.spawners().isEmpty()) {
            g.textWithWordWrap(this.font, Component.translatable(KEY + "empty"), this.left + 24, this.top + 60, PANEL_W - 48,
                    plan ? TableDeGuerre.TEXTE_GRISE : TableDeGuerre.ENCRE_PALE);
            return;
        }
        if (plan) {
            drawPlan(g, mouseX, mouseY);
        } else {
            drawTable(g, mouseX, mouseY);
        }
    }

    private void drawTable(GuiGraphicsExtractor g, int mouseX, int mouseY) {
        int x0 = this.left + 14;
        int startX = x0 + NAME_W;
        int headerY = tableTop() - 12;
        g.text(this.font, Component.translatable(KEY + "spawner"), x0, headerY, TableDeGuerre.ENCRE_PALE, false);
        int visible = visibleWaves();
        for (int column = 0; column < visible && firstWave + column < this.data.waveCount(); column++) {
            String number = Integer.toString(firstWave + column + 1);
            g.text(this.font, number, startX + column * CELL_W + (CELL_W - this.font.width(number)) / 2, headerY,
                    TableDeGuerre.ENCRE_PALE, false);
        }
        firstRow = Math.clamp(firstRow, 0, Math.max(0, this.data.spawners().size() - TABLE_ROWS));
        int[] hovered = cellAt(mouseX, mouseY);
        WaveBoardPayload.Spawner hoveredRow = rowAt(mouseX, mouseY);
        for (int row = 0; row < TABLE_ROWS && firstRow + row < this.data.spawners().size(); row++) {
            WaveBoardPayload.Spawner spawner = this.data.spawners().get(firstRow + row);
            int y = tableTop() + row * ROW_H;
            if (row % 2 == 0) {
                g.fill(x0 - 2, y, startX + visible * CELL_W, y + ROW_H, 0x14000000);
            }
            if (spawner == hoveredRow || hovered != null && hovered[0] == firstRow + row) {
                g.fill(x0 - 2, y, startX + visible * CELL_W, y + ROW_H, 0x33FFD86B);
            }
            Component name = label(spawner);
            g.text(this.font, this.font.plainSubstrByWidth(name.getString(), NAME_W - 4), x0, y + 3,
                    spawner.name().isEmpty() ? TableDeGuerre.ENCRE_PALE : TableDeGuerre.ENCRE, false);
            for (int column = 0; column < visible && firstWave + column < this.data.waveCount(); column++) {
                int wave = firstWave + column + 1;
                int count = enemies(spawner, wave, false);
                String text = count == 0 ? "·" : Integer.toString(count);
                g.text(this.font, text, startX + column * CELL_W + (CELL_W - this.font.width(text)) / 2, y + 3,
                        count == 0 ? TableDeGuerre.ENCRE_PALE : TableDeGuerre.ENCRE, false);
            }
        }
        // Totaux : en base (ce qui est réglé) et réel (ce que la difficulté choisie fait sortir).
        int totalsY = tableTop() + TABLE_ROWS * ROW_H + 2;
        g.fill(x0 - 2, totalsY - 2, startX + visible * CELL_W, totalsY - 1, 0x66000000);
        g.text(this.font, Component.translatable(KEY + "total_base"), x0, totalsY + 1, TableDeGuerre.ENCRE, false);
        g.text(this.font, Component.translatable(KEY + "total_real"), x0, totalsY + 12, TableDeGuerre.ENCRE, false);
        for (int column = 0; column < visible && firstWave + column < this.data.waveCount(); column++) {
            int wave = firstWave + column + 1;
            int base = 0;
            int real = 0;
            for (var spawner : this.data.spawners()) {
                base += enemies(spawner, wave, false);
                real += enemies(spawner, wave, true);
            }
            String baseText = Integer.toString(base);
            String realText = Integer.toString(real);
            int centre = startX + column * CELL_W + CELL_W / 2;
            g.text(this.font, baseText, centre - this.font.width(baseText) / 2, totalsY + 1,
                    base == 0 ? 0xFFA33A2A : TableDeGuerre.ENCRE, false);
            g.text(this.font, realText, centre - this.font.width(realText) / 2, totalsY + 12,
                    real == 0 ? 0xFFA33A2A : TableDeGuerre.ENCRE_PALE, false);
        }
        if (this.data.waveCount() > visible) {
            Component more = Component.translatable(KEY + "scroll_hint");
            g.text(this.font, more, this.left + PANEL_W - 12 - this.font.width(more) - 110, this.top + PANEL_H - 19,
                    TableDeGuerre.TEXTE_GRISE, true);
        }
        if (hovered != null) {
            g.setTooltipForNextFrame(this.font, tooltip(this.data.spawners().get(hovered[0]), hovered[1]), mouseX, mouseY);
        } else if (hoveredRow != null) {
            g.setTooltipForNextFrame(this.font, tooltip(hoveredRow, 0), mouseX, mouseY);
        }
    }

    private void drawPlan(GuiGraphicsExtractor g, int mouseX, int mouseY) {
        int scale = planScale();
        int px = planX();
        int py = planY();
        for (int row = 0; row < this.data.rows(); row++) {
            int runStart = 0;
            while (runStart < this.data.columns()) {
                int id = this.data.colors()[row * this.data.columns() + runStart] & 0xFF;
                int runEnd = runStart + 1;
                while (runEnd < this.data.columns() && (this.data.colors()[row * this.data.columns() + runEnd] & 0xFF) == id) {
                    runEnd++;
                }
                if (id != 0) {
                    g.fill(px + runStart * scale, py + row * scale, px + runEnd * scale, py + (row + 1) * scale, argb(id));
                }
                runStart = runEnd;
            }
        }
        for (BlockPosLike crystal : crystals()) {
            int cx = px + Math.clamp(Math.floorDiv(crystal.x - this.data.originX(), this.data.cell()), 0, this.data.columns() - 1) * scale + scale / 2;
            int cy = py + Math.clamp(Math.floorDiv(crystal.z - this.data.originZ(), this.data.cell()), 0, this.data.rows() - 1) * scale + scale / 2;
            g.fill(cx - 4, cy - 4, cx + 5, cy + 5, 0xFF1A1A1A);
            g.fill(cx - 3, cy - 3, cx + 4, cy + 4, 0xFF4FC3FF);
        }
        WaveBoardPayload.Spawner under = markerUnder(mouseX, mouseY);
        int number = 0;
        for (var spawner : this.data.spawners()) {
            number++;
            int[] at = markerAt(spawner);
            boolean active = planWave == 0 || SpawnerBlockEntity.isActiveOnWave(planWave, spawner.start(), spawner.end(), spawner.step());
            int fill = !active ? 0xFF6B6B6B : spawner == under ? 0xFFFFD86B : 0xFFE0463A;
            g.fill(at[0] - 6, at[1] - 6, at[0] + 7, at[1] + 7, 0xFF111111);
            g.fill(at[0] - 5, at[1] - 5, at[0] + 6, at[1] + 6, fill);
            String text = Integer.toString(number);
            g.text(this.font, text, at[0] - this.font.width(text) / 2 + 1, at[1] - 3, 0xFFFFFFFF, true);
        }
        Component wave = planWave == 0 ? Component.translatable(KEY + "plan_all") : Component.translatable(KEY + "plan_wave", planWave);
        g.text(this.font, wave, this.left + PANEL_W - 110 - this.font.width(wave) / 2, this.top + 24, TableDeGuerre.TEXTE_CHOISI, true);
        g.text(this.font, Component.translatable(KEY + "plan_hint"), this.left + 14, this.top + PANEL_H - 19, TableDeGuerre.TEXTE_GRISE, true);
        if (under != null) {
            g.setTooltipForNextFrame(this.font, tooltip(under, planWave), mouseX, mouseY);
        }
    }

    private record BlockPosLike(int x, int z) {
    }

    private List<BlockPosLike> crystals() {
        List<BlockPosLike> list = new ArrayList<>();
        this.data.crystals().forEach(pos -> list.add(new BlockPosLike(pos.getX(), pos.getZ())));
        return list;
    }

    /** Identifiant de couleur de carte (base × 4 + luminosité) → ARGB d'écran. */
    private static int argb(int packedId) {
        int abgr = MapColor.getColorFromPackedId(packedId);
        return 0xFF000000 | (abgr & 0xFF) << 16 | (abgr >> 8 & 0xFF) << 8 | (abgr >> 16 & 0xFF);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
