package com.github.c0c0tier.dungeon_defenders.atelier;

import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;
import org.jspecify.annotations.Nullable;

import java.util.Collections;
import java.util.List;
import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * Ce qui a été lu de l'Atelier au démarrage (voir {@link AtelierLoader} et doc/ATELIER.md), figé pour toute la
 * session de jeu : les fiches valides, et pour chaque monstre ses animations et l'instant d'impact de chacune.
 */
public final class Atelier {
    private static Map<String, FicheMonstre> monstres = Map.of();
    private static Map<String, List<String>> animations = Map.of();
    private static Map<String, Map<String, Impact>> impacts = Map.of();
    private static Set<String> sons = Set.of();
    private static Set<Identifier> glowmasks = Set.of();
    private static Map<String, List<String>> rejetees = Map.of();
    private static Map<String, FicheObjet> objets = Map.of();
    private static Map<String, FicheBloc> blocs = Map.of();
    private static Map<String, List<double[]>> formes = Map.of();
    private static Map<String, Map<String, Impact>> impactsBlocs = Map.of();
    private static Map<String, Effet> effets = Map.of();
    private static Map<String, FicheProjectile> projectiles = Map.of();
    private static Map<String, Capacites> capacites = Map.of();
    private static Map<String, FicheTour> tours = Map.of();
    private static Map<String, List<Partie>> parties = Map.of();
    private static Map<String, Map<String, Impact>> impactsTours = Map.of();
    private static Map<String, Pose> poses = Map.of();
    private static Map<String, Pose> posesTours = Map.of();

    private Atelier() {
    }

    static void initMonstres(Map<String, FicheMonstre> valides, Map<String, List<String>> noms,
            Map<String, Map<String, Impact>> instants, Set<String> evenements, Set<Identifier> lumineuses,
            Map<String, List<String>> invalides) {
        monstres = Collections.unmodifiableMap(valides);
        animations = Collections.unmodifiableMap(noms);
        impacts = Collections.unmodifiableMap(instants);
        sons = Collections.unmodifiableSet(evenements);
        glowmasks = Collections.unmodifiableSet(lumineuses);
        rejetees = Collections.unmodifiableMap(invalides);
    }

    static void initObjets(Map<String, FicheObjet> validesObjets, Map<String, FicheBloc> validesBlocs,
            Map<String, List<double[]>> boites, Map<String, Map<String, Impact>> instantsBlocs, Set<Identifier> lumineusesBlocs) {
        objets = Collections.unmodifiableMap(validesObjets);
        blocs = Collections.unmodifiableMap(validesBlocs);
        formes = Collections.unmodifiableMap(boites);
        impactsBlocs = Collections.unmodifiableMap(instantsBlocs);
        Set<Identifier> toutes = new HashSet<>(glowmasks);
        toutes.addAll(lumineusesBlocs);
        glowmasks = Collections.unmodifiableSet(toutes);
    }

    static void initTirs(Map<String, Effet> effetsLus, Map<String, FicheProjectile> projectilesLus) {
        effets = Collections.unmodifiableMap(effetsLus);
        projectiles = Collections.unmodifiableMap(projectilesLus);
    }

    static void initParties(Map<String, List<Partie>> lues) {
        parties = Collections.unmodifiableMap(lues);
    }

    /** Les parties d'un bloc sur plusieurs blocs (la cheminée), vide pour un bloc d'un seul bloc. */
    public static List<Partie> parties(String blocId) {
        return parties.getOrDefault(blocId, List.of());
    }

    static void initTours(Map<String, FicheTour> lues, Map<String, Map<String, Impact>> instants, Set<Identifier> lumineuses) {
        tours = Collections.unmodifiableMap(lues);
        impactsTours = Collections.unmodifiableMap(instants);
        Set<Identifier> toutes = new HashSet<>(glowmasks);
        toutes.addAll(lumineuses);
        glowmasks = Collections.unmodifiableSet(toutes);
    }

    /** La fiche animée d'une tour du jeu, si l'Atelier l'a déployée. */
    public static Optional<FicheTour> tour(String id) {
        return Optional.ofNullable(tours.get(id));
    }

    public static Map<String, FicheTour> tours() {
        return tours;
    }

    /** Quand un rôle d'une tour fait son effet (marqueur {@code impact}, sinon la moitié), et sa durée. */
    public static Impact impactTour(String id, String role) {
        return impactsTours.getOrDefault(id, Map.of()).getOrDefault(role, new Impact(0, false, 0));
    }

    static void initPoses(Map<String, Pose> monstresLus, Map<String, Pose> toursLues) {
        poses = Collections.unmodifiableMap(monstresLus);
        posesTours = Collections.unmodifiableMap(toursLues);
    }

    /** Les locators d'un monstre chargé posés d'après ses fichiers (voir {@link Pose}), sinon null. */
    public static @Nullable Pose pose(String monstre) {
        return poses.get(monstre);
    }

    /** Les locators d'une tour animée (sa {@code bouche}), sinon null. */
    public static @Nullable Pose poseTour(String tour) {
        return posesTours.get(tour);
    }

    static void initCapacites(Map<String, Capacites> lues) {
        capacites = Collections.unmodifiableMap(lues);
    }

    /** Les effets visuels, par id. */
    public static Map<String, Effet> effets() {
        return effets;
    }

    /** Les projectiles, par id ; chacun a son type d'entité {@code dungeon_defenders:projectile_<id>}. */
    public static Map<String, FicheProjectile> projectiles() {
        return projectiles;
    }

    /** Les capacités jouées d'un monstre (aucune s'il n'en a pas). */
    public static Capacites capacites(String monstre) {
        return capacites.getOrDefault(monstre, Capacites.AUCUNE);
    }

    /** Les monstres chargés, par id. */
    public static Map<String, FicheMonstre> monstres() {
        return monstres;
    }

    public static @Nullable FicheMonstre monstre(String id) {
        return monstres.get(id);
    }

    /** La fiche d'un type d'entité de l'Atelier (nommé d'après sa fiche, {@code dungeon_defenders:<id>}), sinon null. */
    public static @Nullable FicheMonstre pourType(EntityType<?> type) {
        return monstres.get(EntityType.getKey(type).getPath());
    }

    /** Les noms des animations du .animation.json d'un monstre chargé, triés. */
    public static List<String> animations(String id) {
        return animations.getOrDefault(id, List.of());
    }

    /** Quand une animation d'un monstre porte son coup (son marqueur {@code impact}, ou sa moitié). */
    public static Impact impact(String id, String animation) {
        return impacts.getOrDefault(id, Map.of()).getOrDefault(animation, new Impact(0, false, 0));
    }

    /** Les événements sonores du sounds.json du mod, sans namespace ({@code entity.orc.grogne}), triés. */
    public static Set<String> sons() {
        return sons;
    }

    /** Vrai si cette texture de monstre ou de bloc animé a son calque lumineux {@code <texture>_glowmask.png}. */
    public static boolean aUnGlowmask(Identifier texture) {
        return glowmasks.contains(texture);
    }

    /** Les fiches ignorées au démarrage, par nom de fichier, avec chaque problème. */
    public static Map<String, List<String>> rejetees() {
        return rejetees;
    }

    /** Les objets de atelier_objets/, par id. */
    public static Map<String, FicheObjet> objets() {
        return objets;
    }

    /** Les blocs de atelier_blocs/, par id. */
    public static Map<String, FicheBloc> blocs() {
        return blocs;
    }

    /**
     * Les blocs {@code modele} dont la forme dit {@code "collision": false} (bougies, appliques, linge tendu, lucioles…) :
     * leurs boîtes servent à la sélection seulement, on passe au travers (2026-11-30). Rempli au chargement.
     */
    static final Set<String> SANS_COLLISION = java.util.concurrent.ConcurrentHashMap.newKeySet();

    /** Vrai si le bloc {@code blocId} n'a pas de collision ({@code "collision": false} dans sa forme). */
    public static boolean sansCollision(String blocId) {
        return SANS_COLLISION.contains(blocId);
    }

    /** Les boîtes d'un bloc {@code modele}, en pixels ({@code [x0, y0, z0, x1, y1, z1]}) ; vide pour un cube. */
    public static List<double[]> forme(String blocId) {
        return formes.getOrDefault(blocId, List.of());
    }

    /** Le modèle animé d'un bloc de l'Atelier ({@code anime} dans sa fiche), s'il en a un et qu'il a été chargé. */
    public static Optional<FicheBloc.Anime> anime(String blocId) {
        FicheBloc bloc = blocs.get(blocId);
        return bloc == null ? Optional.empty() : bloc.anime();
    }

    /**
     * Quand un rôle d'un bloc animé porte son effet (le marqueur {@code impact} de son animation, ou sa moitié), et la
     * durée de cette animation ; {@code Impact(0, false, 0)} si le bloc ou le rôle n'existe pas.
     */
    public static Impact impactBloc(String blocId, String role) {
        return impactsBlocs.getOrDefault(blocId, Map.of()).getOrDefault(role, new Impact(0, false, 0));
    }
}
