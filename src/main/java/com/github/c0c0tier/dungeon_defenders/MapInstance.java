package com.github.c0c0tier.dungeon_defenders;

import com.github.c0c0tier.dungeon_defenders.init.MapDefinition;
import com.github.c0c0tier.dungeon_defenders.init.ModAttachments;
import com.github.c0c0tier.dungeon_defenders.init.ModBlocks;
import com.github.c0c0tier.dungeon_defenders.init.ModChunkTickets;
import com.github.c0c0tier.dungeon_defenders.init.PhaseTransitions;
import com.mojang.logging.LogUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.phys.AABB;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

// "La map actuellement active" : un seul emplacement partagé, réutilisé pour n'importe quelle
// map choisie dans MapSelectionScreen — une seule partie active à la fois sur tout le serveur
// (voir doc/05-etat-et-problemes-connus.md, "Système de maps/structures"), donc pas besoin
// d'une coordonnée par map.
//
// Depuis le 2026-09-02, la map choisie est réellement chargée depuis sa structure `.nbt`, par
// le même mécanisme que la taverne (voir TavernSpawn) : nettoyage de la zone dimensionné sur la
// structure, pose, puis recherche du marqueur de spawn. L'arène placeholder ne sert plus que de
// repli quand aucune structure n'est trouvée.
public final class MapInstance {

    private static final Logger LOGGER = LogUtils.getLogger();

    /** Coordonnée partagée par toutes les maps, loin de la taverne (voir TavernSpawn.SPAWN_POS). */
    public static final BlockPos MAP_POS = new BlockPos(10000, 65, 0);
    /** Nom (sans le "/") de la commande de retour à la taverne — voir ModCommands et PhaseTransitions. */
    public static final String RETURN_COMMAND = "dd_leave";

    private static final int PLATFORM_RADIUS = 8;
    // Marge de nettoyage autour de l'emprise réelle : rattrape une map précédente plus grande,
    // et les tours que les joueurs auraient posées en bordure.
    static final int CLEAR_MARGIN = 10;
    /**
     * Ce que l'éditeur enregistre et nettoie autour de la map posée (blocs). Large, pour qu'une construction qui
     * dépasse de la boîte ne soit jamais perdue en silence ; le balayage saute les zones vides (voir {@link AreaScan}).
     */
    public static final int EDIT_MARGIN = 64;
    // Hauteur de repli pour ModAttachments.PLAYFIELD_SIZE_Y quand l'arène provisoire est posée
    // (pas de vraie structure) : buildPlaceholderArena ne pose qu'un sol, aucune "hauteur"
    // réelle à exposer, cette valeur ne sert qu'à borner le scan de repérage du cristal côté
    // client (MapOverlayClientEvents) — valeur de test, jamais vue en jeu.
    private static final int PLACEHOLDER_HEIGHT = 16;

    private MapInstance() {
    }

    /**
     * Nettoie l'emplacement, y pose la map demandée, et téléporte tous les joueurs — au
     * {@code PLAYER_SPAWN} de la map si son créateur en a posé un, sinon à {@link #MAP_POS}.
     *
     * @param map la map choisie, ou {@code null} pour l'arène placeholder (aucune map disponible).
     */
    public static void startGame(ServerLevel level, @Nullable MapDefinition map) {
        // La Taverne sert de zone d'essai libre pour les tours : celles qui y traînent n'ont
        // rien à faire là pendant la partie, et sans ce ménage elles resteraient plantées
        // jusqu'au prochain chargement du monde.
        // Un travail en cours dans l'éditeur n'est pas perdu parce qu'on lance une partie sans l'avoir enregistré.
        MapVersions.keep(level, MapVersions.BEFORE);
        TavernSpawn.clearTestTowers(level);
        MapEditor.testing = null;

        // Vague 1, phase Construction, compteurs et score à zéro, plus le nombre de vagues
        // propre à cette map. Explicite depuis que la phase par défaut est TAVERN et non plus
        // BUILD — sans ça, on arriverait sur la map en phase Taverne, tours gratuites et aucune
        // vague.
        PhaseTransitions.startNewGame(level, map != null ? map.waveCount() : MapDefinition.DEFAULT_WAVE_COUNT);

        // Mémorisée pour le bouton "Rejouer" de l'écran de fin de partie, qui doit relancer LA
        // MÊME map alors que l'écran de choix est fermé depuis longtemps côté client.
        // Multiplicateur de score propre à la map (bloc de configuration), lu par ScoreKeeper.
        level.setData(ModAttachments.MAP_SCORE_MULTIPLIER,
                map != null ? map.scoreMultiplier() : MapDefinition.DEFAULT_SCORE_MULTIPLIER);
        level.setData(ModAttachments.CURRENT_MAP, map != null ? map.structureId().toString() : "");
        level.syncData(ModAttachments.CURRENT_MAP);

        long placementStart = System.nanoTime();
        BlockPos spawnPos = placeMap(level, map);
        // Temps de pose (nettoyage, structure, eau, marqueur) : la mesure des grandes maps, lue dans les logs.
        LOGGER.info("Map {} posée en {} ms (taille {}).", map != null ? map.structureId() : "provisoire",
                (System.nanoTime() - placementStart) / 1_000_000, sizeOf(level, map));
        teleportAllPlayers(level, spawnPos);
        announceIntro(level, map);

        // Heure figée propre à la map (bloc de configuration), sinon celle par défaut.
        WorldTime.freezeAt(level, map != null ? map.timeOfDay() : WorldTime.USE_DEFAULT);

        // Recalculé une seconde fois, explicitement, une fois la structure posée : l'appel fait
        // par startNewGame() ci-dessus tourne AVANT placeMap(), donc avec les spawners de la
        // partie précédente (ou aucun, sur une toute première partie) — jamais ceux qu'on vient
        // de poser. Ajouté le 2026-09-12 contre un total de vague bloqué à 0 ; la vraie cause de
        // ce bug a été trouvée le 2026-09-29 (SpawnerBlockEntity#setRemoved retirait du registre
        // le spawner qui venait de REMPLACER l'ancien à la même position, voir ce fichier).
        // Cet appel reste utile : synchrone, juste après que placeInWorld ait appliqué le NBT de
        // chaque spawner, il donne le bon total immédiatement plutôt qu'au tick suivant.
        PhaseTransitions.recomputeWaveEnemiesTotal(level);

        // Sans ça, Minecraft ne fait tourner que les chunks proches du groupe : un spawner à
        // l'autre bout de la map cesserait simplement de fonctionner, sans erreur ni message.
        Vec3i size = sizeOf(level, map);
        ModChunkTickets.forceZone(level, zoneFrom(size), zoneSize(size));

        // Réexpose cette même taille au client, pour le plan de la mini-map (MapOverlay) — voir
        // ModAttachments.PLAYFIELD_SIZE_X/Y/Z. Repli sur l'emprise de l'arène provisoire
        // (2 * PLATFORM_RADIUS + 1 en X/Z, comme buildPlaceholderArena) quand size est null ;
        // pas de vraie notion de hauteur pour une simple plateforme, PLACEHOLDER_HEIGHT n'est
        // qu'une marge suffisante pour le scan de repérage du cristal côté client.
        int sizeX = size != null ? size.getX() : 2 * PLATFORM_RADIUS + 1;
        int sizeY = size != null ? size.getY() : PLACEHOLDER_HEIGHT;
        int sizeZ = size != null ? size.getZ() : 2 * PLATFORM_RADIUS + 1;
        level.setData(ModAttachments.PLAYFIELD_SIZE_X, sizeX);
        level.setData(ModAttachments.PLAYFIELD_SIZE_Y, sizeY);
        level.setData(ModAttachments.PLAYFIELD_SIZE_Z, sizeZ);
        level.syncData(ModAttachments.PLAYFIELD_SIZE_X);
        level.syncData(ModAttachments.PLAYFIELD_SIZE_Y);
        level.syncData(ModAttachments.PLAYFIELD_SIZE_Z);
    }

    /**
     * L'éditeur de maps (voir {@link MapEditor}) : pose la map {@code base} comme point de départ, sans lancer de partie
     * (phase Taverne : ni vague, ni monstres), ou, sans base, le vide avec un seul bloc, la table du cartographe.
     * Renvoie l'endroit où poser le joueur.
     *
     * @param clearBlank sans base : vide aussi ce qui a été bâti autour du point de départ (demandé explicitement par
     *                   « Nouvelle map vide », jamais à la simple entrée, pour ne pas effacer un travail en cours)
     */
    static BlockPos openEditor(ServerLevel level, @Nullable MapDefinition base, boolean clearBlank) {
        TavernSpawn.clearTestTowers(level);
        ModChunkTickets.releaseAll(level);
        PhaseTransitions.enterTavern(level);
        level.setData(ModAttachments.MAP_SCORE_MULTIPLIER, 1.0F);
        BlockPos arrival;
        Vec3i size = null;
        if (base != null && level.getStructureManager().get(base.structureId()).isPresent()) {
            level.setData(ModAttachments.CURRENT_MAP, base.structureId().toString());
            arrival = placeMap(level, base);
            size = sizeOf(level, base);
            WorldTime.freezeAt(level, base.timeOfDay());
        } else {
            level.setData(ModAttachments.CURRENT_MAP, "");
            if (clearBlank) {
                clearPlacedMap(level);
                clearZone(level, MAP_POS.offset(-EDITOR_BLANK_RADIUS, -10, -EDITOR_BLANK_RADIUS),
                        new Vec3i(2 * EDITOR_BLANK_RADIUS + 1, 130, 2 * EDITOR_BLANK_RADIUS + 1));
            }
            // Le seul bloc du vide : la table du cartographe, qui ouvre l'interface de l'éditeur.
            if (level.getBlockState(MAP_POS.below()).isAir()) {
                level.setBlockAndUpdate(MAP_POS.below(), ModBlocks.MAP_EDITOR_TABLE.get().defaultBlockState());
            }
            arrival = MAP_POS;
            WorldTime.freezeAt(level, WorldTime.USE_DEFAULT);
        }
        level.syncData(ModAttachments.CURRENT_MAP);
        ModChunkTickets.forceZone(level, zoneFrom(size), zoneSize(size));
        int sizeX = size != null ? size.getX() : 2 * PLATFORM_RADIUS + 1;
        int sizeY = size != null ? size.getY() : PLACEHOLDER_HEIGHT;
        int sizeZ = size != null ? size.getZ() : 2 * PLATFORM_RADIUS + 1;
        level.setData(ModAttachments.PLAYFIELD_SIZE_X, sizeX);
        level.setData(ModAttachments.PLAYFIELD_SIZE_Y, sizeY);
        level.setData(ModAttachments.PLAYFIELD_SIZE_Z, sizeZ);
        level.syncData(ModAttachments.PLAYFIELD_SIZE_X);
        level.syncData(ModAttachments.PLAYFIELD_SIZE_Y);
        level.syncData(ModAttachments.PLAYFIELD_SIZE_Z);
        return arrival;
    }

    /** Rayon (blocs) de la zone vidée par « Nouvelle map vide », et de la zone ouverte à l'enregistrement d'une map bâtie dans le vide. */
    public static final int EDITOR_BLANK_RADIUS = 64;

    /** Nettoie l'emplacement (plus besoin d'y rester) et ramène tout le monde à la taverne. */
    public static void returnToTavern(ServerLevel level) {
        MapEditor.testing = null;
        // Relâché avant le nettoyage : plus personne ne joue ici, rien ne doit rester chargé.
        ModChunkTickets.releaseAll(level);
        if (!clearPlacedMap(level)) {
            clearZone(level, zoneFrom(null), zoneSize(null));
        }
        level.setData(ModAttachments.CURRENT_MAP, "");
        level.syncData(ModAttachments.CURRENT_MAP);
        PhaseTransitions.enterTavern(level);
        // La taverne retrouve l'heure par défaut, quelle qu'ait été celle de la map quittée.
        WorldTime.freezeAt(level, WorldTime.USE_DEFAULT);
        // Pas TavernSpawn.SPAWN_POS en dur : si la structure de la taverne pose son propre
        // marqueur player_spawn, c'est lui qui fait foi (voir TavernSpawn#arrivalPos).
        teleportAllPlayers(level, TavernSpawn.arrivalPos(level));
    }

    /**
     * Pose la structure de la map et renvoie la position d'arrivée des joueurs. Repli sur
     * l'arène placeholder si aucune map n'est choisie ou si sa structure a disparu entre le
     * moment où le client l'a listée et le clic sur "Jouer".
     */
    private static BlockPos placeMap(ServerLevel level, @Nullable MapDefinition map) {
        Optional<StructureTemplate> template = map == null
                ? Optional.empty()
                : level.getStructureManager().get(map.structureId());

        if (template.isEmpty()) {
            if (map != null) {
                LOGGER.warn("Structure de map introuvable ({}) : repli sur l'arène provisoire.", map.structureId());
            }
            // PAS de clearZone ici (même incident que TavernSpawn, 2026-09-06) : MAP_POS est
            // l'endroit où un créateur bâtit sa map à la main avant de la sauvegarder en
            // structure. Nettoyer à chaque "Jouer" sans structure trouvée effacerait ce travail
            // en cours — buildPlaceholderArena ne fait que (re)poser le sol, sans rien effacer
            // autour.
            buildPlaceholderArena(level);
            return MAP_POS;
        }

        Vec3i size = template.get().getSize();
        BlockPos origin = originOf(size);

        // Même chose que la taverne : les entités d'une partie précédente encore sauvegardées (monstres d'une partie
        // interrompue par un arrêt du serveur) arrivent après le nettoyage ; ZoneReset les retire à leur chargement.
        // L'emprise de la map précédente d'abord : plus grande que la nouvelle, ses bords resteraient autour d'elle.
        Vec3i previous = level.getData(ModAttachments.MAP_PLACED_SIZE);
        if (previous.getX() > size.getX() || previous.getY() > size.getY() || previous.getZ() > size.getZ()) {
            clearPlacedMap(level);
        }
        ZoneReset.begin(level, "map", boxOf(zoneFrom(size), zoneSize(size)));
        clearEditArea(level, size);
        level.setData(ModAttachments.MAP_PLACED_SIZE, size);

        // UPDATE_CLIENTS et pas UPDATE_ALL : pas de cascade de mises à jour de voisinage sur
        // chaque bloc posé, seulement l'affichage — même choix que la taverne et que le bloc de
        // structure vanilla.
        template.get().placeInWorld(level, origin, origin, new StructurePlaceSettings(),
                RandomSource.create(), Block.UPDATE_CLIENTS);

        MapWater.replaceDecor(level, zoneFrom(size), zoneSize(size));
        BlockPos marker = findAndConsumeSpawnMarker(level, zoneFrom(size), zoneSize(size));
        return marker != null ? marker : MAP_POS;
    }

    /** Efface toute l'emprise de la dernière map posée. Faux s'il n'y en a pas de connue. */
    private static boolean clearPlacedMap(ServerLevel level) {
        Vec3i placed = level.getData(ModAttachments.MAP_PLACED_SIZE);
        if (placed.equals(Vec3i.ZERO)) {
            return false;
        }
        clearEditArea(level, placed);
        level.setData(ModAttachments.MAP_PLACED_SIZE, Vec3i.ZERO);
        return true;
    }

    /** Vide la boîte d'une map de cette taille, plus {@link #EDIT_MARGIN} blocs autour : tout ce que l'éditeur enregistrerait. */
    private static void clearEditArea(ServerLevel level, Vec3i size) {
        clearZone(level, originOf(size).offset(-EDIT_MARGIN, -EDIT_MARGIN, -EDIT_MARGIN),
                size.offset(2 * EDIT_MARGIN, 2 * EDIT_MARGIN, 2 * EDIT_MARGIN));
    }

    // Taille réelle de la structure posée, ou null si on est retombé sur l'arène provisoire —
    // les deux zones (nettoyage, force-chargement) doivent couvrir exactement le même volume.
    private static @Nullable Vec3i sizeOf(ServerLevel level, @Nullable MapDefinition map) {
        if (map == null) {
            return null;
        }
        return level.getStructureManager().get(map.structureId())
                .map(StructureTemplate::getSize)
                .orElse(null);
    }

    // La map est centrée horizontalement sur MAP_POS, sa couche la plus basse juste sous MAP_POS
    // — même convention que la taverne, pour qu'un créateur n'ait pas deux règles à retenir.
    public static BlockPos originOf(Vec3i size) {
        return new BlockPos(
                MAP_POS.getX() - size.getX() / 2,
                MAP_POS.getY() - 1,
                MAP_POS.getZ() - size.getZ() / 2);
    }

    // Emprise à nettoyer. Sans structure (repli placeholder), on retombe sur un volume fixe
    // autour de MAP_POS, comme avant.
    private static BlockPos zoneFrom(@Nullable Vec3i size) {
        if (size == null) {
            int radius = PLATFORM_RADIUS + CLEAR_MARGIN;
            return MAP_POS.offset(-radius, -CLEAR_MARGIN, -radius);
        }
        return originOf(size).offset(-CLEAR_MARGIN, -CLEAR_MARGIN, -CLEAR_MARGIN);
    }

    private static Vec3i zoneSize(@Nullable Vec3i size) {
        if (size == null) {
            int radius = PLATFORM_RADIUS + CLEAR_MARGIN;
            return new Vec3i(2 * radius + 1, 2 * CLEAR_MARGIN + 1, 2 * radius + 1);
        }
        return size.offset(2 * CLEAR_MARGIN, 2 * CLEAR_MARGIN, 2 * CLEAR_MARGIN);
    }

    /**
     * Remet la zone à zéro : les blocs d'abord, les entités ensuite (joueurs exceptés). Même
     * ordre délibéré que {@code TavernSpawn#clearZone} — écrire un bloc force le chargement de
     * son chunk, donc balayer les blocs en premier garantit que les entités interrogées ensuite
     * sont bien chargées. Emporte au passage les monstres de la partie précédente.
     */
    private static void clearZone(ServerLevel level, BlockPos from, Vec3i size) {
        BlockState air = Blocks.AIR.defaultBlockState();
        // Écrire de l'air dans le bloc qu'on vient de lire ne gêne pas le balayage, qui ne relit jamais une position passée.
        AreaScan.forEachSolid(level, from, from.offset(size).offset(-1, -1, -1),
                (pos, state) -> level.setBlockAndUpdate(pos.immutable(), air));

        for (Entity entity : level.getEntitiesOfClass(Entity.class, boxOf(from, size), e -> !(e instanceof Player))) {
            entity.discard();
        }
    }

    private static AABB boxOf(BlockPos from, Vec3i size) {
        return new AABB(from.getX(), from.getY(), from.getZ(),
                from.getX() + size.getX(), from.getY() + size.getY(), from.getZ() + size.getZ());
    }

    private static void buildPlaceholderArena(ServerLevel level) {
        BlockState floor = Blocks.SMOOTH_STONE.defaultBlockState();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int x = -PLATFORM_RADIUS; x <= PLATFORM_RADIUS; x++) {
            for (int z = -PLATFORM_RADIUS; z <= PLATFORM_RADIUS; z++) {
                pos.set(MAP_POS.getX() + x, MAP_POS.getY() - 1, MAP_POS.getZ() + z);
                level.setBlockAndUpdate(pos, floor);
            }
        }
    }

    // Cherche le marqueur dans le MONDE (et non dans le template comme le fait la taverne) : ici
    // il doit être **retiré** après usage — "se supprime pour ne pas le voir", comme prévu au
    // départ — donc il faut agir sur le bloc réellement posé. Un seul marqueur est attendu par
    // map ; le premier trouvé gagne.
    private static @Nullable BlockPos findAndConsumeSpawnMarker(ServerLevel level, BlockPos from, Vec3i size) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int x = 0; x < size.getX(); x++) {
            for (int y = 0; y < size.getY(); y++) {
                for (int z = 0; z < size.getZ(); z++) {
                    pos.set(from.getX() + x, from.getY() + y, from.getZ() + z);
                    if (level.getBlockState(pos).is(ModBlocks.PLAYER_SPAWN.get())) {
                        BlockPos found = pos.immutable();
                        level.setBlockAndUpdate(found, Blocks.AIR.defaultBlockState());
                        return found;
                    }
                }
            }
        }
        return null;
    }

    /**
     * Le texte d'introduction d'une map, s'il existe : clé {@code dungeon_defenders.map_intro.<pack>.<id>} des fichiers
     * de langue (les campagnes à histoire, comme Ambreval). Testée côté serveur, qui charge aussi les langues des mods :
     * une map sans texte n'envoie rien, plutôt qu'une clé brute.
     */
    private static void announceIntro(ServerLevel level, @Nullable MapDefinition map) {
        if (map == null) {
            return;
        }
        String key = introKey(map);
        if (!net.minecraft.locale.Language.getInstance().has(key)) {
            return;
        }
        net.minecraft.network.chat.Component intro = net.minecraft.network.chat.Component.translatable(key)
                .withStyle(net.minecraft.ChatFormatting.GOLD, net.minecraft.ChatFormatting.ITALIC);
        for (ServerPlayer player : level.players()) {
            player.sendSystemMessage(map.mapDisplayName().copy().withStyle(net.minecraft.ChatFormatting.YELLOW));
            player.sendSystemMessage(intro);
        }
    }

    public static String introKey(MapDefinition map) {
        return "dungeon_defenders.map_intro." + map.packId() + "." + map.mapId();
    }

    // Tous les joueurs de la Level, pas seulement celui qui a cliqué "Jouer" : une seule
    // partie active à la fois, donc tout le monde part ensemble (voir la discussion dans
    // 05-etat-et-problemes-connus.md).
    private static void teleportAllPlayers(ServerLevel level, BlockPos destination) {
        List<ServerPlayer> players = new ArrayList<>(level.players());
        for (ServerPlayer player : players) {
            player.teleportTo(destination.getX() + 0.5, destination.getY(), destination.getZ() + 0.5);
        }
    }
}
