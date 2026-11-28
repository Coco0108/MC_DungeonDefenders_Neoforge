package com.github.c0c0tier.dungeon_defenders.atelier;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.List;
import java.util.Optional;

/**
 * Les capacités d'un monstre que Dungeon Defenders joue, lues dans le {@code capacites} de sa fiche (format :
 * {@code fiche/Capacite.java} de l'Atelier). Les vagues ont leur propre IA ({@code EnemyBehavior}) : on n'en prend que ce
 * qui change la façon dont le monstre frappe.
 *
 * <ul>
 *   <li>{@code tir} : son tir sur le cristal joue ce rôle d'animation et lance ce projectile (une image : les dégâts restent
 *       ceux de son JSON d'ennemi, sur le cristal) ;</li>
 *   <li>{@code explosion} : son coup est une explosion (ce rôle d'animation), qui touche tout autour, puis il meurt.</li>
 * </ul>
 * Les autres types ({@code coup} compris, qui est le coup ordinaire) sont sans effet ici.
 */
public record Capacites(Optional<Tir> tir, Optional<Explosion> explosion) {
    public static final Capacites AUCUNE = new Capacites(Optional.empty(), Optional.empty());

    /**
     * @param depart locator d'où part le tir ({@code arrow_tip}), s'il est nommé
     * @param recharge secondes entre deux tirs, si la fiche en donne
     */
    public record Tir(String role, String projectile, Optional<String> depart, Optional<Float> recharge) {
    }

    /** @param puissance rayon de l'explosion, en blocs */
    public record Explosion(String role, float puissance) {
    }

    /** Lit le tableau {@code capacites} ; un problème de forme va dans {@code erreurs}. */
    static Capacites lire(JsonElement json, List<String> erreurs) {
        if (json == null) {
            return AUCUNE;
        }
        if (!(json instanceof JsonArray liste)) {
            erreurs.add("`capacites` : une liste est attendue");
            return AUCUNE;
        }
        Optional<Tir> tir = Optional.empty();
        Optional<Explosion> explosion = Optional.empty();
        for (JsonElement element : liste) {
            if (!(element instanceof JsonObject capacite) || !capacite.has("type")) {
                erreurs.add("`capacites` : chaque capacité est un objet avec un `type`");
                continue;
            }
            switch (capacite.get("type").getAsString()) {
                case "tir" -> {
                    if (!capacite.has("projectile")) {
                        erreurs.add("`capacites` : un `tir` a besoin de son `projectile`");
                    } else if (tir.isEmpty()) {
                        tir = Optional.of(new Tir(texte(capacite, "role").orElse("shoot"), capacite.get("projectile").getAsString(),
                                texte(capacite, "depart"), nombre(capacite, "recharge")));
                    }
                }
                case "explosion" -> {
                    if (explosion.isEmpty()) {
                        explosion = Optional.of(new Explosion(texte(capacite, "role").orElse("explode"),
                                nombre(capacite, "puissance").orElse(2.0F)));
                    }
                }
                default -> {
                }
            }
        }
        return new Capacites(tir, explosion);
    }

    private static Optional<String> texte(JsonObject objet, String champ) {
        return objet.has(champ) ? Optional.of(objet.get(champ).getAsString()) : Optional.empty();
    }

    private static Optional<Float> nombre(JsonObject objet, String champ) {
        return objet.has(champ) ? Optional.of(objet.get(champ).getAsFloat()) : Optional.empty();
    }
}
