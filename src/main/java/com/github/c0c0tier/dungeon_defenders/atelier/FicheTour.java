package com.github.c0c0tier.dungeon_defenders.atelier;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.resources.Identifier;

/**
 * La fiche d'une tour, {@code data/dungeon_defenders/atelier_tours/<id>.json} (format : {@code docs/TOURS.md} de
 * l'Atelier, repris de {@code fiche/FicheTour.java}). Le modèle GeckoLib animé d'une tour du jeu, du même id : le jeu joue
 * ses rôles et tourne son os de visée vers la cible. Pas de stats : dégâts, portée, cadence et PV restent dans les JSON de
 * tour de Dungeon Defenders.
 *
 * @param visee l'os que le jeu tourne vers la cible, si la tour vise
 * @param bouche le locator d'où part le projectile
 * @param projectile le projectile de l'Atelier qu'elle lance ({@code atelier_projectiles/})
 * @param effet un effet de l'Atelier joué à l'impact, à la place d'un projectile ({@code atelier_effets/})
 * @param sons rôle → son de la tour ({@code sounds/entity/<id>/<nom>.ogg})
 */
public record FicheTour(String id, String nom, Identifier modele, Identifier animations, Identifier texture,
        Map<String, String> rolesAnimation, Optional<Visee> visee, Optional<String> bouche, Optional<String> projectile,
        Optional<String> effet, Map<String, String> sons) {

    public static final Codec<FicheTour> CODEC = RecordCodecBuilder.create(i -> i.group(
            Fields.required("id", Codec.STRING).forGetter(FicheTour::id),
            Fields.required("nom", Codec.STRING).forGetter(FicheTour::nom),
            Fields.required("modele", Identifier.CODEC).forGetter(FicheTour::modele),
            Fields.required("animations", Identifier.CODEC).forGetter(FicheTour::animations),
            Fields.required("texture", Identifier.CODEC).forGetter(FicheTour::texture),
            Fields.optional("roles_animation", Codec.unboundedMap(Codec.STRING, Codec.STRING), Map.of())
                    .forGetter(FicheTour::rolesAnimation),
            Fields.maybe("visee", Visee.CODEC).forGetter(FicheTour::visee),
            Fields.maybe("bouche", Codec.STRING).forGetter(FicheTour::bouche),
            Fields.maybe("projectile", Codec.STRING).forGetter(FicheTour::projectile),
            Fields.maybe("effet", Codec.STRING).forGetter(FicheTour::effet),
            Fields.optional("sons", Codec.unboundedMap(Codec.STRING, Codec.STRING), Map.of()).forGetter(FicheTour::sons)
    ).apply(i, FicheTour::new));

    /** Les rôles que Dungeon Defenders joue. */
    public static final List<String> ROLES = List.of("idle", "build", "attack", "hurt", "upgrade", "destroy", "repair");

    public Optional<String> animation(String role) {
        return Optional.ofNullable(rolesAnimation.get(role));
    }

    /**
     * L'os de visée : {@code os} tourne autour de l'axe vertical si {@code lacet}, et vers le haut ou le bas dans
     * {@code tangage} ({@code [min, max]} en degrés, vers le haut positif) s'il est donné ; {@code false} : pas de tangage.
     */
    public record Visee(String os, boolean lacet, Optional<List<Float>> tangage) {
        private static final Codec<Optional<List<Float>>> TANGAGE = Codec.either(Codec.BOOL, Codec.FLOAT.listOf())
                .comapFlatMap(e -> e.map(
                        b -> b ? DataResult.error(() -> "`tangage` : [min, max] en degrés, ou false") : DataResult.success(Optional.empty()),
                        l -> l.size() == 2 && l.get(0) <= l.get(1) ? DataResult.success(Optional.of(l))
                                : DataResult.error(() -> "`tangage` : [min, max] en degrés, min ≤ max")),
                        t -> t.<Either<Boolean, List<Float>>>map(Either::right).orElse(Either.left(false)));
        public static final Codec<Visee> CODEC = RecordCodecBuilder.create(i -> i.group(
                Fields.required("os", Codec.STRING).forGetter(Visee::os),
                Fields.optional("lacet", Codec.BOOL, true).forGetter(Visee::lacet),
                Fields.optional("tangage", TANGAGE, Optional.empty()).forGetter(Visee::tangage)
        ).apply(i, Visee::new));
    }

    /** Le nom du son associé à un rôle ({@code attack} → {@code attack}), s'il y en a un. */
    public Optional<String> son(String role) {
        return Optional.ofNullable(sons.get(role));
    }

    /** L'événement sonore d'un son de la tour : {@code dungeon_defenders:entity.<id>.<nom>} du sounds.json. */
    public Identifier evenementSon(String nom) {
        return Identifier.fromNamespaceAndPath(com.github.c0c0tier.dungeon_defenders.DungeonDefendersMod.MODID, "entity." + id + "." + nom);
    }
}
