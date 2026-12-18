package com.github.c0c0tier.dungeon_defenders.build;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Ce que l'outil de construction retient d'un modélisateur : sa sélection, son presse-papiers et ses modifications à
 * annuler. En mémoire seulement : rien n'est sauvegardé, un redémarrage repart de zéro.
 */
public final class BuildSession {

    /** Nombre de modifications gardées pour l'annulation. */
    static final int MAX_UNDO = 30;

    private static final Map<UUID, BuildSession> SESSIONS = new HashMap<>();

    @Nullable BlockPos first;
    @Nullable BlockPos second;
    @Nullable Clip clipboard;
    /** Réglage du pinceau ; sans blocs choisis, il ne fait rien. */
    int brushRadius = 3;
    BuildTools.@Nullable Palette brush;
    final Deque<Change> undo = new ArrayDeque<>();
    final Deque<Change> redo = new ArrayDeque<>();

    private BuildSession() {
    }

    public static BuildSession of(UUID player) {
        return SESSIONS.computeIfAbsent(player, id -> new BuildSession());
    }

    public static void forget(UUID player) {
        SESSIONS.remove(player);
    }

    public void setFirst(BlockPos pos) {
        this.first = pos.immutable();
    }

    public void setSecond(BlockPos pos) {
        this.second = pos.immutable();
    }

    public boolean hasSelection() {
        return this.first != null && this.second != null;
    }

    public @Nullable BlockPos first() {
        return this.first;
    }

    public @Nullable BlockPos second() {
        return this.second;
    }

    /** Les blocs d'une modification avant qu'elle soit faite : de quoi la défaire. */
    record Change(BlockPos[] positions, BlockState[] before) {
    }

    /** Une zone copiée : blocs rangés par décalage depuis le coin minimum ; {@code anchor} est le point de référence (là où se tenait le joueur). */
    record Clip(int sizeX, int sizeY, int sizeZ, BlockState[] states, BlockPos anchor) {
        BlockState at(int x, int y, int z) {
            return this.states[(y * this.sizeZ + z) * this.sizeX + x];
        }
    }
}
