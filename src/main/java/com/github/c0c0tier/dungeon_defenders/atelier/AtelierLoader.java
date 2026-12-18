package com.github.c0c0tier.dungeon_defenders.atelier;

import com.github.c0c0tier.dungeon_defenders.DungeonDefendersMod;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.JsonOps;
import net.minecraft.resources.Identifier;
import net.neoforged.fml.jarcontents.JarContents;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.regex.Pattern;

/**
 * Lit et vérifie au démarrage tout ce que l'Atelier a déployé dans le jar du mod (doc/ATELIER.md). Adapté de
 * {@code fiche/FicheLoader.java} de l'Atelier, sans les capacités, effets, projectiles, apparition ni monnaie vivante.
 *
 * <p>Le chargement a lieu à la CONSTRUCTION du mod, avant le gel des registres, parce que chaque fiche devient son propre
 * type d'entité (et chaque son, son événement) : on ne peut pas en ajouter à chaud, donc pas de reload listener de
 * datapack. Les fiches et leurs fichiers doivent donc être dans le jar. Chaque problème d'une fiche est loggé, et une
 * fiche invalide est ignorée : elle ne fait jamais planter le jeu.
 */
public final class AtelierLoader {
    public static final String MONSTRES = "data/" + DungeonDefendersMod.MODID + "/atelier_monstres/";
    /** Tous les sons du mod, enregistrés comme événements au démarrage ({@link AtelierSounds}). */
    /** Fiches d'objets ({@link FicheObjet}) et de blocs ({@link FicheBloc}), formes des blocs {@code modele}. */
    public static final String OBJETS = "data/" + DungeonDefendersMod.MODID + "/atelier_objets/";
    public static final String BLOCS = "data/" + DungeonDefendersMod.MODID + "/atelier_blocs/";
    /** Effets visuels ({@link Effet}) et projectiles ({@link FicheProjectile}) des monstres et des tours. */
    public static final String EFFETS = "data/" + DungeonDefendersMod.MODID + "/atelier_effets/";
    public static final String PROJECTILES = "data/" + DungeonDefendersMod.MODID + "/atelier_projectiles/";
    /** Les tours animées ({@link FicheTour}), une par tour du jeu. */
    public static final String TOURS = "data/" + DungeonDefendersMod.MODID + "/atelier_tours/";
    public static final String SONS = "assets/" + DungeonDefendersMod.MODID + "/sounds.json";
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Pattern ID = Pattern.compile("[a-z0-9_]+");
    // GeckoLib 5 ne charge que ces deux dossiers d'assets (GeckoLibResources.MODELS_PATH / ANIMATIONS_PATH).
    private static final String MODELES = "geckolib/models/";
    private static final String ANIMATIONS = "geckolib/animations/";
    private static final String GLOWMASK = "_glowmask";

    private final JarContents jar;
    private final Set<String> idsPris;
    private final Set<String> objetsPris;
    private Set<String> sons = Set.of();
    private final Set<Identifier> glowmasks = new HashSet<>();
    private final Set<Identifier> glowmasksBlocs = new HashSet<>();
    /** Par bloc animé, l'instant d'effet de chaque rôle (voir {@link Atelier#impactBloc}). */
    private final Map<String, Map<String, Impact>> impactsBlocs = new TreeMap<>();
    private Map<String, Effet> effets = Map.of();
    private Map<String, FicheProjectile> projectiles = Map.of();
    /** Les capacités lues de chaque monstre valide (voir {@link Capacites}). */
    private final Map<String, Capacites> capacites = new TreeMap<>();
    /** Les parties des blocs sur plusieurs blocs ({@code par_bloc} de leur forme), par id. */
    private final Map<String, List<Partie>> parties = new TreeMap<>();
    /** Les poses (locators) des monstres et des tours lus, par id : le serveur y prend le départ des tirs. */
    private final Map<String, Pose> poses = new TreeMap<>();
    private final Map<String, Pose> posesTours = new TreeMap<>();

    private AtelierLoader(JarContents jar, Set<String> idsPris, Set<String> objetsPris) {
        this.jar = jar;
        this.idsPris = idsPris;
        this.objetsPris = objetsPris;
    }

    /**
     * Charge toutes les fiches de {@code jar}. {@code idsPris} : les ids d'entité déjà utilisés par Dungeon Defenders
     * lui-même (un monstre de l'Atelier ne peut pas en prendre un) ; {@code objetsPris} : ses ids d'objet et de bloc.
     */
    public static void load(JarContents jar, Set<String> idsPris, Set<String> objetsPris) {
        AtelierLoader loader = new AtelierLoader(jar, idsPris, objetsPris);
        loader.sons = loader.lireSons();
        // Effets puis projectiles : un projectile nomme ses effets, un monstre (et une tour) son projectile.
        loader.effets = loader.lireDossier(EFFETS, "Effet", Effet.CODEC, Effet::id,
                Set.of("id", "particules", "son", "volume", "origine"), Set.of(), (effet, erreurs) -> { });
        loader.projectiles = loader.lireDossier(PROJECTILES, "Projectile", FicheProjectile.CODEC, FicheProjectile::id,
                Set.of("id", "nom", "modele", "animations", "animation", "texture", "echelle", "taille", "vitesse", "gravite",
                        "duree", "trainee", "impact", "origine"), Set.of(), loader::verifierProjectile);
        Atelier.initTirs(loader.effets, loader.projectiles);
        Map<String, Map<String, Impact>> impactsTours = new TreeMap<>();
        Map<String, FicheTour> tours = loader.lireDossier(TOURS, "Tour", FicheTour.CODEC, FicheTour::id,
                Set.of("id", "nom", "nom_en", "modele", "animations", "texture", "roles_animation", "visee", "bouche", "projectile",
                        "effet", "sons", "origine"), Set.of(), (tour, erreurs) -> loader.verifierTour(tour, impactsTours, erreurs));
        impactsTours.keySet().retainAll(tours.keySet());
        loader.posesTours.keySet().retainAll(tours.keySet());
        Atelier.initTours(tours, impactsTours, loader.glowmasksBlocs);
        LOGGER.info("Atelier : {} tour(s) animée(s) {}", tours.size(), tours.keySet());
        LOGGER.info("Atelier : {} effet(s), {} projectile(s) {}", loader.effets.size(), loader.projectiles.size(),
                loader.projectiles.keySet());
        Map<String, FicheMonstre> valides = new TreeMap<>();
        Map<String, List<String>> noms = new TreeMap<>();
        Map<String, Map<String, Impact>> impacts = new TreeMap<>();
        Map<String, List<String>> rejetees = new TreeMap<>();
        loader.lister(MONSTRES).forEach((fichier, chemin) -> {
            List<String> erreurs = new ArrayList<>();
            Map<String, Impact> instants = new TreeMap<>();
            FicheMonstre fiche = loader.lire(fichier, chemin, erreurs, instants);
            if (fiche != null && erreurs.isEmpty()) {
                valides.put(fiche.id(), fiche);
                noms.put(fiche.id(), List.copyOf(instants.keySet()));
                impacts.put(fiche.id(), Map.copyOf(instants));
            } else {
                rejetees.put(fichier, List.copyOf(erreurs));
                LOGGER.error("Fiche {} rejetée ({} problème(s)) :\n  - {}", chemin, erreurs.size(), String.join("\n  - ", erreurs));
            }
        });
        loader.capacites.keySet().retainAll(valides.keySet());
        loader.poses.keySet().retainAll(valides.keySet());
        Atelier.initPoses(loader.poses, loader.posesTours);
        Atelier.initMonstres(valides, noms, impacts, loader.sons, loader.glowmasks, rejetees);
        Atelier.initCapacites(loader.capacites);
        LOGGER.info("Atelier : {} monstre(s) chargé(s) {}, {} fiche(s) rejetée(s) {}",
                valides.size(), valides.keySet(), rejetees.size(), rejetees.keySet());

        // Objets et blocs : tous dans le même registre d'objets, avec les œufs des monstres chargés.
        Set<String> oeufs = new HashSet<>();
        valides.keySet().forEach(id -> oeufs.add(id + "_spawn_egg"));
        Map<String, FicheObjet> objets = loader.lireDossier(OBJETS, "Objet", FicheObjet.CODEC, FicheObjet::id,
                Set.of("id", "nom", "nom_en", "pile", "rarete", "brillant", "nourriture", "destinations", "origine"), Set.of(),
                (objet, erreurs) -> loader.verifierObjet(objet, oeufs, erreurs));
        Map<String, List<double[]>> formes = new TreeMap<>();
        Map<String, FicheBloc> blocs = loader.lireDossier(BLOCS, "Bloc", FicheBloc.CODEC, FicheBloc::id,
                Set.of("id", "nom", "nom_en", "durete", "resistance", "outil", "niveau", "lumiere", "son", "modele", "transparent",
                        "orientation", "type", "variantes", "anime", "destinations", "origine"), Set.of("cache"),
                (bloc, erreurs) -> loader.verifierBloc(bloc, oeufs, objets, formes, erreurs));
        formes.keySet().retainAll(blocs.keySet());
        loader.impactsBlocs.keySet().retainAll(blocs.keySet());
        loader.parties.keySet().retainAll(blocs.keySet());
        Atelier.initObjets(objets, blocs, formes, loader.impactsBlocs, loader.glowmasksBlocs);
        Atelier.initParties(loader.parties);
        LOGGER.info("Atelier : {} objet(s) {}, {} bloc(s) {}", objets.size(), objets.keySet(), blocs.size(), blocs.keySet());
    }

    /**
     * Lit chaque fichier d'un dossier d'objets ou de blocs, avec un message par problème ; les valides sont renvoyés par
     * id. Mêmes règles que les monstres : le nom du fichier est l'id, un fichier invalide est ignoré sans arrêter le jeu.
     * {@code ignores} : sections reconnues mais pas lues ici (avertissement) ; tout champ hors de {@code connus} aussi.
     */
    private <T> Map<String, T> lireDossier(String dossier, String quoi, com.mojang.serialization.Codec<T> codec,
            java.util.function.Function<T, String> idDe, Set<String> connus, Set<String> ignores,
            java.util.function.BiConsumer<T, List<String>> verifier) {
        Map<String, T> valides = new TreeMap<>();
        lister(dossier).forEach((fichier, chemin) -> {
            List<String> erreurs = new ArrayList<>();
            List<String> avertissements = new ArrayList<>();
            T valeur = null;
            if (!ID.matcher(fichier).matches()) {
                erreurs.add("nom de fichier invalide : minuscules, chiffres et _ uniquement (pas d'accent, d'espace ni de tiret)");
            } else if (lireJson(chemin, erreurs) instanceof JsonObject json) {
                valeur = codec.parse(JsonOps.INSTANCE, Effet.prepare(json))
                        .ifError(error -> erreurs.addAll(List.of(error.message().split("; "))))
                        .result().orElse(null);
                for (String champ : json.keySet()) {
                    if (ignores.contains(champ)) {
                        avertissements.add("`" + champ + "` n'est pas lu par Dungeon Defenders (voir doc/ATELIER.md) : ignoré");
                    } else if (!connus.contains(champ)) {
                        avertissements.add("champ inconnu `" + champ + "` : ignoré");
                    }
                }
            } else if (erreurs.isEmpty()) {
                erreurs.add(chemin + " n'est pas un objet JSON");
            }
            if (valeur != null) {
                if (!idDe.apply(valeur).equals(fichier)) {
                    erreurs.add("`id` vaut « " + idDe.apply(valeur) + " » mais le fichier s'appelle " + fichier
                            + ".json : ils doivent être identiques");
                }
                verifier.accept(valeur, erreurs);
            }
            if (valeur != null && erreurs.isEmpty()) {
                valides.put(fichier, valeur);
                avertissements.forEach(avertissement -> LOGGER.warn("{} {} : {}", quoi, chemin, avertissement));
            } else {
                LOGGER.error("{} {} rejeté ({} problème(s)) :\n  - {}", quoi, chemin, erreurs.size(), String.join("\n  - ", erreurs));
            }
        });
        return valides;
    }

    /** Son modèle et sa texture vont ensemble et doivent exister ; ses effets (traînée, impact) aussi. */
    private void verifierProjectile(FicheProjectile projectile, List<String> erreurs) {
        if (projectile.modele().isPresent() != projectile.texture().isPresent()) {
            erreurs.add("`modele` et `texture` vont ensemble (sans modèle, le projectile n'est que sa traînée)");
        }
        projectile.modele().ifPresent(modele -> verifierAsset("modele", modele, MODELES, ".geo.json", erreurs));
        projectile.animations().ifPresent(animations -> verifierAsset("animations", animations, ANIMATIONS, ".animation.json", erreurs));
        projectile.texture().filter(texture -> verifierAsset("texture", texture, "textures/", ".png", erreurs)).ifPresent(texture -> {
            String chemin = texture.getPath();
            Identifier glowmask = texture.withPath(chemin.substring(0, chemin.length() - ".png".length()) + GLOWMASK + ".png");
            if (jar.containsFile(cheminAsset(glowmask))) {
                // Rangé avec les blocs : la liste des calques lumineux des monstres est remplacée après coup.
                glowmasksBlocs.add(texture);
            }
        });
        projectile.trainee().filter(effet -> !effets.containsKey(effet))
                .ifPresent(effet -> erreurs.add("`trainee` : l'effet « " + effet + " » n'existe pas (" + EFFETS + ")"));
        projectile.impact().effet().filter(effet -> !effets.containsKey(effet))
                .ifPresent(effet -> erreurs.add("`impact.effet` : l'effet « " + effet + " » n'existe pas (" + EFFETS + ")"));
    }

    /**
     * Une tour : son id est celui d'une tour du jeu ; son modèle, ses animations et sa texture existent ; chaque rôle vise
     * une animation qui existe (l'instant d'effet de chacune est lu, le serveur en a besoin : la Cuve explose au marqueur de
     * {@code destroy}) ; son projectile ou son effet existe.
     */
    private void verifierTour(FicheTour tour, Map<String, Map<String, Impact>> impactsTours, List<String> erreurs) {
        if (java.util.Arrays.stream(com.github.c0c0tier.dungeon_defenders.init.TowerDefinition.values())
                .noneMatch(definition -> definition.id().equals(tour.id()))) {
            erreurs.add("`id` : « " + tour.id() + " » n'est pas une tour de Dungeon Defenders");
        }
        JsonObject geo = verifierAsset("modele", tour.modele(), MODELES, ".geo.json", erreurs)
                ? lireAssetJson("modele", tour.modele(), erreurs) : null;
        if (geo != null && !geo.has("minecraft:geometry")) {
            erreurs.add("`modele` : " + tour.modele() + " ne contient pas de « minecraft:geometry » (export GeckoLib attendu)");
        }
        if (verifierAsset("texture", tour.texture(), "textures/", ".png", erreurs)) {
            String chemin = tour.texture().getPath();
            Identifier glowmask = tour.texture().withPath(chemin.substring(0, chemin.length() - ".png".length()) + GLOWMASK + ".png");
            if (jar.containsFile(cheminAsset(glowmask))) {
                glowmasksBlocs.add(tour.texture());
            }
        }
        tour.projectile().filter(projectile -> !projectiles.containsKey(projectile))
                .ifPresent(projectile -> erreurs.add("`projectile` : « " + projectile + " » n'existe pas (" + PROJECTILES + ")"));
        tour.effet().filter(effet -> !effets.containsKey(effet))
                .ifPresent(effet -> erreurs.add("`effet` : « " + effet + " » n'existe pas (" + EFFETS + ")"));
        if (!tour.rolesAnimation().containsKey("idle")) {
            erreurs.add("`roles_animation` : le rôle « idle » est obligatoire");
        }
        JsonObject animations = verifierAsset("animations", tour.animations(), ANIMATIONS, ".animation.json", erreurs)
                ? lireAssetJson("animations", tour.animations(), erreurs) : null;
        if (animations == null) {
            return;
        }
        if (geo != null) {
            Pose pose = Pose.read(geo, animations);
            posesTours.put(tour.id(), pose);
            tour.bouche().filter(bouche -> !pose.locators().contains(bouche)).ifPresent(bouche -> LOGGER.warn(
                    "Tour {} : `bouche` « {} » n'est pas un locator du modèle (locators : {}), le tir partira de l'avant de la tour",
                    tour.id(), bouche, pose.locators().isEmpty() ? "aucun" : String.join(", ", new java.util.TreeSet<>(pose.locators()))));
        }
        JsonObject toutes = animations.get("animations") instanceof JsonObject objet ? objet : new JsonObject();
        Map<String, Impact> instants = new TreeMap<>();
        tour.rolesAnimation().forEach((role, nom) -> {
            if (!FicheTour.ROLES.contains(role)) {
                LOGGER.warn("Tour {} : rôle d'animation « {} » inconnu de Dungeon Defenders (connus : {}), jamais joué",
                        tour.id(), role, String.join(", ", FicheTour.ROLES));
            }
            if (!(toutes.get(nom) instanceof JsonObject animation)) {
                erreurs.add("`roles_animation` : le rôle « " + role + " » vise l'animation « " + nom + " », absente de "
                        + tour.animations() + " (animations trouvées : " + String.join(", ", toutes.keySet()) + ")");
                return;
            }
            List<String> erreursImpact = new ArrayList<>();
            List<String> avertissementsImpact = new ArrayList<>();
            instants.put(role, Impact.read(nom, animation, erreursImpact, avertissementsImpact));
            erreursImpact.forEach(erreur -> erreurs.add("`animations` : " + erreur));
        });
        impactsTours.put(tour.id(), Map.copyOf(instants));
    }

    /** Sa texture doit exister ; son id ne doit être ni un objet du mod, ni un œuf. */
    private void verifierObjet(FicheObjet objet, Set<String> oeufs, List<String> erreurs) {
        verifierIdObjet(objet.id(), oeufs, erreurs);
        if (!jar.containsFile(objet.texturePath())) {
            erreurs.add("texture introuvable : " + objet.texturePath() + " (une image 16 × 16)");
        }
    }

    /**
     * Sa texture doit exister, son id être libre (objets et blocs partagent le registre des objets), son niveau aller avec
     * un outil ; un bloc {@code modele} doit avoir son modèle converti et une forme valide (une menuiserie : ses modèles
     * d'état), une orientation aller avec sa sorte (horizontale : un modèle ; axe : un cube ; aucune pour une menuiserie).
     */
    private void verifierBloc(FicheBloc bloc, Set<String> oeufs, Map<String, FicheObjet> objets,
            Map<String, List<double[]>> formes, List<String> erreurs) {
        verifierIdObjet(bloc.id(), oeufs, erreurs);
        if (objets.containsKey(bloc.id())) {
            erreurs.add("`id` : « " + bloc.id() + " » est déjà un objet (" + OBJETS + bloc.id() + ".json) : un bloc est aussi un objet,"
                    + " ils ne peuvent pas avoir le même id");
        }
        if (!jar.containsFile(bloc.texturePath())) {
            erreurs.add("texture introuvable : " + bloc.texturePath());
        }
        if (bloc.niveau() != FicheBloc.Niveau.AUCUN && bloc.outil() == FicheBloc.Outil.AUCUN) {
            erreurs.add("`niveau` « " + bloc.niveau().getSerializedName() + " » : il faut aussi l'`outil` qui le casse");
        }
        if (bloc.type() != FicheBloc.Type.SIMPLE) {
            if (bloc.orientation() != FicheBloc.Orientation.AUCUNE) {
                erreurs.add("`type` « " + bloc.type().getSerializedName() + " » : pas d'`orientation`, il s'oriente et s'ouvre"
                        + " comme son équivalent vanilla");
            }
            for (String modele : bloc.modelesEtats()) {
                if (!jar.containsFile(modele)) {
                    erreurs.add("modèle introuvable : " + modele + " (un modèle par état, déployé par l'Atelier)");
                }
            }
        } else if (bloc.modele()) {
            verifierForme(bloc, formes, erreurs);
        }
        bloc.anime().ifPresent(anime -> verifierAnime(bloc, anime, erreurs));
        if (bloc.orientation() == FicheBloc.Orientation.HORIZONTALE && !bloc.modele()) {
            erreurs.add("`orientation` « horizontale » : seulement pour un bloc `modele` (un cube n'a pas de devant)");
        }
        if (bloc.orientation() == FicheBloc.Orientation.AXE && bloc.modele()) {
            erreurs.add("`orientation` « axe » : seulement pour un cube (comme une bûche), pas pour un bloc `modele`");
        }
    }

    /**
     * Un bloc animé ({@code anime}) : un bloc {@code modele} simple (le modèle converti sert à l'objet, aux particules et
     * au repli), son modèle GeckoLib, ses animations et sa texture, chaque rôle vers une animation qui existe. Un rôle
     * que Dungeon Defenders ne joue pas n'empêche rien (avertissement). Lit l'instant d'effet de chaque rôle : le serveur
     * en a besoin (l'explosion du cristal au marqueur {@code impact} de {@code death}), GeckoLib ne lisant les
     * instructions de timeline que côté client.
     */
    private void verifierAnime(FicheBloc bloc, FicheBloc.Anime anime, List<String> erreurs) {
        if (!bloc.modele() || bloc.type() != FicheBloc.Type.SIMPLE) {
            erreurs.add("`anime` : seulement pour un bloc `modele` simple (pas une menuiserie ni un cube)");
        }
        JsonObject geo = verifierAsset("anime.modele", anime.modele(), MODELES, ".geo.json", erreurs)
                ? lireAssetJson("anime.modele", anime.modele(), erreurs) : null;
        if (geo != null && !geo.has("minecraft:geometry")) {
            erreurs.add("`anime.modele` : " + anime.modele() + " ne contient pas de « minecraft:geometry » (export GeckoLib attendu)");
        }
        if (verifierAsset("anime.texture", anime.texture(), "textures/", ".png", erreurs)) {
            String chemin = anime.texture().getPath();
            Identifier glowmask = anime.texture().withPath(chemin.substring(0, chemin.length() - ".png".length()) + GLOWMASK + ".png");
            if (jar.containsFile(cheminAsset(glowmask))) {
                glowmasksBlocs.add(anime.texture());
            }
        }
        JsonObject animations = verifierAsset("anime.animations", anime.animations(), ANIMATIONS, ".animation.json", erreurs)
                ? lireAssetJson("anime.animations", anime.animations(), erreurs) : null;
        if (animations == null) {
            return;
        }
        JsonObject toutes = animations.get("animations") instanceof JsonObject objet ? objet : new JsonObject();
        Map<String, Impact> instants = new TreeMap<>();
        anime.rolesAnimation().forEach((role, nom) -> {
            if (!FicheBloc.Anime.ROLES.contains(role)) {
                LOGGER.warn("Bloc {} : rôle d'animation « {} » inconnu de Dungeon Defenders (connus : {}), jamais joué",
                        bloc.id(), role, String.join(", ", FicheBloc.Anime.ROLES));
            }
            if (!(toutes.get(nom) instanceof JsonObject animation)) {
                erreurs.add("`anime.roles_animation` : le rôle « " + role + " » vise l'animation « " + nom
                        + " », absente de " + anime.animations() + " (animations trouvées : " + String.join(", ", toutes.keySet()) + ")");
                return;
            }
            List<String> erreursImpact = new ArrayList<>();
            List<String> avertissementsImpact = new ArrayList<>();
            instants.put(role, Impact.read(nom, animation, erreursImpact, avertissementsImpact));
            erreursImpact.forEach(erreur -> erreurs.add("`anime.animations` : " + erreur));
            avertissementsImpact.forEach(avertissement -> LOGGER.warn("Bloc {} : {}", bloc.id(), avertissement));
        });
        impactsBlocs.put(bloc.id(), Map.copyOf(instants));
    }

    private void verifierIdObjet(String id, Set<String> oeufs, List<String> erreurs) {
        if (id.endsWith("_spawn_egg")) {
            erreurs.add("`id` : « _spawn_egg » est réservé aux œufs d'apparition des monstres");
        } else if (objetsPris.contains(id) || oeufs.contains(id)) {
            erreurs.add("`id` : « " + id + " » est déjà un objet ou un bloc de Dungeon Defenders (" + DungeonDefendersMod.MODID + ":" + id + ")");
        }
    }

    /**
     * Un bloc {@code modele} : son modèle converti, et sa forme, des boîtes de 6 nombres chacune, dans les limites d'un
     * modèle de bloc (-16 à 32 pixels). Sans boîte, il ne pourrait même pas être sélectionné.
     */
    private void verifierForme(FicheBloc bloc, Map<String, List<double[]>> formes, List<String> erreurs) {
        if (!jar.containsFile(bloc.modelPath())) {
            erreurs.add("modèle introuvable : " + bloc.modelPath() + " (le modèle converti, déployé par l'Atelier)");
        }
        if (!jar.containsFile(bloc.formePath())) {
            erreurs.add("forme introuvable : " + bloc.formePath() + " (déployée par l'Atelier)");
            return;
        }
        JsonElement json = lireJson(bloc.formePath(), erreurs);
        JsonElement boites = json != null && json.isJsonObject() ? json.getAsJsonObject().get("boites_px") : null;
        if (boites == null || !boites.isJsonArray() || boites.getAsJsonArray().isEmpty()) {
            erreurs.add(bloc.formePath() + " : il faut une liste « boites_px » non vide");
            return;
        }
        List<double[]> forme = new ArrayList<>();
        int index = 0;
        for (JsonElement boite : boites.getAsJsonArray()) {
            index++;
            double[] valeurs = boite.isJsonArray() && boite.getAsJsonArray().size() == 6
                    ? boite.getAsJsonArray().asList().stream().mapToDouble(v -> v.isJsonPrimitive() && v.getAsJsonPrimitive().isNumber()
                            ? v.getAsDouble() : Double.NaN).toArray()
                    : null;
            if (valeurs == null || java.util.Arrays.stream(valeurs).anyMatch(v -> Double.isNaN(v) || v < -16 || v > 32)
                    || valeurs[0] >= valeurs[3] || valeurs[1] >= valeurs[4] || valeurs[2] >= valeurs[5]) {
                erreurs.add(bloc.formePath() + " : boîte " + index + " invalide (6 nombres x0, y0, z0, x1, y1, z1 en pixels, de -16 à 32,"
                        + " chaque début avant sa fin)");
                return;
            }
            forme.add(valeurs);
        }
        JsonElement parBloc = json.getAsJsonObject().get("par_bloc");
        if (parBloc != null) {
            List<Partie> blocParts = readParties(bloc, parBloc, erreurs);
            if (blocParts == null) {
                return;
            }
            parties.put(bloc.id(), blocParts);
        }
        JsonElement collision = json.getAsJsonObject().get("collision");
        if (collision != null) {
            if (!collision.isJsonPrimitive() || !collision.getAsJsonPrimitive().isBoolean()) {
                erreurs.add(bloc.formePath() + " : « collision » doit valoir true ou false");
                return;
            }
            if (!collision.getAsBoolean()) {
                Atelier.SANS_COLLISION.add(bloc.id());
            }
        }
        formes.put(bloc.id(), List.copyOf(forme));
    }

    /**
     * The parts of a block that fills several blocks ({@code par_bloc} of its shape, docs in CLAUDE.md "Blocs"): offset
     * {@code "dx,dy"} or {@code "dx,dy,dz"} from the anchor (east, up, south, for the model facing north) → boxes in that
     * block (0 to 16 px). The anchor {@code "0,0"} carries the model; the parts are connected, so that removing one removes
     * them all. Order: the anchor, then by dy, dz, dx (the {@code partie} block state, the same in the build).
     */
    private List<Partie> readParties(FicheBloc bloc, JsonElement parBloc, List<String> errors) {
        String where = bloc.formePath() + " : `par_bloc`";
        if (bloc.orientation() != FicheBloc.Orientation.HORIZONTALE || bloc.anime().isPresent()) {
            errors.add(where + " (un bloc sur plusieurs blocs) seulement pour un bloc `modele` d'orientation « horizontale »,"
                    + " sans `anime`");
            return null;
        }
        if (!parBloc.isJsonObject()) {
            errors.add(where + " : un objet « dx,dy » → liste de boîtes");
            return null;
        }
        List<Partie> list = new ArrayList<>();
        for (var entry : parBloc.getAsJsonObject().entrySet()) {
            String[] keys = entry.getKey().split(",");
            int[] offset = new int[3];
            try {
                if (keys.length < 2 || keys.length > 3) {
                    throw new NumberFormatException();
                }
                for (int i = 0; i < keys.length; i++) {
                    offset[i] = Integer.parseInt(keys[i].trim());
                }
            } catch (NumberFormatException e) {
                errors.add(where + " : clé « " + entry.getKey() + " » invalide (« dx,dy » ou « dx,dy,dz », des entiers)");
                return null;
            }
            if (java.util.Arrays.stream(offset).anyMatch(v -> Math.abs(v) > 3)) {
                errors.add(where + " : « " + entry.getKey() + " » à plus de 3 blocs de l'ancrage");
                return null;
            }
            List<double[]> boxes = new ArrayList<>();
            if (entry.getValue().isJsonArray()) {
                for (JsonElement box : entry.getValue().getAsJsonArray()) {
                    double[] values = box.isJsonArray() && box.getAsJsonArray().size() == 6
                            ? box.getAsJsonArray().asList().stream().mapToDouble(v -> v.isJsonPrimitive()
                                    && v.getAsJsonPrimitive().isNumber() ? v.getAsDouble() : Double.NaN).toArray()
                            : null;
                    if (values == null || java.util.Arrays.stream(values).anyMatch(v -> Double.isNaN(v) || v < 0 || v > 16)
                            || values[0] >= values[3] || values[1] >= values[4] || values[2] >= values[5]) {
                        errors.add(where + " : « " + entry.getKey() + " », boîte invalide (6 nombres de 0 à 16 px, chaque début"
                                + " avant sa fin)");
                        return null;
                    }
                    boxes.add(values);
                }
            }
            if (boxes.isEmpty()) {
                errors.add(where + " : « " + entry.getKey() + " » sans boîte (une partie vide ne se sélectionnerait pas)");
                return null;
            }
            list.add(new Partie(offset[0], offset[1], offset[2], List.copyOf(boxes)));
        }
        list.sort(Partie.ORDRE);
        if (list.isEmpty() || !list.getFirst().ancrage()) {
            errors.add(where + " : il faut la partie « 0,0 », l'ancrage qui porte le modèle");
            return null;
        }
        if (list.size() < 2 || list.size() > 16) {
            errors.add(where + " : de 2 à 16 parties (" + list.size() + ")");
            return null;
        }
        if (list.stream().map(Partie::cle).distinct().count() != list.size()) {
            errors.add(where + " : une même partie écrite deux fois");
            return null;
        }
        Set<String> reached = new HashSet<>(Set.of(list.getFirst().cle()));
        for (boolean grew = true; grew; ) {
            grew = false;
            for (Partie part : list) {
                if (!reached.contains(part.cle()) && list.stream().anyMatch(o -> reached.contains(o.cle()) && part.voisine(o))) {
                    reached.add(part.cle());
                    grew = true;
                }
            }
        }
        if (reached.size() != list.size()) {
            errors.add(where + " : des parties ne touchent pas les autres (chacune doit avoir une face contre une autre)");
            return null;
        }
        return List.copyOf(list);
    }

    /** Les fichiers JSON directement dans {@code dossier}, par nom sans extension, triés. */
    private Map<String, String> lister(String dossier) {
        Map<String, String> fichiers = new TreeMap<>();
        jar.visitContent(dossier, (chemin, resource) -> {
            String nom = chemin.substring(dossier.length());
            if (nom.endsWith(".json") && !nom.contains("/")) {
                fichiers.put(nom.substring(0, nom.length() - ".json".length()), chemin);
            }
        });
        return fichiers;
    }

    /** Décode et vérifie une fiche. Renvoie null, avec {@code erreurs} rempli, si elle est inutilisable. */
    private @Nullable FicheMonstre lire(String fichier, String chemin, List<String> erreurs, Map<String, Impact> impacts) {
        if (!ID.matcher(fichier).matches()) {
            erreurs.add("nom de fichier invalide : minuscules, chiffres et _ uniquement (pas d'accent, d'espace ni de tiret)");
            return null;
        }
        JsonElement json = lireJson(chemin, erreurs);
        if (json == null) {
            return null;
        }
        if (!json.isJsonObject()) {
            erreurs.add(chemin + " n'est pas un objet JSON");
            return null;
        }
        FicheMonstre fiche = FicheMonstre.CODEC.parse(JsonOps.INSTANCE, json)
                // Le codec joint les erreurs d'un même objet par « ; » : une ligne par problème se lit mieux.
                .ifError(error -> erreurs.addAll(List.of(error.message().split("; "))))
                .result().orElse(null);
        if (fiche == null) {
            return null;
        }
        List<String> avertissements = new ArrayList<>();
        champsNonLus(json.getAsJsonObject(), avertissements);
        verifier(fichier, fiche, erreurs, avertissements, impacts);
        lireCapacites(fiche, json.getAsJsonObject().get("capacites"), avertissements);
        if (erreurs.isEmpty()) {
            avertissements.forEach(avertissement -> LOGGER.warn("Fiche {} : {}", chemin, avertissement));
        }
        return fiche;
    }

    /**
     * Les capacités que Dungeon Defenders joue (voir {@link Capacites}). Un problème n'empêche pas le monstre de venir : il
     * frappe alors comme un monstre ordinaire (avertissement).
     */
    private void lireCapacites(FicheMonstre fiche, @Nullable JsonElement json, List<String> avertissements) {
        List<String> problemes = new ArrayList<>();
        Capacites lues = Capacites.lire(json, problemes);
        java.util.Optional<Capacites.Tir> tir = lues.tir();
        if (tir.isPresent() && !projectiles.containsKey(tir.get().projectile())) {
            problemes.add("`tir` : le projectile « " + tir.get().projectile() + " » n'existe pas (" + PROJECTILES + ")");
            tir = java.util.Optional.empty();
        }
        Pose pose = poses.get(fiche.id());
        tir.flatMap(Capacites.Tir::depart).filter(depart -> pose != null && !pose.locators().contains(depart))
                .ifPresent(depart -> problemes.add("`tir.depart` : le modèle n'a pas de locator « " + depart
                        + " », le tir partira de devant ses yeux"));
        tir.filter(t -> fiche.animation(t.role()).isEmpty()).ifPresent(t -> problemes.add("`tir` : le rôle « " + t.role()
                + " » n'a pas d'animation, le tir partira sans geste"));
        lues.explosion().filter(e -> fiche.animation(e.role()).isEmpty()).ifPresent(e -> problemes.add("`explosion` : le rôle « "
                + e.role() + " » n'a pas d'animation, l'explosion sera immédiate"));
        problemes.forEach(probleme -> avertissements.add("`capacites` : " + probleme));
        capacites.put(fiche.id(), new Capacites(tir, lues.explosion()));
    }

    /** Les sections que Dungeon Defenders ne lit pas encore, et les champs inconnus (faute de frappe ?). */
    private static void champsNonLus(JsonObject json, List<String> avertissements) {
        for (String champ : json.keySet()) {
            if (FicheMonstre.IGNOREES.contains(champ)) {
                avertissements.add("`" + champ + "` n'est pas lu par Dungeon Defenders (voir doc/ATELIER.md) : ignoré");
            } else if (!FicheMonstre.CONNUES.contains(champ)) {
                avertissements.add("champ inconnu `" + champ + "` : ignoré");
            }
        }
    }

    /** Confronte une fiche décodée aux fichiers reçus : ids, chemins, animations, textures, sons. */
    private void verifier(String fichier, FicheMonstre fiche, List<String> erreurs, List<String> avertissements,
            Map<String, Impact> impacts) {
        if (!fiche.id().equals(fichier)) {
            erreurs.add("`id` vaut « " + fiche.id() + " » mais le fichier s'appelle " + fichier + ".json : ils doivent être identiques");
        }
        if (idsPris.contains(fiche.id())) {
            erreurs.add("`id` : « " + fiche.id() + " » est déjà une entité de Dungeon Defenders ("
                    + DungeonDefendersMod.MODID + ":" + fiche.id() + ")");
        }

        JsonObject geo = verifierAsset("modele", fiche.modele(), MODELES, ".geo.json", erreurs)
                ? lireAssetJson("modele", fiche.modele(), erreurs) : null;
        if (geo != null && !geo.has("minecraft:geometry")) {
            erreurs.add("`modele` : " + fiche.modele() + " ne contient pas de « minecraft:geometry » (export GeckoLib attendu)");
        }

        JsonObject animations = verifierAsset("animations", fiche.animations(), ANIMATIONS, ".animation.json", erreurs)
                ? lireAssetJson("animations", fiche.animations(), erreurs) : null;
        if (animations != null) {
            if (animations.get("animations") instanceof JsonObject toutes) {
                List<String> erreursImpact = new ArrayList<>();
                List<String> avertissementsImpact = new ArrayList<>();
                toutes.asMap().forEach((nom, animation) -> impacts.put(nom, animation instanceof JsonObject objet
                        ? Impact.read(nom, objet, erreursImpact, avertissementsImpact) : new Impact(0, false, 0)));
                toutes.asMap().forEach((nom, animation) -> {
                    if (animation instanceof JsonObject objet && objet.get("sound_effects") instanceof JsonObject effets) {
                        effets.asMap().values().forEach(effet -> verifierSonAnimation(nom, effet, avertissementsImpact));
                    }
                });
                erreursImpact.forEach(erreur -> erreurs.add("`animations` : " + erreur));
                avertissementsImpact.forEach(avertissement -> avertissements.add("`animations` : " + avertissement));
            } else {
                erreurs.add("`animations` : " + fiche.animations() + " ne contient pas d'objet « animations »");
            }
        }

        if (geo != null) {
            poses.put(fiche.id(), Pose.read(geo, animations));
        }

        for (String role : FicheMonstre.ROLES_OBLIGATOIRES) {
            if (!fiche.rolesAnimation().containsKey(role)) {
                erreurs.add("`roles_animation` : le rôle obligatoire « " + role + " » n'a pas d'animation");
            }
        }
        if (animations != null) {
            fiche.rolesAnimation().forEach((role, nom) -> {
                if (!impacts.containsKey(nom)) {
                    erreurs.add("`roles_animation." + role + "` : l'animation « " + nom + " » n'existe pas dans " + fiche.animations()
                            + " (animations trouvées : " + String.join(", ", impacts.keySet()) + ")");
                }
            });
        }
        if (fiche.comportement().combat()) {
            fiche.animation("attack").ifPresentOrElse(nom -> {
                Impact impact = impacts.get(nom);
                if (impact != null && !impact.marqueur()) {
                    avertissements.add("`roles_animation.attack` : « " + nom + " » n'a pas de marqueur « impact », les dégâts tombent"
                            + " à la moitié de l'animation (" + impact.secondes() + " s)");
                }
            }, () -> avertissements.add("comportement « " + fiche.comportement().getSerializedName()
                    + " » sans rôle `attack` : le monstre frappera sans animation"));
        }
        if (fiche.comportement() == FicheMonstre.Comportement.FUYARD || fiche.comportement() == FicheMonstre.Comportement.MARCHAND) {
            avertissements.add("comportement « " + fiche.comportement().getSerializedName()
                    + " » : la monnaie vivante n'est pas lue par Dungeon Defenders, il se comporte en « passif »");
        }

        List<String> sonsDuMonstre = sonsDe(fiche.id());
        fiche.sons().forEach((role, nom) -> {
            if (!sonsDuMonstre.contains(nom)) {
                erreurs.add("`sons." + role + "` : le son « " + nom + " » n'existe pas pour " + fiche.id() + " (sons trouvés : "
                        + (sonsDuMonstre.isEmpty() ? "aucun" : String.join(", ", sonsDuMonstre)) + ") ; un son est une entrée entity."
                        + fiche.id() + ".<nom> de " + SONS);
            } else if (!FicheMonstre.ROLES_SON.contains(role)) {
                avertissements.add("`sons." + role + "` : seuls " + String.join(", ", FicheMonstre.ROLES_SON)
                        + " sont joués automatiquement, ce son ne servira qu'aux keyframes des animations");
            }
        });

        verifierTexture("texture", fiche.texture(), erreurs);
        Set<String> variantes = new HashSet<>();
        for (FicheMonstre.Variante variante : fiche.variantes()) {
            String champ = "variantes." + variante.id();
            if (!ID.matcher(variante.id()).matches()) {
                erreurs.add("`" + champ + "` : id de variante invalide (minuscules, chiffres et _ uniquement)");
            }
            if (!variantes.add(variante.id())) {
                erreurs.add("`" + champ + "` : variante déclarée deux fois");
            }
            verifierTexture(champ + ".texture", variante.texture(), erreurs);
        }
    }

    /** Une texture de monstre, et son calque lumineux {@code <texture>_glowmask.png} s'il existe. */
    private void verifierTexture(String champ, Identifier texture, List<String> erreurs) {
        if (verifierAsset(champ, texture, "textures/", ".png", erreurs)) {
            String chemin = texture.getPath();
            Identifier glowmask = texture.withPath(chemin.substring(0, chemin.length() - ".png".length()) + GLOWMASK + ".png");
            if (jar.containsFile(cheminAsset(glowmask))) {
                glowmasks.add(texture);
            }
        }
    }

    /** Les noms des sons d'un monstre : les événements {@code entity.<id>.<nom>} du sounds.json, triés. */
    private List<String> sonsDe(String id) {
        String prefixe = "entity." + id + ".";
        return sons.stream().filter(e -> e.startsWith(prefixe)).map(e -> e.substring(prefixe.length())).toList();
    }

    /**
     * Une keyframe de son d'une animation ({@code "sound_effects": {"0.58": {"effect": "dungeon_defenders:entity.golem.step"}}}).
     * GeckoLib ne la joue que si l'événement est enregistré : une keyframe vers un son non déclaré resterait muette.
     */
    private void verifierSonAnimation(String animation, JsonElement effet, List<String> avertissements) {
        String son = effet instanceof JsonObject objet && objet.get("effect") instanceof JsonElement e && e.isJsonPrimitive()
                ? e.getAsString().split("\\|")[0] : null;
        Identifier id = son == null ? null : Identifier.tryParse(son);
        if (id == null) {
            avertissements.add("animation « " + animation + " » : keyframe de son sans « effect » lisible, elle sera muette");
        } else if (!id.getNamespace().equals("minecraft")
                && !(id.getNamespace().equals(DungeonDefendersMod.MODID) && sons.contains(id.getPath()))) {
            avertissements.add("animation « " + animation + " » : le son « " + id + " » n'est pas déclaré dans " + SONS
                    + ", il sera muet");
        }
    }

    /** Les événements déclarés dans {@link #SONS} ; aucun si le fichier manque ou est illisible (loggé). */
    private Set<String> lireSons() {
        if (!jar.containsFile(SONS)) {
            return Set.of();
        }
        List<String> erreurs = new ArrayList<>();
        JsonElement json = lireJson(SONS, erreurs);
        if (json == null || !json.isJsonObject()) {
            LOGGER.error("{} ignoré, aucun son de l'Atelier ne sera joué : {}", SONS,
                    erreurs.isEmpty() ? "ce n'est pas un objet JSON" : String.join(" ; ", erreurs));
            return Set.of();
        }
        Set<String> evenements = new TreeSet<>();
        json.getAsJsonObject().keySet().forEach(cle -> {
            if (Identifier.isValidPath(cle)) {
                evenements.add(cle);
            } else {
                LOGGER.error("{} : nom d'événement « {} » invalide (minuscules, chiffres, _ . - /), ignoré", SONS, cle);
            }
        });
        return evenements;
    }

    /** Vérifie qu'un asset désigne un fichier du jar, dans le dossier d'où le jeu le lit. */
    private boolean verifierAsset(String champ, Identifier asset, String dossier, String extension, List<String> erreurs) {
        if (!asset.getNamespace().equals(DungeonDefendersMod.MODID)) {
            erreurs.add("`" + champ + "` : " + asset + " doit être dans le namespace « " + DungeonDefendersMod.MODID + " »");
        } else if (!asset.getPath().startsWith(dossier) || !asset.getPath().endsWith(extension)) {
            erreurs.add("`" + champ + "` : " + asset + " doit être de la forme " + DungeonDefendersMod.MODID + ":" + dossier + "…" + extension);
        } else if (!jar.containsFile(cheminAsset(asset))) {
            erreurs.add("`" + champ + "` : fichier introuvable : " + cheminAsset(asset));
        } else {
            return true;
        }
        return false;
    }

    private @Nullable JsonObject lireAssetJson(String champ, Identifier asset, List<String> erreurs) {
        List<String> erreursLecture = new ArrayList<>();
        JsonElement json = lireJson(cheminAsset(asset), erreursLecture);
        erreursLecture.forEach(erreur -> erreurs.add("`" + champ + "` : " + erreur));
        if (json != null && !json.isJsonObject()) {
            erreurs.add("`" + champ + "` : " + cheminAsset(asset) + " n'est pas un objet JSON");
            return null;
        }
        return json == null ? null : json.getAsJsonObject();
    }

    private @Nullable JsonElement lireJson(String chemin, List<String> erreurs) {
        try (InputStream in = jar.openFile(chemin); Reader reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
            return JsonParser.parseReader(reader);
        } catch (IOException | RuntimeException e) {
            erreurs.add(chemin + " illisible (JSON mal formé ?) : " + e.getMessage());
            return null;
        }
    }

    private static String cheminAsset(Identifier asset) {
        return "assets/" + asset.getNamespace() + "/" + asset.getPath();
    }
}
