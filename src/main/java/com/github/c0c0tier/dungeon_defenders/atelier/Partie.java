package com.github.c0c0tier.dungeon_defenders.atelier;

import java.util.Comparator;
import java.util.List;

/**
 * One block of a {@code modele} block that fills several blocks (a 3 × 2 fireplace): its offset from the anchor, for the
 * model facing north ({@code dx} east, {@code dy} up, {@code dz} south), and its boxes inside that block, in pixels.
 * Read from {@code par_bloc} of the block's shape ({@code atelier_formes_bloc/<id>.json}). Repris tel quel de {@code fiche/Partie.java} de l'Atelier.
 */
public record Partie(int dx, int dy, int dz, List<double[]> boites) {
    /** The order of the {@code partie} block state: the anchor (0), then by dy, dz, dx. The build sorts them the same way. */
    public static final Comparator<Partie> ORDRE = Comparator.comparing((Partie p) -> !p.ancrage())
            .thenComparingInt(Partie::dy).thenComparingInt(Partie::dz).thenComparingInt(Partie::dx);

    /** The block that carries the model. */
    public boolean ancrage() {
        return dx == 0 && dy == 0 && dz == 0;
    }

    /** Its key, as written in {@code par_bloc}. */
    public String cle() {
        return dx + "," + dy + "," + dz;
    }

    /** True if the two blocks share a face. */
    public boolean voisine(Partie other) {
        return Math.abs(dx - other.dx) + Math.abs(dy - other.dy) + Math.abs(dz - other.dz) == 1;
    }
}
