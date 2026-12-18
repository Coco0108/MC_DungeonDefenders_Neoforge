package com.github.c0c0tier.dungeon_defenders.gametest;

import com.github.c0c0tier.dungeon_defenders.init.ExperienceCurve;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import com.github.c0c0tier.dungeon_defenders.atelier.BlocModele;
import com.github.c0c0tier.dungeon_defenders.atelier.BlocModeleOriente;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import com.github.c0c0tier.dungeon_defenders.atelier.FicheBloc;
import com.github.c0c0tier.dungeon_defenders.atelier.FicheObjet;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import com.github.c0c0tier.dungeon_defenders.block.entity.TrainingDummyBlockEntity;
import com.github.c0c0tier.dungeon_defenders.entity.TrainingDummyEntity;
import com.github.c0c0tier.dungeon_defenders.atelier.Atelier;
import com.github.c0c0tier.dungeon_defenders.ZoneReset;
import com.github.c0c0tier.dungeon_defenders.atelier.AtelierEntities;
import com.github.c0c0tier.dungeon_defenders.atelier.AtelierMonster;
import com.github.c0c0tier.dungeon_defenders.atelier.FicheMonstre;
import com.github.c0c0tier.dungeon_defenders.entity.ai.RangedAttackEterniaCrystalGoal;
import net.minecraft.world.entity.EntitySpawnReason;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.ArrayList;
import java.util.HashMap;
import com.github.c0c0tier.dungeon_defenders.CombatCountdown;
import com.github.c0c0tier.dungeon_defenders.Config;
import com.github.c0c0tier.dungeon_defenders.DungeonDefendersMod;
import com.github.c0c0tier.dungeon_defenders.ModEvents;
import com.github.c0c0tier.dungeon_defenders.WorldTime;
import com.github.c0c0tier.dungeon_defenders.block.entity.EterniaCrystalBlockEntity;
import com.github.c0c0tier.dungeon_defenders.block.ManaChestBlock;
import com.github.c0c0tier.dungeon_defenders.block.entity.AbstractTowerBlockEntity;
import com.github.c0c0tier.dungeon_defenders.block.entity.AbstractTurretBlockEntity;
import com.github.c0c0tier.dungeon_defenders.block.entity.AcidSprayerBlockEntity;
import com.github.c0c0tier.dungeon_defenders.block.entity.CatalystPylonBlockEntity;
import com.github.c0c0tier.dungeon_defenders.block.entity.FlaskLauncherBlockEntity;
import com.github.c0c0tier.dungeon_defenders.block.entity.FrostStillBlockEntity;
import com.github.c0c0tier.dungeon_defenders.block.entity.ManaCondenserBlockEntity;
import com.github.c0c0tier.dungeon_defenders.entity.Corrosion;
import com.github.c0c0tier.dungeon_defenders.init.HeroDefinition;
import com.github.c0c0tier.dungeon_defenders.init.HeroStat;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import com.github.c0c0tier.dungeon_defenders.block.entity.BoulderThrowerBlockEntity;
import com.github.c0c0tier.dungeon_defenders.block.entity.CrystalSpireBlockEntity;
import com.github.c0c0tier.dungeon_defenders.block.entity.GeyserBlockEntity;
import com.github.c0c0tier.dungeon_defenders.block.entity.IronBarricadeBlockEntity;
import com.github.c0c0tier.dungeon_defenders.block.entity.MudTotemBlockEntity;
import com.github.c0c0tier.dungeon_defenders.block.entity.MagnetCoilBlockEntity;
import com.github.c0c0tier.dungeon_defenders.block.entity.ManaChestBlockEntity;
import com.github.c0c0tier.dungeon_defenders.block.entity.PistonSlammerBlockEntity;
import com.github.c0c0tier.dungeon_defenders.block.entity.RepairStationBlockEntity;
import com.github.c0c0tier.dungeon_defenders.block.entity.MapConfigBlockEntity;
import com.github.c0c0tier.dungeon_defenders.block.entity.SpawnerBlockEntity;
import com.github.c0c0tier.dungeon_defenders.entity.ai.AttackPriorityTargetGoal;
import com.github.c0c0tier.dungeon_defenders.init.BalanceValue;
import com.github.c0c0tier.dungeon_defenders.init.DifficultyScaling;
import com.github.c0c0tier.dungeon_defenders.init.EnemyBehavior;
import com.github.c0c0tier.dungeon_defenders.init.EnemyDefinition;
import com.github.c0c0tier.dungeon_defenders.init.EnemyRegistry;
import com.github.c0c0tier.dungeon_defenders.init.GameBalance;
import com.github.c0c0tier.dungeon_defenders.init.GameDifficulty;
import com.github.c0c0tier.dungeon_defenders.init.GamePhase;
import com.github.c0c0tier.dungeon_defenders.init.LegacyEnemyIds;
import com.github.c0c0tier.dungeon_defenders.init.MapDefinition;
import com.github.c0c0tier.dungeon_defenders.init.MapPreviews;
import com.github.c0c0tier.dungeon_defenders.init.ModAttachments;
import com.github.c0c0tier.dungeon_defenders.init.ModBlocks;
import com.github.c0c0tier.dungeon_defenders.init.PhaseTransitions;
import com.github.c0c0tier.dungeon_defenders.init.ScoreKeeper;
import com.github.c0c0tier.dungeon_defenders.init.ScoreSource;
import com.github.c0c0tier.dungeon_defenders.init.TowerDefinition;
import com.github.c0c0tier.dungeon_defenders.init.TowerStat;
import com.github.c0c0tier.dungeon_defenders.init.TowerStats;
import com.github.c0c0tier.dungeon_defenders.init.TowerStatsRegistry;
import com.github.c0c0tier.dungeon_defenders.item.HeroWeaponItem;
import com.github.c0c0tier.dungeon_defenders.item.HeroWeapons;
import com.github.c0c0tier.dungeon_defenders.loot.Equipment;
import com.github.c0c0tier.dungeon_defenders.loot.LootGenerator;
import com.github.c0c0tier.dungeon_defenders.loot.LootRarity;
import com.github.c0c0tier.dungeon_defenders.loot.LootWeapon;
import com.google.gson.JsonParser;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.clock.WorldClock;
import net.minecraft.world.clock.WorldClocks;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.function.Consumer;

// Premiers gametests du mod : vérifient de la logique pure de block entity/attachments, sans
// dépendre d'un monstre, d'un joueur ou de plusieurs ticks — les scénarios les plus simples à
// rendre fiables (pas de minuteur, pas d'IA, résultat connu dès le premier tick). Tournent via
// `./gradlew gameTestServer` (voir doc/03-build-et-lancement.md) ou `/test runall` en jeu.
// Structure partagée par les deux : data/dungeon_defenders/structure/gametest/empty.nbt, un
// gabarit 3x3x3 sans le moindre bloc (juste une zone délimitée) — aucun des deux tests n'a
// besoin d'un sol ou d'un décor existant, ils posent/lisent leurs blocs eux-mêmes via
// GameTestHelper, qui n'a pas besoin d'appui pour placer un bloc (contrairement à un joueur qui
// clique, pas de vérification canSurvive).
@EventBusSubscriber(modid = DungeonDefendersMod.MODID)
public final class DungeonDefendersGameTests {

    private static final Identifier EMPTY_STRUCTURE =
            Identifier.fromNamespaceAndPath(DungeonDefendersMod.MODID, "gametest/empty");
    private static final int MAX_TICKS = 20;
    /** Les lieux à visiter (doc/DEMANDE_ATELIER_LIEUX.md), namespace dungeon_defenders_lieux : ni spawner ni cristal. */
    private static final List<String> LIEUX = List.of("lieu_mage", "lieu_jardins", "lieu_remparts", "lieu_fleches", "lieu_sommet", "lieu_cour", "lieu_armurerie",
            "lieu_trone", "lieu_communs", "lieu_puits", "lieu_fonderie", "lieu_alchimie");

    /** Les décors sans chemin (doc/DEMANDE_ATELIER_CHEMINS.md), namespace dungeon_defenders_decors : contrôlés comme les lieux. */
    private static final List<String> DECORS = List.of("decor_01", "decor_02", "decor_03", "decor_04", "decor_05");

    /** Les maps sans partie à jouer : lieux et décors sans chemin. */
    private static java.util.stream.Stream<Identifier> visitMaps() {
        return java.util.stream.Stream.concat(
                LIEUX.stream().map(map -> Identifier.fromNamespaceAndPath("dungeon_defenders_lieux", "map/" + map)),
                DECORS.stream().map(map -> Identifier.fromNamespaceAndPath("dungeon_defenders_decors", "map/" + map)));
    }

    /** Les maps à décorer (doc/DEMANDE_ATELIER_CHEMINS.md), namespace dungeon_defenders_chemins : jouables, sans décor. */
    private static final List<String> CHEMINS = java.util.stream.IntStream.rangeClosed(1, 17)
            .mapToObj(n -> String.format(java.util.Locale.ROOT, "chemin_%02d", n)).toList();

    /** Toutes les maps jouables livrées, dont les monstres doivent rejoindre le cristal. */
    private static java.util.stream.Stream<Identifier> playableMaps() {
        return java.util.stream.Stream.concat(
                ATELIER_MAPS.stream().map(map -> Identifier.fromNamespaceAndPath(DungeonDefendersMod.MODID, "map/" + map)),
                java.util.stream.Stream.concat(
                        CHEMINS.stream().map(map -> Identifier.fromNamespaceAndPath("dungeon_defenders_chemins", "map/" + map)),
                        AMBREVAL.stream().map(map -> Identifier.fromNamespaceAndPath("dungeon_defenders_ambreval", "map/" + map))));
    }

    /** La campagne Ambreval (doc/DEMANDE_ATELIER_CAMPAGNE_THEMATIQUE.md), namespace dungeon_defenders_ambreval. */
    private static final List<String> AMBREVAL = List.of("ambreval_01", "ambreval_02", "ambreval_03", "ambreval_04", "ambreval_05");

    private static final List<String> ATELIER_MAPS = List.of("mage_essai_4", "mage_essai_5", "puits_a", "puits_b", "fonderie_a",
            "fonderie_b", "mage_a", "mage_b", "alchimie_a", "alchimie_b",
            "essai_decor_remparts", "essai_decor_jardins", "essai_decor_sommet", "essai_decor_fleches", "communs_a", "trone_a", "essai_joueur_cave");

    private DungeonDefendersGameTests() {
    }

    @SubscribeEvent
    static void onRegisterGameTests(RegisterGameTestsEvent event) {
        // Pas de règle de jeu particulière à activer/désactiver pour ces deux tests (pas de
        // temps qui passe, pas de mob) : un environnement vide suffit.
        Holder<TestEnvironmentDefinition<?>> environment =
                event.registerEnvironment(Identifier.fromNamespaceAndPath(DungeonDefendersMod.MODID, "default"));

        event.registerTest(
                Identifier.fromNamespaceAndPath(DungeonDefendersMod.MODID, "eternia_crystal_damage"),
                ModGameTestInstance.create(
                        Identifier.fromNamespaceAndPath(DungeonDefendersMod.MODID, "eternia_crystal_damage"),
                        DungeonDefendersGameTests::eterniaCrystalDamage,
                        // L'animation de destruction dure 1,6 s (32 ticks) : plus que MAX_TICKS.
                        new TestData<>(environment, EMPTY_STRUCTURE, 60, 0, true)));

        event.registerTest(
                Identifier.fromNamespaceAndPath(DungeonDefendersMod.MODID, "phase_transitions"),
                ModGameTestInstance.create(
                        Identifier.fromNamespaceAndPath(DungeonDefendersMod.MODID, "phase_transitions"),
                        DungeonDefendersGameTests::phaseTransitions,
                        new TestData<>(environment, EMPTY_STRUCTURE, MAX_TICKS, 0, true)));
        // Passage des ennemis en data-driven (doc/data-driven/ennemis.md) : logique pure,
        // même principe que les deux tests ci-dessus.
        register(event, environment, "enemy_legacy_format", DungeonDefendersGameTests::enemyLegacyFormat);
        register(event, environment, "enemy_shipped_values", DungeonDefendersGameTests::enemyShippedValues);
        register(event, environment, "enemy_unknown_excluded_from_wave", DungeonDefendersGameTests::enemyUnknownExcludedFromWave);
        register(event, environment, "enemy_export_conversion", DungeonDefendersGameTests::enemyExportConversion);
        register(event, environment, "spawner_wave_step", DungeonDefendersGameTests::spawnerWaveStep);
        register(event, environment, "map_preview_storage", DungeonDefendersGameTests::mapPreviewStorage);
        register(event, environment, "enemy_variants", DungeonDefendersGameTests::enemyVariants);
        register(event, environment, "mana_chest_respawn", DungeonDefendersGameTests::manaChestRespawn, 120);
        register(event, environment, "world_time_frozen", DungeonDefendersGameTests::worldTimeFrozen);
        register(event, environment, "test_instances_serializable", DungeonDefendersGameTests::testInstancesSerializable);
        register(event, environment, "tavern_furniture_models", DungeonDefendersGameTests::tavernFurnitureModels);
        register(event, environment, "tavern_structure", DungeonDefendersGameTests::tavernStructure);
        register(event, environment, "zone_reset_old_entities", DungeonDefendersGameTests::zoneResetOldEntities);
        register(event, environment, "animated_blocks", DungeonDefendersGameTests::animatedBlocks);
        register(event, environment, "enemy_egg_spawns_exact_enemy", DungeonDefendersGameTests::enemyEggSpawnsExactEnemy);
        // Seuls dans leur lot : les tests d'un lot tournent côte à côte, et leurs monstres (l'archer, la cible de la
        // tourelle), qui vivent plusieurs ticks, seraient visés par les tours des tests voisins, à la place de leurs zombies.
        for (var alone : List.<java.util.Map.Entry<String, Consumer<GameTestHelper>>>of(
                java.util.Map.entry("atelier_capacities", DungeonDefendersGameTests::atelierCapacities),
                java.util.Map.entry("atelier_towers", DungeonDefendersGameTests::atelierTowers),
                java.util.Map.entry("tower_projectiles", DungeonDefendersGameTests::towerProjectiles),
                java.util.Map.entry("atelier_archer_ranged", DungeonDefendersGameTests::atelierArcherRanged),
                java.util.Map.entry("trapped_monster_dies", DungeonDefendersGameTests::trappedMonsterDies),
                // Ses monstres débordent de sa case : à côté d'autres tests, le rebond de la Flèche rocheuse part ailleurs.
                java.util.Map.entry("geomancer_towers", DungeonDefendersGameTests::geomancerTowers),
                java.util.Map.entry("resiniere_towers", DungeonDefendersGameTests::resiniereTowers))) {
            register(event, event.registerEnvironment(Identifier.fromNamespaceAndPath(DungeonDefendersMod.MODID, "seul_" + alone.getKey())),
                    alone.getKey(), alone.getValue(), alone.getKey().equals("trapped_monster_dies") ? 300 : 80);
        }
        register(event, environment, "forge_open_close", DungeonDefendersGameTests::forgeOpenClose);
        register(event, environment, "training_dummy_hurt", DungeonDefendersGameTests::trainingDummyHurt, 60);
        register(event, environment, "monsters_do_not_burn", DungeonDefendersGameTests::monstersDoNotBurn);
        register(event, environment, "score_bonuses", DungeonDefendersGameTests::scoreBonuses);
        register(event, environment, "combat_countdown", DungeonDefendersGameTests::combatCountdown);
        // Stats des tours en data-driven (doc/data-driven/tours.md).
        register(event, environment, "tower_shipped_values", DungeonDefendersGameTests::towerShippedValues);
        register(event, environment, "tower_stats_validation", DungeonDefendersGameTests::towerStatsValidation);
        register(event, environment, "tower_upgrade", DungeonDefendersGameTests::towerUpgrade);
        // Héros Alchimiste et ses tours (doc/02-gameplay.md).
        register(event, environment, "hero_rosters", DungeonDefendersGameTests::heroRosters);
        register(event, environment, "alchemist_support_towers", DungeonDefendersGameTests::alchemistSupportTowers);
        register(event, environment, "alchemist_damage_towers", DungeonDefendersGameTests::alchemistDamageTowers, 80);
        register(event, environment, "engineer_towers", DungeonDefendersGameTests::engineerTowers);
        // Armes de héros (doc/02-gameplay.md).
        register(event, environment, "hero_weapons", DungeonDefendersGameTests::heroWeapons);
        register(event, environment, "hero_stat_points", DungeonDefendersGameTests::heroStatPoints);
        register(event, environment, "experience_curve", DungeonDefendersGameTests::experienceCurve);
        register(event, environment, "tower_blocks_no_occlusion", DungeonDefendersGameTests::towerBlocksNoOcclusion);
        // Eau de map : un vrai fluide qui remplace les blocs de décor « eau ».
        register(event, environment, "map_structures_no_dropped_items", DungeonDefendersGameTests::mapStructuresNoDroppedItems);
        register(event, environment, "decor_liquids_harmless", DungeonDefendersGameTests::decorLiquidsHarmless);
        register(event, environment, "places_content", DungeonDefendersGameTests::placesContent);
        register(event, environment, "map_editor_rules", DungeonDefendersGameTests::mapEditorRules);
        register(event, environment, "map_water_flows", DungeonDefendersGameTests::mapWaterFlows, 100);
        register(event, environment, "map_water_replaces_decor", DungeonDefendersGameTests::mapWaterReplacesDecor);
        register(event, environment, "map_save_capture", DungeonDefendersGameTests::mapSaveCapture);
        register(event, environment, "map_share_import", DungeonDefendersGameTests::mapShareImport);
        register(event, environment, "ambreval_freeze_and_extra_enemies", DungeonDefendersGameTests::ambrevalFreezeAndExtraEnemies);
        // Butin et inventaire de la Forge (doc/02-gameplay.md).
        register(event, environment, "loot_generation", DungeonDefendersGameTests::lootGeneration);
        register(event, environment, "loot_equipment", DungeonDefendersGameTests::lootEquipment);
        // Réglages globaux en data-driven (doc/data-driven/equilibrage.md).
        register(event, environment, "balance_shipped_values", DungeonDefendersGameTests::balanceShippedValues);
        register(event, environment, "balance_validation", DungeonDefendersGameTests::balanceValidation);
        // Monstres, objets et blocs de l'Atelier (doc/ATELIER.md), dans leur PROPRE environnement : un environnement =
        // un lot, et les lots passent l'un après l'autre. Les tests d'un même lot tournent côte à côte, et ceux qui
        // visent « le monstre le plus proche » (tours, armes) pourraient sinon viser un monstre d'ici. Le test des
        // monstres dure plus longtemps, pour laisser l'animation d'attaque arriver à son impact.
        Holder<TestEnvironmentDefinition<?>> atelier =
                event.registerEnvironment(Identifier.fromNamespaceAndPath(DungeonDefendersMod.MODID, "atelier"));
        Identifier atelierId = Identifier.fromNamespaceAndPath(DungeonDefendersMod.MODID, "atelier_monsters");
        event.registerTest(atelierId, ModGameTestInstance.create(atelierId, DungeonDefendersGameTests::atelierMonsters,
                new TestData<>(atelier, EMPTY_STRUCTURE, ATELIER_MAX_TICKS, 0, true)));
        register(event, atelier, "atelier_items_and_blocks", DungeonDefendersGameTests::atelierItemsAndBlocks);
        register(event, atelier, "atelier_creative_tabs", DungeonDefendersGameTests::atelierCreativeTabs);

        // Les maps de l'Atelier jouées pour de vrai : chacune est la structure de son test, et chacune dans son propre
        // environnement (donc son propre lot) : les monstres visent LE cristal du monde (CRYSTAL_POS), deux maps côte à
        // côte se le disputeraient.
        for (Identifier structure : playableMaps().toList()) {
            String map = structure.getPath().substring("map/".length());
            Holder<TestEnvironmentDefinition<?>> alone =
                    event.registerEnvironment(Identifier.fromNamespaceAndPath(DungeonDefendersMod.MODID, "map_" + map));
            Identifier testId = Identifier.fromNamespaceAndPath(DungeonDefendersMod.MODID, "map_paths_" + map);
            event.registerTest(testId, ModGameTestInstance.create(testId, DungeonDefendersGameTests::mapPaths,
                    new TestData<>(alone, structure,
                            MAP_PATHS_MAX_TICKS, 0, true)));
        }
    }

    /** Ce que le pathfinding du monstre trouve vers le cristal, pour comprendre où il bloque. */
    /**
     * Les cases autour d'un monstre resté en route, pour comprendre pourquoi : une grille par niveau (du haut vers le bas),
     * . air, # bloc plein, S escalier ou dalle, F barrière, o autre forme avec collision, ~ sans collision, X le monstre.
     * Les x et z du jeu sont lus tels quels, x vers la droite et z vers le bas du texte.
     */
    private static String surroundings(GameTestHelper helper, net.minecraft.world.entity.Mob mob) {
        ServerLevel level = helper.getLevel();
        BlockPos center = mob.blockPosition();
        StringBuilder out = new StringBuilder();
        // Peut-il atteindre la case voisine plus bas, ou de plain-pied, dans chaque direction ? (pourquoi il s'arrête)
        out.append(" | voisines :");
        for (net.minecraft.core.Direction direction : net.minecraft.core.Direction.Plane.HORIZONTAL) {
            for (int dy : new int[] {-1, 0}) {
                var path = mob.getNavigation().createPath(center.relative(direction).above(dy), 0);
                out.append(' ').append(direction.getName().charAt(0)).append(dy == 0 ? "=" : "v")
                        .append(path == null ? "x" : path.canReach() ? "o" : "p");
            }
        }
        for (int dy = 3; dy >= -2; dy--) {
            out.append(" | y").append(helper.relativePos(center.above(dy)).getY()).append(":");
            for (int dz = -3; dz <= 3; dz++) {
                out.append(' ');
                for (int dx = -3; dx <= 3; dx++) {
                    BlockPos at = center.offset(dx, dy, dz);
                    BlockState state = level.getBlockState(at);
                    char c;
                    if (dx == 0 && dy == 0 && dz == 0) {
                        c = 'X';
                    } else if (state.isAir()) {
                        c = '.';
                    } else if (state.getBlock() instanceof net.minecraft.world.level.block.StairBlock
                            || state.getBlock() instanceof net.minecraft.world.level.block.SlabBlock) {
                        c = 'S';
                    } else if (state.is(net.minecraft.tags.BlockTags.FENCES)) {
                        c = 'F';
                    } else if (state.getCollisionShape(level, at).isEmpty()) {
                        c = '~';
                    } else if (state.isCollisionShapeFullBlock(level, at)) {
                        c = '#';
                    } else {
                        c = 'o';
                    }
                    out.append(c);
                }
            }
        }
        return out.toString();
    }

    private static String pathSummary(GameTestHelper helper, net.minecraft.world.entity.Mob mob, BlockPos crystal) {
        var path = mob.getNavigation().createPath(crystal, 1);
        if (path == null) {
            return "aucun chemin";
        }
        StringBuilder nodes = new StringBuilder();
        for (int i = 0; i < path.getNodeCount(); i++) {
            var node = path.getNode(i);
            nodes.append(i == 0 ? "" : " ").append(helper.relativePos(node.asBlockPos()).toShortString().replace(" ", ""))
                    .append(node.type == net.minecraft.world.level.pathfinder.PathType.WALKABLE ? "" : ":" + node.type);
        }
        return (path.canReach() ? "chemin complet" : "chemin partiel") + " [" + nodes + "]";
    }

    /**
     * Un onglet créatif par série de blocs de l'Atelier (taverne, puits…) : chaque bloc dans le sien, les décors dd_* avec
     * la taverne, et plus aucun bloc de l'Atelier dans l'onglet « Dungeon Defenders ».
     */
    static void atelierCreativeTabs(GameTestHelper helper) {
        var parameters = new net.minecraft.world.item.CreativeModeTab.ItemDisplayParameters(
                helper.getLevel().enabledFeatures(), true, helper.getLevel().registryAccess());
        var principal = DungeonDefendersMod.DUNGEON_DEFENDERS_TAB.get();
        principal.buildContents(parameters);
        for (String id : com.github.c0c0tier.dungeon_defenders.atelier.Atelier.blocs().keySet()) {
            String serie = id.startsWith("dd_") ? "taverne" : id.substring(0, id.indexOf('_'));
            var onglet = com.github.c0c0tier.dungeon_defenders.atelier.AtelierObjets.onglet(serie);
            helper.assertTrue(onglet.isPresent(), "Pas d'onglet pour la série " + serie);
            onglet.get().buildContents(parameters);
            var item = BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath(DungeonDefendersMod.MODID, id));
            helper.assertTrue(onglet.get().getDisplayItems().stream().anyMatch(stack -> stack.is(item)), id + " absent de l'onglet " + serie);
            helper.assertTrue(principal.getDisplayItems().stream().noneMatch(stack -> stack.is(item)), id + " encore dans l'onglet Dungeon Defenders");
        }
        // L'onglet « Monstres » : un œuf par ennemi data-driven, dans l'ordre, chacun avec l'apparence de son icône.
        var monstres = DungeonDefendersMod.MONSTERS_TAB.get();
        monstres.buildContents(parameters);
        var ids = monstres.getDisplayItems().stream()
                .map(stack -> stack.get(com.github.c0c0tier.dungeon_defenders.init.ModDataComponents.ENEMY.get()))
                .filter(java.util.Objects::nonNull)
                .toList();
        // Puis les œufs des monstres de l'Atelier.
        for (String id : com.github.c0c0tier.dungeon_defenders.atelier.AtelierEntities.types().keySet()) {
            var egg = BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath(DungeonDefendersMod.MODID, id + "_spawn_egg"));
            helper.assertTrue(monstres.getDisplayItems().stream().anyMatch(stack -> stack.is(egg)), id + "_spawn_egg absent de l'onglet Monstres");
        }
        helper.assertValueEqual(ids, com.github.c0c0tier.dungeon_defenders.init.EnemyRegistry.sortedIds(), "ennemis de l'onglet Monstres");
        var brute = monstres.getDisplayItems().stream()
                .filter(stack -> Identifier.fromNamespaceAndPath(DungeonDefendersMod.MODID, "brute")
                        .equals(stack.get(com.github.c0c0tier.dungeon_defenders.init.ModDataComponents.ENEMY.get())))
                .findFirst().orElseThrow();
        helper.assertValueEqual(brute.get(net.minecraft.core.component.DataComponents.ITEM_MODEL),
                Identifier.fromNamespaceAndPath(DungeonDefendersMod.MODID, "ogre_spawn_egg"), "apparence de l'œuf de brute (celui de l'ogre)");
        helper.succeed();
    }

    /**
     * L'œuf de la brute fait apparaître une brute (marquée, avec ses stats), pas un zombie : les deux sont des
     * {@code minecraft:zombie}, c'est ce que l'œuf vanilla ne sait pas distinguer.
     */
    static void enemyEggSpawnsExactEnemy(GameTestHelper helper) {
        Identifier bruteId = Identifier.fromNamespaceAndPath(DungeonDefendersMod.MODID, "brute");
        var definition = com.github.c0c0tier.dungeon_defenders.init.EnemyRegistry.byId(bruteId);
        helper.assertTrue(definition != null, "Pas d'ennemi brute");
        var stack = com.github.c0c0tier.dungeon_defenders.item.EnemyEggItem.of(bruteId, definition.icon());
        BlockPos floor = helper.absolutePos(new BlockPos(1, 0, 1));
        var hit = new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(floor),
                net.minecraft.core.Direction.UP, floor, false);
        var result = stack.getItem().useOn(new net.minecraft.world.item.context.UseOnContext(helper.getLevel(), null,
                net.minecraft.world.InteractionHand.MAIN_HAND, stack, hit));
        helper.assertTrue(result.consumesAction(), "L'œuf n'a rien fait apparaître : " + result);
        var spawned = helper.getLevel().getEntities((net.minecraft.world.entity.Entity) null,
                new net.minecraft.world.phys.AABB(floor.above()).inflate(1), entity -> entity instanceof net.minecraft.world.entity.monster.Monster);
        helper.assertValueEqual(spawned.size(), 1, "monstres apparus");
        var mob = (net.minecraft.world.entity.LivingEntity) spawned.getFirst();
        helper.assertValueEqual(mob.getData(com.github.c0c0tier.dungeon_defenders.init.ModAttachments.ENEMY_ID), bruteId.toString(), "ennemi apparu");
        definition.maxHealth().ifPresent(hp -> helper.assertValueEqual(mob.getMaxHealth(), hp.floatValue(), "PV max de la brute"));
        mob.discard();
        helper.succeed();
    }

    /**
     * Les capacités des monstres de l'Atelier (Capacites) : l'archer joue son tir et lance sa flèche à l'impact ; le kobold
     * explose sur sa cible, blesse aussi la tour voisine, puis meurt.
     */
    static void atelierCapacities(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        var archerType = com.github.c0c0tier.dungeon_defenders.atelier.AtelierEntities.types().get("dark_elf_archer");
        var koboldType = com.github.c0c0tier.dungeon_defenders.atelier.AtelierEntities.types().get("kobold");
        helper.assertTrue(archerType != null && koboldType != null, "archer et kobold chargés");
        var archer = helper.spawnWithNoFreeWill(archerType.get(), new BlockPos(1, 1, 1));
        AtomicInteger shots = new AtomicInteger();
        AtomicInteger arrows = new AtomicInteger();
        // La flèche part juste avant les dégâts (AtelierMonster#beginShot) : on la compte à ce moment-là.
        helper.assertTrue(archer.beginShot(Vec3.atCenterOf(helper.absolutePos(new BlockPos(1, 2, 6))), () -> {
            shots.incrementAndGet();
            arrows.set(level.getEntitiesOfClass(com.github.c0c0tier.dungeon_defenders.atelier.AtelierProjectile.class,
                    archer.getBoundingBox().inflate(4)).size());
        }), "l'archer tire");
        helper.assertTrue(archer.firesOwnProjectile(), "l'archer lance sa propre flèche");
        // Son tir part de la pointe de sa flèche (locator arrow_tip), pas de ses yeux.
        var tir = com.github.c0c0tier.dungeon_defenders.atelier.Atelier.capacites("dark_elf_archer").tir();
        helper.assertTrue(tir.isPresent() && tir.get().depart().isPresent(), "le tir de l'archer nomme son locator de départ");
        Vec3 depart = archer.departTir(tir.get()).orElse(null);
        helper.assertTrue(depart != null, "locator de départ de l'archer posé");
        double horizontal = Math.hypot(depart.x - archer.getX(), depart.z - archer.getZ());
        helper.assertTrue(horizontal > 0.3D && horizontal < 3.0D && depart.y > archer.getY() + 0.3D
                && depart.y < archer.getY() + archer.getBbHeight() + 0.5D, "départ du tir près de l'archer : " + depart
                + " (archer en " + archer.position() + ")");

        BlockPos spikePos = new BlockPos(4, 1, 1);
        BlockPos otherPos = new BlockPos(5, 1, 1);
        // Des barricades de fer : pas de dégâts ni de recul au contact, qui tueraient ou pousseraient le kobold.
        helper.setBlock(spikePos, ModBlocks.IRON_BARRICADE.get());
        helper.setBlock(otherPos, ModBlocks.IRON_BARRICADE.get());
        AbstractTowerBlockEntity other = helper.getBlockEntity(otherPos, AbstractTowerBlockEntity.class);
        int before = other.getMaxHealth();
        // Un sol sous lui : la structure du test est vide, il tomberait hors de portée de l'explosion.
        helper.setBlock(new BlockPos(4, 0, 2), net.minecraft.world.level.block.Blocks.STONE);
        var kobold = helper.spawnWithNoFreeWill(koboldType.get(), new BlockPos(4, 1, 2));
        AtomicInteger hits = new AtomicInteger();
        helper.assertTrue(kobold.beginAttack(hits::incrementAndGet), "le kobold lance son explosion");

        helper.succeedWhen(() -> {
            helper.assertValueEqual(shots.get(), 1, "tir de l'archer tombé");
            helper.assertValueEqual(arrows.get(), 1, "flèche de l'archer lancée");
            helper.assertValueEqual(hits.get(), 1, "coup du kobold sur sa cible (kobold "
                    + (kobold.isRemoved() ? "retiré : " + kobold.getRemovalReason() : kobold.isAlive() ? "vivant" : "mort")
                    + ", dernier coup : " + (kobold.getLastDamageSource() == null ? "aucun" : kobold.getLastDamageSource().getMsgId())
                    + ", en " + kobold.position() + ")");
            helper.assertTrue(other.getHealth() < before, "la tour voisine est touchée par l'explosion (PV " + other.getHealth() + "/" + before
                    + ", kobold en " + kobold.position() + ", tour en " + other.getBlockPos() + ")");
            helper.assertTrue(!kobold.isAlive(), "le kobold meurt dans son explosion");
            archer.discard();
        });
    }

    /**
     * Les tours animées de l'Atelier : les 24 sont chargées ; la tourelle à harpon tire son harpon (le projectile de sa
     * fiche, à la place de la flèche provisoire) et vise sa cible ; à 0 PV, elle joue destroy et disparaît à la fin.
     */
    static void atelierTowers(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        for (com.github.c0c0tier.dungeon_defenders.init.TowerDefinition tower : com.github.c0c0tier.dungeon_defenders.init.TowerDefinition.values()) {
            helper.assertTrue(com.github.c0c0tier.dungeon_defenders.atelier.Atelier.tour(tower.id()).isPresent(),
                    tower.id() + " : modèle animé chargé");
        }
        BlockPos turretPos = new BlockPos(2, 1, 2);
        helper.setBlock(turretPos, ModBlocks.HARPOON_TURRET.get().defaultBlockState()
                .setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING,
                        net.minecraft.core.Direction.SOUTH));
        AbstractTurretBlockEntity turret = helper.getBlockEntity(turretPos, AbstractTurretBlockEntity.class);
        Zombie target = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(2, 1, 5));
        AbstractTurretBlockEntity.serverTick(level, turret.getBlockPos(), turret.getBlockState(), turret);
        helper.assertValueEqual(turret.aimTarget(), target.getId(), "la tourelle vise sa cible");
        // Le harpon part du locator « bouche » (avant de la tête, à 17,5 px) : la tourelle regarde au sud, sa cible aussi.
        Vec3 bouche = turret.muzzle(target);
        Vec3 centre = Vec3.atBottomCenterOf(turret.getBlockPos());
        helper.assertTrue(Math.abs(bouche.x - centre.x) < 0.2D && bouche.z - centre.z > 0.3D && bouche.z - centre.z < 1.0D
                && bouche.y - centre.y > 0.9D && bouche.y - centre.y < 1.3D, "bouche de la tourelle devant sa tête : " + bouche
                + " (bloc en " + centre + ")");
        // Autour de la bouche seulement : un projectile d'un test voisin ne doit pas compter (échec vu le 2026-12-02).
        var area = new net.minecraft.world.phys.AABB(bouche, bouche).inflate(1.5D);
        helper.assertValueEqual(level.getEntitiesOfClass(com.github.c0c0tier.dungeon_defenders.atelier.AtelierProjectile.class, area).size(), 1,
                "harpon de l'Atelier lancé");
        helper.assertTrue(level.getEntitiesOfClass(net.minecraft.world.entity.projectile.arrow.Arrow.class, area).isEmpty(),
                "pas de flèche provisoire");
        target.discard();

        turret.damage(10000);
        helper.assertTrue(turret.isDying(), "à 0 PV, la tourelle joue sa destruction");
        helper.assertBlockPresent(ModBlocks.HARPOON_TURRET.get(), turretPos);
        int ticks = turret.roleTicks("destroy");
        helper.runAfterDelay(ticks + 2, () -> {
            helper.assertBlockPresent(net.minecraft.world.level.block.Blocks.AIR, turretPos);
            helper.succeed();
        });
    }

    /**
     * Chaque tour dont la fiche de l'Atelier nomme un projectile le lance vraiment, avec son propre modèle : un tir
     * donne un AtelierProjectile du bon type, et jamais la flèche provisoire (mortier qui tire des flèches, retour du
     * 2026-12-01). Les tours sans projectile (effet, soin, piège, barricade) ne lancent rien.
     */
    static void towerProjectiles(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos towerPos = new BlockPos(2, 1, 2);
        var area = new net.minecraft.world.phys.AABB(helper.absolutePos(towerPos)).inflate(24);
        int withProjectile = 0;
        for (com.github.c0c0tier.dungeon_defenders.init.TowerDefinition tower : com.github.c0c0tier.dungeon_defenders.init.TowerDefinition.values()) {
            var fiche = com.github.c0c0tier.dungeon_defenders.atelier.Atelier.tour(tower.id());
            helper.assertTrue(fiche.isPresent(), tower.id() + " : fiche chargée");
            if (fiche.get().projectile().isEmpty()) {
                continue;
            }
            withProjectile++;
            net.minecraft.world.level.block.Block block = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getValue(
                    net.minecraft.resources.Identifier.fromNamespaceAndPath(DungeonDefendersMod.MODID, tower.id()));
            helper.setBlock(towerPos, block.defaultBlockState());
            var entity = helper.getBlockEntity(towerPos,
                    com.github.c0c0tier.dungeon_defenders.block.entity.AbstractTowerBlockEntity.class);
            Zombie target = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(2, 1, 8));
            // Les projectiles d'un test voisin peuvent traverser la zone : on compte ceux de ce tir, par différence.
            var before = new java.util.HashSet<>(level.getEntitiesOfClass(
                    com.github.c0c0tier.dungeon_defenders.atelier.AtelierProjectile.class, area));
            boolean launched = entity.animateAttack(level, target, true);
            helper.assertTrue(launched, tower.id() + " : le tir lance son projectile");
            var launchedNow = level.getEntitiesOfClass(com.github.c0c0tier.dungeon_defenders.atelier.AtelierProjectile.class, area)
                    .stream().filter(projectile -> !before.contains(projectile)).toList();
            helper.assertValueEqual(launchedNow.size(), 1, tower.id() + " : projectile de l'Atelier lancé");
            launchedNow.forEach(net.minecraft.world.entity.Entity::discard);
            target.discard();
            helper.setBlock(towerPos, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());
        }
        helper.assertTrue(withProjectile >= 7, "au moins 7 tours à projectile, trouvées : " + withProjectile);
        helper.succeed();
    }

    /**
     * Deux minutes de jeu. Une minute ne suffisait pas : la brute du long chemin de puits_b arrive en 58 s environ et
     * échouait de temps en temps à quelques blocs du cristal, sans défaut de map (2026-12-01). Les monstres vraiment
     * coincés restent repérés : ils n'arrivent jamais.
     */
    private static final int MAP_PATHS_MAX_TICKS = 6000;

    /**
     * Les chemins des monstres d'une map : à chaque spawner, un monstre de chaque sorte qu'il fait venir, avec sa vraie
     * IA. Chacun doit arriver au cristal : au contact pour le corps à corps, à portée de tir pour le tir à distance. Le
     * cristal a des PV sans fin pour le test. En cas d'échec, le message dit quels monstres sont restés en route, et où.
     */
    static void mapPaths(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        List<BlockPos> crystals = new java.util.ArrayList<>();
        java.util.Map<BlockPos, List<SpawnerBlockEntity.SpawnEntry>> spawners = new java.util.LinkedHashMap<>();
        List<BlockPos> chests = new java.util.ArrayList<>();
        helper.forEveryBlockInStructure(relative -> {
            BlockPos pos = helper.absolutePos(relative);
            BlockState state = level.getBlockState(pos);
            if (state.is(ModBlocks.ETERNIA_CRYSTAL.get())) {
                crystals.add(pos);
            } else if (state.is(ModBlocks.SPAWNER.get()) && level.getBlockEntity(pos) instanceof SpawnerBlockEntity spawner) {
                spawners.put(pos, List.copyOf(spawner.getEntries()));
            } else if (state.is(ModBlocks.MANA_CHEST.get())) {
                chests.add(pos);
            }
        });
        helper.assertValueEqual(crystals.size(), 1, "cristaux dans la map");
        helper.assertTrue(!spawners.isEmpty(), "Aucun spawner dans la map");
        BlockPos crystal = crystals.getFirst();
        // Les blocs de jeu de la map sont retirés : la structure reste posée après le test, et ses spawners, ses coffres et
        // son cristal s'inscrivent dans le monde (ACTIVE_SPAWNERS, CRYSTAL_POS…), que partagent les autres tests. Les
        // monstres n'ont besoin que de la position du cristal, donnée à la main et effacée à la fin.
        spawners.keySet().forEach(pos -> level.setBlockAndUpdate(pos, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState()));
        chests.forEach(pos -> level.setBlockAndUpdate(pos, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState()));
        level.setBlockAndUpdate(crystal, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());
        level.setData(ModAttachments.CRYSTAL_POS, crystal);
        record Walker(net.minecraft.world.entity.Mob mob, String what, double reach) {
        }
        List<Walker> walkers = new java.util.ArrayList<>();
        spawners.forEach((spawner, entries) -> {
            for (var entry : entries) {
                EnemyDefinition definition = EnemyRegistry.byId(entry.enemy());
                helper.assertTrue(definition != null, "Ennemi inconnu " + entry.enemy() + " au spawner " + spawner);
                var entity = definition.spawn(level, entry.enemy(), spawner);
                helper.assertTrue(entity instanceof net.minecraft.world.entity.Mob, "Pas de monstre pour " + entry.enemy());
                double reach = definition.behavior() instanceof EnemyBehavior.RangedCrystal ranged ? ranged.shootRange() + 1.0D : 3.0D;
                walkers.add(new Walker((net.minecraft.world.entity.Mob) entity,
                        entry.enemy().getPath() + " du spawner " + helper.relativePos(spawner).toShortString(), reach));
            }
        });
        Runnable cleanUp = () -> {
            walkers.forEach(walker -> walker.mob().discard());
            if (crystal.equals(level.getData(ModAttachments.CRYSTAL_POS))) {
                level.removeData(ModAttachments.CRYSTAL_POS);
            }
        };
        // Juste avant la limite de temps, si tout le monde n'est pas arrivé : rien ne doit rester derrière le test.
        helper.runAfterDelay(MAP_PATHS_MAX_TICKS - 2, cleanUp);
        java.util.Map<Walker, Long> arrived = new java.util.HashMap<>();
        net.minecraft.world.phys.Vec3 target = net.minecraft.world.phys.Vec3.atBottomCenterOf(crystal);
        helper.onEachTick(() -> {
            if (helper.getTick() == 2) {
                // Le chemin que voit le jeu au départ, pour comprendre un monstre qui ne bouge pas (2026-12-02).
                for (Walker walker : walkers) {
                    com.mojang.logging.LogUtils.getLogger().info("Chemin initial ({}) : {} {}", helper.relativePos(crystal).toShortString(),
                            walker.what(), pathSummary(helper, walker.mob(), crystal));
                }
            }
            for (Walker walker : walkers) {
                var mob = walker.mob();
                double horizontal = Math.hypot(mob.getX() - target.x, mob.getZ() - target.z);
                if (!arrived.containsKey(walker) && mob.isAlive() && horizontal <= walker.reach()
                        && Math.abs(mob.getY() - target.y) <= 3.0D) {
                    arrived.put(walker, helper.getTick());
                    // Arrivé : retiré tout de suite (2026-11-30). Resté autour du cristal, il prenait la place des
                    // suivants ; un monstre large arrivé en dernier restait alors à 3-4 blocs, chemin libre mais
                    // estrade encombrée (échecs intermittents d'alchimie_a et trone_b, sans défaut de map).
                    mob.discard();
                }
            }
        });
        helper.succeedWhen(() -> {
            List<String> enRoute = walkers.stream().filter(walker -> !arrived.containsKey(walker))
                    .map(walker -> walker.what() + " (à " + helper.relativePos(walker.mob().blockPosition()).toShortString()
                            + (walker.mob().isAlive() ? "" : ", retiré")
                            + String.format(java.util.Locale.ROOT, ", x %.2f z %.2f, largeur %.2f",
                                    walker.mob().getX() - helper.absolutePos(BlockPos.ZERO).getX(),
                                    walker.mob().getZ() - helper.absolutePos(BlockPos.ZERO).getZ(), walker.mob().getBbWidth()) + ", " + pathSummary(helper, walker.mob(), crystal) + surroundings(helper, walker.mob()) + ")")
                    .toList();
            if (!enRoute.isEmpty()) {
                throw helper.assertionException(net.minecraft.network.chat.Component.literal("Pas arrivés au cristal ("
                        + helper.relativePos(crystal).toShortString() + ") : " + String.join(", ", enRoute)));
            }
            com.mojang.logging.LogUtils.getLogger().info("Chemins de la map (cristal en {}) : {}",
                    helper.relativePos(crystal).toShortString(), walkers.stream()
                    .map(walker -> walker.what() + " en " + arrived.get(walker) / 20.0D + " s").toList());
            cleanUp.run();
        });
    }

    private static final int ATELIER_MAX_TICKS = 200;

    private static void register(RegisterGameTestsEvent event, Holder<TestEnvironmentDefinition<?>> environment,
                                 String name, Consumer<GameTestHelper> test) {
        register(event, environment, name, test, MAX_TICKS);
    }

    /** Pour un test qui attend plus que {@code MAX_TICKS} (une animation, une invocation chaque seconde). */
    private static void register(RegisterGameTestsEvent event, Holder<TestEnvironmentDefinition<?>> environment,
                                 String name, Consumer<GameTestHelper> test, int maxTicks) {
        Identifier id = Identifier.fromNamespaceAndPath(DungeonDefendersMod.MODID, name);
        event.registerTest(id, ModGameTestInstance.create(id, test, new TestData<>(environment, EMPTY_STRUCTURE, maxTicks, 0, true)));
    }

    /**
     * Le Cristal d'Eternia démarre à Config.DEFAULT_HEALTH PV, les encaisse correctement, et le
     * bloc disparaît une fois ses PV à 0 (voir EterniaCrystalBlockEntity#setCrystalHealth).
     */
    static void eterniaCrystalDamage(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, ModBlocks.ETERNIA_CRYSTAL.get());

        EterniaCrystalBlockEntity crystal = helper.getBlockEntity(pos, EterniaCrystalBlockEntity.class);
        int defaultHealth = Config.DEFAULT_HEALTH.get();
        helper.assertValueEqual(crystal.getCrystalHealth(), defaultHealth, "PV de départ du cristal");

        crystal.damage(10);
        helper.assertValueEqual(crystal.getCrystalHealth(), defaultHealth - 10, "PV du cristal après 10 dégâts");

        // À 0 PV, le cristal joue sa destruction (modèle animé dd_cristal_v2, depuis le 2026-11-28) : il reste là pendant
        // l'animation, ne prend plus de dégâts, puis disparaît.
        crystal.damage(defaultHealth);
        helper.assertTrue(crystal.isDying(), "Le cristal à 0 PV devrait jouer sa destruction");
        helper.assertTrue(crystal.animations().dernierRole() != null && crystal.animations().dernierRole().equals("death"),
                "Le cristal à 0 PV devrait jouer death");
        helper.assertBlockPresent(ModBlocks.ETERNIA_CRYSTAL.get(), pos);
        crystal.damage(10);
        helper.assertValueEqual(crystal.getCrystalHealth(), 0, "PV du cristal pendant sa destruction");
        // Marqueur impact de death à 0,4 s, animation de 1,6 s : l'explosion au tick 8, le bloc retiré au tick 31.
        helper.assertValueEqual(EterniaCrystalBlockEntity.impactTick(), 8, "tick de l'explosion");
        helper.assertValueEqual(EterniaCrystalBlockEntity.removalTick(), 31, "tick du retrait du cristal");
        helper.runAfterDelay(EterniaCrystalBlockEntity.removalTick() - 5,
                () -> helper.assertBlockPresent(ModBlocks.ETERNIA_CRYSTAL.get(), pos));
        helper.runAfterDelay(EterniaCrystalBlockEntity.removalTick() + 5, () -> {
            helper.assertBlockNotPresent(ModBlocks.ETERNIA_CRYSTAL.get(), pos);
            helper.succeed();
        });
    }

    // Les blocs animés de l'Atelier (prompt v2.3, format de doc/DEMANDE_ATELIER_BLOCS_ANIMES.md) : les trois fiches sont
    // chargées avec leurs rôles, l'instant d'impact de death est lu côté serveur, et le décor dd_* comme les blocs du jeu
    // qui prennent son modèle ont un block entity animé, dessiné par GeckoLib (forme de rendu invisible).
    static void animatedBlocks(GameTestHelper helper) {
        Map<String, List<String>> roles = Map.of(
                "dd_forge_v2", List.of("idle", "open", "opened", "close"),
                "dd_dummy", List.of("idle", "hurt", "hurt_heavy"),
                "dd_cristal_v2", List.of("idle", "death"));
        roles.forEach((id, attendus) -> {
            var anime = com.github.c0c0tier.dungeon_defenders.atelier.Atelier.anime(id);
            helper.assertTrue(anime.isPresent(), "Modèle animé non chargé : " + id);
            helper.assertTrue(anime.get().rolesAnimation().keySet().containsAll(attendus), id + " : rôles " + anime.get().rolesAnimation());
            helper.assertTrue(com.github.c0c0tier.dungeon_defenders.atelier.Atelier.aUnGlowmask(anime.get().texture()),
                    id + " : glowmask non trouvé");
        });
        var death = com.github.c0c0tier.dungeon_defenders.atelier.Atelier.impactBloc("dd_cristal_v2", "death");
        helper.assertTrue(death.marqueur() && Math.abs(death.secondes() - 0.4F) < 1e-3F && Math.abs(death.longueur() - 1.6F) < 1e-3F,
                "Impact de death : " + death);
        BlockPos pos = new BlockPos(1, 1, 1);
        List<Block> blocks = List.of(
                BuiltInRegistries.BLOCK.getValue(Identifier.fromNamespaceAndPath(DungeonDefendersMod.MODID, "dd_forge_v2")),
                BuiltInRegistries.BLOCK.getValue(Identifier.fromNamespaceAndPath(DungeonDefendersMod.MODID, "dd_dummy")),
                BuiltInRegistries.BLOCK.getValue(Identifier.fromNamespaceAndPath(DungeonDefendersMod.MODID, "dd_cristal_v2")),
                ModBlocks.FORGE.get(), ModBlocks.TRAINING_DUMMY.get(), ModBlocks.TAVERN_CRYSTAL.get(), ModBlocks.ETERNIA_CRYSTAL.get());
        for (Block block : blocks) {
            helper.setBlock(pos, block);
            helper.assertTrue(helper.getLevel().getBlockEntity(helper.absolutePos(pos))
                    instanceof com.github.c0c0tier.dungeon_defenders.atelier.BlocAnimable, block + " : pas de block entity animé");
            helper.assertTrue(helper.getBlockState(pos).getRenderShape() == net.minecraft.world.level.block.RenderShape.INVISIBLE,
                    block + " : devrait être dessiné par GeckoLib");
        }
        helper.succeed();
    }

    // La Forge s'ouvre au premier joueur qui ouvre son écran et se referme quand le dernier le ferme (ForgeViewers).
    static void forgeOpenClose(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, ModBlocks.FORGE.get());
        var forge = helper.getBlockEntity(pos, com.github.c0c0tier.dungeon_defenders.block.entity.ForgeBlockEntity.class);
        BlockPos absolute = helper.absolutePos(pos);
        java.util.UUID a = java.util.UUID.randomUUID();
        java.util.UUID b = java.util.UUID.randomUUID();
        var server = helper.getLevel().getServer();
        com.github.c0c0tier.dungeon_defenders.block.ForgeViewers.open(a, helper.getLevel(), absolute);
        helper.assertTrue(forge.animations().ouvert() && "open".equals(forge.animations().dernierRole()), "Forge ouverte par le premier joueur");
        com.github.c0c0tier.dungeon_defenders.block.ForgeViewers.open(b, helper.getLevel(), absolute);
        helper.assertValueEqual(com.github.c0c0tier.dungeon_defenders.block.ForgeViewers.viewers(helper.getLevel(), absolute), 2L, "joueurs devant la forge");
        com.github.c0c0tier.dungeon_defenders.block.ForgeViewers.close(a, server);
        helper.assertTrue(forge.animations().ouvert(), "La forge reste ouverte tant qu'un joueur s'en sert");
        com.github.c0c0tier.dungeon_defenders.block.ForgeViewers.close(b, server);
        helper.assertTrue(!forge.animations().ouvert() && "close".equals(forge.animations().dernierRole()), "Forge refermée par le dernier joueur");
        helper.succeed();
    }

    // Le mannequin joue hurt quand son entité encaisse un coup, hurt_heavy à partir de 8 dégâts.
    static void trainingDummyHurt(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 2, 1);
        helper.setBlock(pos, ModBlocks.TRAINING_DUMMY.get());
        var block = helper.getBlockEntity(pos, TrainingDummyBlockEntity.class);
        block.onHit(3.0F);
        helper.assertValueEqual(block.animations().dernierRole(), "hurt", "petit coup");
        // Par l'entité elle-même, une fois invoquée par le bloc (un contrôle par seconde).
        helper.runAfterDelay(25, () -> {
            var dummies = helper.getLevel().getEntitiesOfClass(TrainingDummyEntity.class, new AABB(helper.absolutePos(pos)).inflate(1.5D));
            helper.assertTrue(dummies.size() == 1, "Un mannequin devrait être invoqué : " + dummies.size());
            dummies.getFirst().hurtServer(helper.getLevel(), helper.getLevel().damageSources().generic(), 10.0F);
            helper.assertValueEqual(block.animations().dernierRole(), "hurt_heavy", "gros coup sur l'entité");
            helper.succeed();
        });
    }

    /**
     * enterCombat()/enterBuild() (PhaseTransitions) mettent bien à jour GAME_PHASE, et
     * enterBuild() remet WAVE_ENEMIES_KILLED à 0 — la régression corrigée le 2026-08-23 (voir
     * 05-etat-et-problemes-connus.md, "Corrections trouvées lors des tests en jeu").
     */
    static void phaseTransitions(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();

        PhaseTransitions.enterCombat(level);
        helper.assertValueEqual(level.getData(ModAttachments.GAME_PHASE), GamePhase.COMBAT.ordinal(), "phase après enterCombat");

        level.setData(ModAttachments.WAVE_ENEMIES_KILLED, 7);

        PhaseTransitions.enterBuild(level);
        helper.assertValueEqual(level.getData(ModAttachments.GAME_PHASE), GamePhase.BUILD.ordinal(), "phase après enterBuild");
        helper.assertValueEqual(level.getData(ModAttachments.WAVE_ENEMIES_KILLED), 0, "compteur de tués après enterBuild");

        helper.succeed();
    }

    /**
     * Lecture compatible de l'ancien format des spawners (doc/data-driven/ennemis.md, §5) :
     * nombre -> identifiant via la table figée, avec marqueur de conversion ; identifiant lu tel
     * quel ; ordinal hors table -> legacy_unknown_N ; réécriture toujours en chaîne.
     */
    static void enemyLegacyFormat(GameTestHelper helper) {
        SpawnerBlockEntity.SpawnEntry zombie = parseEntry(helper, IntTag.valueOf(0));
        helper.assertValueEqual(zombie.enemy(), LegacyEnemyIds.ZOMBIE, "ancien 0");
        helper.assertValueEqual(zombie.convertedFromOrdinal(), OptionalInt.of(0), "0 marqué converti");

        SpawnerBlockEntity.SpawnEntry skeleton = parseEntry(helper, IntTag.valueOf(1));
        helper.assertValueEqual(skeleton.enemy(), LegacyEnemyIds.SKELETON, "ancien 1");

        SpawnerBlockEntity.SpawnEntry modern = parseEntry(helper, StringTag.valueOf("dungeon_defenders:skeleton"));
        helper.assertValueEqual(modern.enemy(), LegacyEnemyIds.SKELETON, "nouveau format");
        helper.assertValueEqual(modern.convertedFromOrdinal(), OptionalInt.empty(), "nouveau format non marqué");

        SpawnerBlockEntity.SpawnEntry unknown = parseEntry(helper, IntTag.valueOf(7));
        helper.assertValueEqual(unknown.enemy().toString(), "dungeon_defenders:legacy_unknown_7", "ordinal hors table");

        Tag written = SpawnerBlockEntity.SpawnEntry.CODEC.encodeStart(NbtOps.INSTANCE, zombie).getOrThrow();
        helper.assertTrue(written instanceof CompoundTag compound && compound.get("Enemy") instanceof StringTag,
                "réécriture toujours au nouveau format (chaîne)");
        helper.succeed();
    }

    /**
     * Les deux JSON livrés reprennent exactement les valeurs d'avant la migration (contrainte
     * "aucune valeur de gameplay ne change") : XP 10/15, mêlée pour le zombie, tir 3 dégâts /
     * 20 ticks / 10 blocs pour le squelette. Depuis le 2026-11-28, ce sont des monstres de l'Atelier
     * (le gobelin et l'archer elfe noir), avec les mêmes valeurs.
     */
    static void enemyShippedValues(GameTestHelper helper) {
        EnemyDefinition zombie = EnemyRegistry.byId(LegacyEnemyIds.ZOMBIE);
        EnemyDefinition skeleton = EnemyRegistry.byId(LegacyEnemyIds.SKELETON);
        helper.assertTrue(zombie != null && skeleton != null, "les deux JSON livrés sont chargés");

        helper.assertValueEqual(BuiltInRegistries.ENTITY_TYPE.getKey(zombie.entityType()),
                Identifier.fromNamespaceAndPath(DungeonDefendersMod.MODID, "gobelin"), "type du zombie");
        helper.assertValueEqual(zombie.xpValue(), 10, "XP du zombie");
        helper.assertValueEqual(zombie.behavior(), EnemyBehavior.MeleePriority.INSTANCE, "IA du zombie");

        helper.assertValueEqual(BuiltInRegistries.ENTITY_TYPE.getKey(skeleton.entityType()),
                Identifier.fromNamespaceAndPath(DungeonDefendersMod.MODID, "dark_elf_archer"), "type du squelette");
        helper.assertValueEqual(skeleton.xpValue(), 15, "XP du squelette");
        helper.assertValueEqual(skeleton.behavior(), new EnemyBehavior.RangedCrystal(3, 20, 10.0D), "IA du squelette");

        helper.assertValueEqual(EnemyRegistry.xpValueFor(EntityType.DROWNED), EnemyRegistry.DEFAULT_XP_VALUE, "XP d'un monstre sans JSON");
        helper.succeed();
    }

    /**
     * Un ennemi inconnu est exclu du total de vague : sinon la vague attendrait des monstres qui
     * ne viendront jamais (le symptôme corrigé le 2026-09-12).
     */
    static void enemyUnknownExcludedFromWave(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, ModBlocks.SPAWNER.get());
        SpawnerBlockEntity spawner = helper.getBlockEntity(pos, SpawnerBlockEntity.class);

        level.setData(ModAttachments.CURRENT_WAVE, 1);
        spawner.applyConfig(20, 0, 1, 1, 1, List.of(
                new SpawnerBlockEntity.SpawnEntry(LegacyEnemyIds.ZOMBIE, 4),
                new SpawnerBlockEntity.SpawnEntry(Identifier.fromNamespaceAndPath("pack_absent", "goblin"), 6)));

        PhaseTransitions.recomputeWaveEnemiesTotal(level);
        int expected = Math.max(1, (int) Math.round(4 * DifficultyScaling.getMultiplier(level)));
        helper.assertValueEqual(level.getData(ModAttachments.WAVE_ENEMIES_TOTAL), expected, "total sans l'ennemi inconnu");
        helper.succeed();
    }

    /**
     * Périodicité d'un spawner : « une vague sur N » à partir de sa première vague, dans sa
     * plage. Un pas de 1 (ou absent d'une ancienne map) redonne le comportement d'avant.
     */
    static void spawnerWaveStep(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, ModBlocks.SPAWNER.get());
        SpawnerBlockEntity spawner = helper.getBlockEntity(pos, SpawnerBlockEntity.class);

        // Vague de boss toutes les 4 vagues, de la 4 à la 12.
        spawner.applyConfig(20, 0, 4, 12, 4, List.of(new SpawnerBlockEntity.SpawnEntry(LegacyEnemyIds.ZOMBIE, 1)));
        for (int wave = 1; wave <= 14; wave++) {
            boolean expected = wave == 4 || wave == 8 || wave == 12;
            helper.assertValueEqual(spawner.isActiveOnWave(wave), expected, "vague " + wave + " avec un pas de 4");
        }

        // Pas de 1 : toute la plage, rien en dehors. Un pas nul ou négatif est ramené à 1.
        spawner.applyConfig(20, 0, 2, 5, 0, List.of(new SpawnerBlockEntity.SpawnEntry(LegacyEnemyIds.ZOMBIE, 1)));
        helper.assertValueEqual(spawner.getWaveStep(), 1, "pas ramené à 1");
        for (int wave = 1; wave <= 6; wave++) {
            helper.assertValueEqual(spawner.isActiveOnWave(wave), wave >= 2 && wave <= 5, "vague " + wave + " avec un pas de 1");
        }
        helper.succeed();
    }

    /**
     * Rangement des aperçus de map côté serveur : une image valide fait l'aller-retour, tout le
     * reste est refusé (mauvaise signature, trop lourde, identifiant qui n'est pas une map ou
     * qui sortirait du dossier des aperçus).
     */
    static void mapPreviewStorage(GameTestHelper helper) {
        net.minecraft.server.MinecraftServer server = helper.getLevel().getServer();
        byte[] png = new byte[64];
        byte[] signature = {(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A};
        System.arraycopy(signature, 0, png, 0, signature.length);

        Identifier map = Identifier.fromNamespaceAndPath("gametest_pack", "map/apercu_de_test");
        helper.assertTrue(MapPreviews.load(server, map).isEmpty(), "aucun aperçu avant l'enregistrement");
        helper.assertTrue(MapPreviews.save(server, map, png), "image valide acceptée");
        helper.assertTrue(java.util.Arrays.equals(MapPreviews.load(server, map).orElse(null), png), "aller-retour identique");
        try {
            java.nio.file.Files.deleteIfExists(MapPreviews.file(server, map).orElseThrow());
        } catch (java.io.IOException e) {
            throw new IllegalStateException(e);
        }

        helper.assertFalse(MapPreviews.save(server, map, new byte[64]), "signature PNG absente");
        byte[] tooLarge = new byte[MapPreviews.MAX_BYTES + 1];
        System.arraycopy(signature, 0, tooLarge, 0, signature.length);
        helper.assertFalse(MapPreviews.save(server, map, tooLarge), "image trop lourde");
        helper.assertFalse(MapPreviews.save(server, Identifier.fromNamespaceAndPath("gametest_pack", "taverne"), png),
                "identifiant qui n'est pas une map");
        helper.assertTrue(MapPreviews.file(server, Identifier.fromNamespaceAndPath("gametest_pack", "map/../../../evasion")).isEmpty(),
                "chemin sortant du dossier des aperçus");
        helper.succeed();
    }

    /** /dd_export réécrit les spawners à l'ancien format, et seulement eux. */
    static void enemyExportConversion(GameTestHelper helper) {
        CompoundTag legacyEntry = new CompoundTag();
        legacyEntry.putInt("Enemy", 1);
        CompoundTag modernEntry = new CompoundTag();
        modernEntry.putString("Enemy", "dungeon_defenders:zombie");
        ListTag entries = new ListTag();
        entries.add(legacyEntry);
        entries.add(modernEntry);

        CompoundTag spawnerNbt = new CompoundTag();
        spawnerNbt.putString("id", "dungeon_defenders:spawner");
        spawnerNbt.put("Entries", entries);
        CompoundTag block = new CompoundTag();
        block.put("nbt", spawnerNbt);
        ListTag blocks = new ListTag();
        blocks.add(block);
        CompoundTag structure = new CompoundTag();
        structure.put("blocks", blocks);

        int converted = LegacyEnemyIds.convertStructure(structure, message -> { });
        helper.assertValueEqual(converted, 1, "une seule entrée à l'ancien format");
        helper.assertValueEqual(legacyEntry.getString("Enemy").orElse(""), "dungeon_defenders:skeleton", "1 -> squelette");
        helper.assertValueEqual(modernEntry.getString("Enemy").orElse(""), "dungeon_defenders:zombie", "nouveau format intact");
        helper.succeed();
    }

    /**
     * Les JSON de tours livrés sont chargés et reprennent exactement les valeurs par défaut
     * du code, c'est-à-dire celles d'avant la migration ("aucune valeur de gameplay ne change").
     * Vérifie aussi qu'une tour posée lit bien ses chiffres par ce chemin.
     */
    static void towerShippedValues(GameTestHelper helper) {
        for (TowerDefinition tower : TowerDefinition.values()) {
            helper.assertTrue(TowerStatsRegistry.hasLoadedFile(tower), "JSON chargé pour " + tower.id());
            helper.assertValueEqual(tower.stats(false), tower.defaultStats(), "stats de " + tower.id());
        }

        BlockPos pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, ModBlocks.SPIKE_BLOCKADE.get());
        AbstractTowerBlockEntity spike = helper.getBlockEntity(pos, AbstractTowerBlockEntity.class);
        helper.assertValueEqual(spike.getMaxHealth(), 30, "PV max du Spike Blockade");
        helper.assertValueEqual(spike.getHealth(), 30, "PV de départ du Spike Blockade");
        helper.assertValueEqual(spike.getManaCost(), 30, "coût du Spike Blockade");
        helper.succeed();
    }

    /**
     * Un JSON de tour partiel garde les valeurs par défaut des stats absentes ; une stat
     * inconnue, une stat que la tour n'utilise pas, une valeur non numérique, non entière ou
     * sous son minimum sont refusées (la tour garde alors ses valeurs par défaut).
     */
    static void towerStatsValidation(GameTestHelper helper) {
        TowerStats defaults = TowerDefinition.SPIKE_BLOCKADE.defaultStats();

        TowerStats partial = TowerStats.parse(JsonParser.parseString("{\"mana_cost\": 45}"), defaults).getOrThrow();
        helper.assertValueEqual(partial.intValue(TowerStat.MANA_COST), 45, "stat surchargée");
        helper.assertValueEqual(partial.intValue(TowerStat.MAX_HEALTH), 30, "stat absente = défaut");

        for (String invalid : List.of(
                "{\"mana_cots\": 45}",          // faute de frappe
                "{\"range\": 12}",              // stat de tourelle sur une blockade
                "{\"mana_cost\": \"cher\"}",    // pas un nombre
                "{\"max_health\": 12.5}",       // doit être entier
                "{\"max_health\": 0}",          // sous le minimum
                "[30, 30]")) {                  // pas un objet
            helper.assertTrue(TowerStats.parse(JsonParser.parseString(invalid), defaults).isError(), "refusé : " + invalid);
        }
        helper.succeed();
    }

    /**
     * Les JSON d'équilibrage livrés reprennent exactement les valeurs d'avant la migration, et
     * le multiplicateur de difficulté qui en découle est inchangé (Normal, vague 3 : x1.2).
     */
    static void balanceShippedValues(GameTestHelper helper) {
        for (BalanceValue value : BalanceValue.values()) {
            helper.assertValueEqual(GameBalance.get(value, false), value.defaultValue(), "réglage " + value.networkName());
        }
        helper.assertValueEqual(GameDifficulty.EASY.multiplier(false), 0.75D, "Facile");
        helper.assertValueEqual(GameDifficulty.NORMAL.multiplier(false), 1.0D, "Normal");
        helper.assertValueEqual(GameDifficulty.HARD.multiplier(false), 1.5D, "Difficile");

        ServerLevel level = helper.getLevel();
        int previousWave = level.getData(ModAttachments.CURRENT_WAVE);
        int previousDifficulty = level.getData(ModAttachments.DIFFICULTY);
        level.setData(ModAttachments.CURRENT_WAVE, 3);
        level.setData(ModAttachments.DIFFICULTY, GameDifficulty.NORMAL.ordinal());
        helper.assertTrue(Math.abs(DifficultyScaling.getMultiplier(level) - 1.2D) < 1.0E-9D, "Normal, vague 3 : x1.2");
        level.setData(ModAttachments.CURRENT_WAVE, previousWave);
        level.setData(ModAttachments.DIFFICULTY, previousDifficulty);
        helper.succeed();
    }

    /** Un fichier d'équilibrage est refusé en entier à la moindre clé ou valeur invalide. */
    static void balanceValidation(GameTestHelper helper) {
        Map<BalanceValue, Double> parsed = GameBalance.parseFile("difficulty",
                JsonParser.parseString("{\"hard_multiplier\": 2.0}")).getOrThrow();
        helper.assertValueEqual(parsed, Map.of(BalanceValue.DIFFICULTY_HARD_MULTIPLIER, 2.0D), "clé seule surchargée");

        helper.assertTrue(GameBalance.parseFile("difficulty", JsonParser.parseString("{\"hard_multiplierr\": 2.0}")).isError(), "clé inconnue");
        helper.assertTrue(GameBalance.parseFile("difficulty", JsonParser.parseString("{\"hard_multiplier\": 0}")).isError(), "sous le minimum");
        helper.assertTrue(GameBalance.parseFile("progression", JsonParser.parseString("{\"xp_per_level\": 99.5}")).isError(), "doit être entier");
        helper.assertTrue(GameBalance.parseFile("difficulte", JsonParser.parseString("{}")).isError(), "fichier inconnu");
        helper.succeed();
    }

    /**
     * Un coffre de mana posé reste dans le registre ACTIVE_MANA_CHESTS (il en disparaissait quand
     * son block entity en remplaçait un autre à la même position, bug corrigé le 2026-11-10), et
     * respawnAll le referme une fois ouvert.
     */
    static void manaChestRespawn(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = new BlockPos(1, 1, 1);
        BlockPos absolute = helper.absolutePos(pos);
        helper.setBlock(pos, ModBlocks.MANA_CHEST.get());
        helper.assertTrue(level.getData(ModAttachments.ACTIVE_MANA_CHESTS).contains(absolute), "coffre enregistré");

        // Le scénario du bug : un block entity en remplace un autre à la même position, comme
        // quand une structure de map pose le sien par-dessus celui créé avec le bloc.
        level.setBlockEntity(new ManaChestBlockEntity(absolute, level.getBlockState(absolute)));
        helper.assertTrue(level.getData(ModAttachments.ACTIVE_MANA_CHESTS).contains(absolute), "toujours enregistré après remplacement");

        level.setBlock(absolute, level.getBlockState(absolute).setValue(ManaChestBlock.OPENED, true), Block.UPDATE_ALL);
        helper.assertTrue(level.getData(ModAttachments.ACTIVE_MANA_CHESTS).contains(absolute), "toujours enregistré une fois ouvert");

        ManaChestBlock.respawnAll(level);
        helper.assertFalse(level.getBlockState(absolute).getValue(ManaChestBlock.OPENED), "coffre refermé par respawnAll");

        // Ouverture par un joueur : le modèle animé (dd_coffre_mana) joue open et le bloc ne devient traversable qu'à la fin
        // de l'animation ; reappear joue au retour du coffre.
        ManaChestBlockEntity chest = helper.getBlockEntity(pos, ManaChestBlockEntity.class);
        helper.assertTrue(chest.animations().a("open") && chest.animations().a("reappear"),
                "dd_coffre_mana déployé avec ses animations open et reappear");
        var player = helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
        helper.assertTrue(chest.tryOpen(player, 1), "premier clic : le coffre donne son mana");
        helper.assertValueEqual(chest.animations().dernierRole(), "open", "le coffre joue son ouverture");
        helper.assertFalse(level.getBlockState(absolute).getValue(ManaChestBlock.OPENED), "encore visible pendant l'animation");
        // Le tick de fin d'animation est planifié ; son exécution dépend du chargement du chunk de test (non fiable en fin de
        // lot, quand les grandes maps chargent leurs zones : échecs aux ticks 28 et 60). On vérifie donc qu'il est planifié
        // et on le joue à la main : c'est l'effet du tick, pas le moteur de ticks de Minecraft, que ce test garde.
        helper.assertTrue(level.getBlockTicks().hasScheduledTick(absolute, ModBlocks.MANA_CHEST.get()),
                "la fin de l'animation est planifiée");
        helper.runAfterDelay(ManaChestBlock.OPEN_ANIMATION_TICKS + 2, () -> {
            if (!level.getBlockState(absolute).getValue(ManaChestBlock.OPENED)) {
                level.getBlockState(absolute).tick(level, absolute, level.getRandom());
            }
            helper.assertTrue(level.getBlockState(absolute).getValue(ManaChestBlock.OPENED), "traversable à la fin de l'animation");
            ManaChestBlock.respawnAll(level);
            helper.assertValueEqual(chest.animations().dernierRole(), "reappear", "le coffre réapparaît en jouant reappear");
            helper.assertFalse(level.getBlockState(absolute).getValue(ManaChestBlock.OPENED), "coffre revenu");
            helper.succeed();
        });
    }

    // Une entité rechargée depuis la sauvegarde dans une zone reposée (taverne, map) est retirée si elle vient d'une pose
    // précédente ; celles de la pose en cours restent (support d'armure dupliqué à chaque chargement, 2026-11-28).
    static void zoneResetOldEntities(GameTestHelper helper) {
        var level = helper.getLevel();
        BlockPos inside = helper.absolutePos(new BlockPos(1, 1, 1));
        ZoneReset.begin(level, "gametest", new AABB(inside).inflate(2.0D));
        try {
            var ancienne = new net.minecraft.world.entity.decoration.ArmorStand(level, inside.getX() + 0.5D, inside.getY(), inside.getZ() + 0.5D);
            helper.assertTrue(!ZoneReset.keep(ancienne, level.dimension(), true),
                    "Une entité rechargée sans la génération en cours doit être retirée");
            var posee = new net.minecraft.world.entity.decoration.ArmorStand(level, inside.getX() + 0.5D, inside.getY(), inside.getZ() + 0.5D);
            helper.assertTrue(ZoneReset.keep(posee, level.dimension(), false), "Une entité nouvelle doit être gardée");
            helper.assertTrue(ZoneReset.keep(posee, level.dimension(), true),
                    "Une entité de la pose en cours, rechargée dans la même session, doit être gardée");
            var dehors = new net.minecraft.world.entity.decoration.ArmorStand(level, inside.getX() + 20.5D, inside.getY(), inside.getZ());
            helper.assertTrue(ZoneReset.keep(dehors, level.dimension(), true), "Une entité hors de la zone ne doit pas être touchée");
        } finally {
            ZoneReset.end("gametest");
        }
        helper.succeed();
    }

    /**
     * La taverne posée (la halle en L à tour de deux étages) contient tout ce qu'elle doit : un seul marqueur d'arrivée, le
     * cristal du choix de map, la forge et le mannequin, et la forge et le mannequin ne sont pas dans la même pièce
     * (étage de la tour pour l'un).
     */
    static void tavernStructure(GameTestHelper helper) {
        var template = helper.getLevel().getStructureManager().get(com.github.c0c0tier.dungeon_defenders.TavernSpawn.TAVERN_STRUCTURE);
        helper.assertTrue(template.isPresent(), "structure de la taverne trouvée");
        var settings = new net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings();
        BlockPos origin = BlockPos.ZERO;
        helper.assertValueEqual(template.get().filterBlocks(origin, settings, ModBlocks.PLAYER_SPAWN.get()).size(), 1, "marqueur d'arrivée");
        helper.assertValueEqual(template.get().filterBlocks(origin, settings, ModBlocks.TAVERN_CRYSTAL.get()).size(), 1, "cristal de la taverne");
        var forge = template.get().filterBlocks(origin, settings, ModBlocks.FORGE.get());
        var dummy = template.get().filterBlocks(origin, settings, ModBlocks.TRAINING_DUMMY.get());
        helper.assertTrue(!forge.isEmpty() && !dummy.isEmpty(), "forge et mannequin présents");
        helper.assertTrue(dummy.getFirst().pos().getY() > forge.getFirst().pos().getY(), "le mannequin est à l'étage, au-dessus de la forge");
        helper.assertTrue(template.get().getSize().getX() > 20 && template.get().getSize().getZ() > 20, "une halle de plus de 20 de côté");
        helper.succeed();
    }

    // Cristal de la taverne, forge et mannequin prennent la forme des blocs de décor de l'Atelier (dd_cristal_v2,
    // dd_forge_v2, dd_dummy) ; forge et mannequin sont orientés, sud par défaut (2026-11-27).
    static void tavernFurnitureModels(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        for (String forme : List.of("dd_cristal_v2", "dd_forge_v2", "dd_dummy")) {
            helper.assertTrue(!Atelier.forme(forme).isEmpty(), "Forme de l'Atelier absente : " + forme);
        }
        helper.setBlock(pos, ModBlocks.TAVERN_CRYSTAL.get().defaultBlockState());
        AABB cristal = helper.getBlockState(pos).getShape(helper.getLevel(), helper.absolutePos(pos)).bounds();
        helper.assertTrue(cristal.maxY == 2.0D, "Le cristal devrait faire 32 px de haut (forme dd_cristal_v2) : " + cristal);
        for (var block : List.of(ModBlocks.FORGE.get(), ModBlocks.TRAINING_DUMMY.get())) {
            BlockState state = block.defaultBlockState();
            helper.assertTrue(state.getValue(HorizontalDirectionalBlock.FACING) == Direction.SOUTH,
                    block + " devrait regarder le sud par défaut");
            helper.assertTrue(state.rotate(net.minecraft.world.level.block.Rotation.CLOCKWISE_90)
                    .getValue(HorizontalDirectionalBlock.FACING) == Direction.WEST, block + " devrait tourner avec la structure");
        }
        helper.setBlock(pos, ModBlocks.FORGE.get().defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, Direction.NORTH));
        AABB nord = helper.getBlockState(pos).getShape(helper.getLevel(), helper.absolutePos(pos)).bounds();
        helper.setBlock(pos, ModBlocks.FORGE.get().defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, Direction.EAST));
        AABB est = helper.getBlockState(pos).getShape(helper.getLevel(), helper.absolutePos(pos)).bounds();
        // Un quart de tour emmène (x, z) en (16 - z, x) : les bornes en z du nord deviennent celles en x de l'est.
        helper.assertTrue(Math.abs(est.minX - (1.0D - nord.maxZ)) < 1e-6 && Math.abs(est.minZ - nord.minX) < 1e-6,
                "La forme de la forge ne tourne pas avec elle : nord " + nord + ", est " + est);
        helper.succeed();
    }

    // Le registre test_instance est envoyé aux clients quand les gametests sont actifs : chaque instance doit pouvoir être
    // encodée, sinon aucun client ne rejoint le monde (type de ModGameTestInstance non enregistré, 2026-11-27).
    static void testInstancesSerializable(GameTestHelper helper) {
        var access = helper.getLevel().registryAccess();
        var ops = net.minecraft.resources.RegistryOps.create(NbtOps.INSTANCE, access);
        var instances = access.lookupOrThrow(Registries.TEST_INSTANCE);
        int count = 0;
        for (var entry : instances.listElements().toList()) {
            var result = net.minecraft.gametest.framework.GameTestInstance.DIRECT_CODEC.encodeStart(ops, entry.value());
            if (result.isError()) {
                helper.fail("Instance non sérialisable " + entry.key().identifier() + " : " + result.error().get().message());
                return;
            }
            count++;
        }
        if (count == 0) {
            helper.fail("Aucune instance de gametest dans le registre");
            return;
        }
        helper.succeed();
    }

    /**
     * L'heure du monde se fige à la valeur demandée (heure propre d'une map), retombe sur
     * l'heure par défaut de la config pour une valeur absente ou hors plage, et un bloc de
     * configuration de map transporte bien son heure.
     */
    static void worldTimeFrozen(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        Holder<WorldClock> clock = level.registryAccess().lookupOrThrow(Registries.WORLD_CLOCK).getOrThrow(WorldClocks.OVERWORLD);

        WorldTime.freezeAt(level, 18000);
        helper.assertValueEqual(level.clockManager().getTotalTicks(clock), 18000L, "heure propre à la map");

        WorldTime.freezeAt(level, 99999);
        helper.assertValueEqual(level.clockManager().getTotalTicks(clock), (long) Config.DEFAULT_TIME_OF_DAY.get(), "hors plage = défaut");

        WorldTime.freezeAt(level, WorldTime.USE_DEFAULT);
        helper.assertValueEqual(level.clockManager().getTotalTicks(clock), (long) Config.DEFAULT_TIME_OF_DAY.get(), "heure par défaut");

        Identifier mapId = Identifier.fromNamespaceAndPath(DungeonDefendersMod.MODID, "map/test");
        CompoundTag config = new CompoundTag();
        config.putInt("TimeOfDay", 13000);
        helper.assertValueEqual(MapConfigBlockEntity.toDefinition(mapId, config, false).timeOfDay(), 13000, "heure lue dans le bloc de config");
        config.putInt("TimeOfDay", 24000);
        helper.assertValueEqual(MapConfigBlockEntity.toDefinition(mapId, config, false).timeOfDay(),
                MapDefinition.DEFAULT_TIME_OF_DAY, "heure invalide = pas d'heure propre");
        helper.assertValueEqual(MapConfigBlockEntity.toDefinition(mapId, new CompoundTag(), false).timeOfDay(),
                MapDefinition.DEFAULT_TIME_OF_DAY, "map d'avant = pas d'heure propre");
        helper.succeed();
    }

    /**
     * Bonus de fin de vague et ses multiplicateurs "aucun dégât" (valeurs livrées : 50, x1.5,
     * x1.5), multiplicateur de difficulté et multiplicateur de la map sur tout gain de score.
     */
    static void scoreBonuses(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        int previousScore = level.getData(ModAttachments.SCORE);
        int previousDifficulty = level.getData(ModAttachments.DIFFICULTY);
        float previousMapMultiplier = level.getData(ModAttachments.MAP_SCORE_MULTIPLIER);
        level.setData(ModAttachments.DIFFICULTY, GameDifficulty.NORMAL.ordinal());
        level.setData(ModAttachments.MAP_SCORE_MULTIPLIER, 1.0F);

        // Sans le multiplicateur "aucune tour perdue" pour les trois premiers cas.
        level.setData(ModAttachments.WAVE_TOWER_LOST, true);

        // Vague parfaite : 50, +25 (aucun dégât subi), +37.5 arrondi à 38 (cristal intact).
        level.setData(ModAttachments.SCORE, 0);
        level.setData(ModAttachments.WAVE_PLAYER_DAMAGED, false);
        level.setData(ModAttachments.WAVE_CRYSTAL_DAMAGED, false);
        ScoreKeeper.awardWaveCleared(level);
        helper.assertValueEqual(level.getData(ModAttachments.SCORE), 113, "vague parfaite");

        // Joueur blessé, cristal intact : 50 + 25.
        level.setData(ModAttachments.SCORE, 0);
        level.setData(ModAttachments.WAVE_PLAYER_DAMAGED, true);
        ScoreKeeper.awardWaveCleared(level);
        helper.assertValueEqual(level.getData(ModAttachments.SCORE), 75, "joueur blessé, cristal intact");

        // Les deux touchés : le bonus de base seul.
        level.setData(ModAttachments.SCORE, 0);
        level.setData(ModAttachments.WAVE_CRYSTAL_DAMAGED, true);
        ScoreKeeper.awardWaveCleared(level);
        helper.assertValueEqual(level.getData(ModAttachments.SCORE), 50, "aucun multiplicateur");

        // Aucune tour perdue, les deux autres touchés : 50 + 12.5 arrondi à 13.
        level.setData(ModAttachments.SCORE, 0);
        level.setData(ModAttachments.WAVE_TOWER_LOST, false);
        ScoreKeeper.awardWaveCleared(level);
        helper.assertValueEqual(level.getData(ModAttachments.SCORE), 63, "aucune tour perdue");

        // Un kill à 10 : inchangé en Normal, x1.5 en Difficile, puis x2 par la map.
        level.setData(ModAttachments.SCORE, 0);
        helper.assertValueEqual(ScoreKeeper.grant(level, 10, ScoreSource.MONSTER_KILLED, Optional.empty()), 10, "kill en Normal");
        level.setData(ModAttachments.DIFFICULTY, GameDifficulty.HARD.ordinal());
        helper.assertValueEqual(ScoreKeeper.grant(level, 10, ScoreSource.MONSTER_KILLED, Optional.empty()), 15, "kill en Difficile");
        level.setData(ModAttachments.MAP_SCORE_MULTIPLIER, 2.0F);
        helper.assertValueEqual(ScoreKeeper.grant(level, 10, ScoreSource.MONSTER_KILLED, Optional.empty()), 30, "kill en Difficile, map x2");

        level.setData(ModAttachments.SCORE, previousScore);
        level.setData(ModAttachments.DIFFICULTY, previousDifficulty);
        level.setData(ModAttachments.MAP_SCORE_MULTIPLIER, previousMapMultiplier);
        level.setData(ModAttachments.WAVE_PLAYER_DAMAGED, false);
        level.setData(ModAttachments.WAVE_CRYSTAL_DAMAGED, false);
        helper.succeed();
    }

    /** Le vote unanime lance un décompte (3 s livrées = 60 ticks) qu'un vote retiré annule. */
    static void combatCountdown(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        helper.assertValueEqual(GameBalance.getInt(BalanceValue.COMBAT_COUNTDOWN_SECONDS, false), 3, "durée livrée");

        CombatCountdown.start(level);
        helper.assertValueEqual(level.getData(ModAttachments.COMBAT_COUNTDOWN), 60, "décompte lancé");
        helper.assertTrue(CombatCountdown.isRunning(level), "décompte en cours");

        CombatCountdown.cancel(level);
        helper.assertValueEqual(level.getData(ModAttachments.COMBAT_COUNTDOWN), 0, "décompte annulé");
        helper.succeed();
    }

    /**
     * Zombies et squelettes ne brûlent jamais au soleil : avec l'heure figée (midi par défaut),
     * ils prendraient feu en permanence sur une map à ciel ouvert. Le jeu lit pour ça l'attribut
     * d'environnement MONSTERS_BURN, que le mod neutralise (voir data/minecraft/timeline/day.json).
     */
    static void monstersDoNotBurn(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        Vec3 position = Vec3.atCenterOf(helper.absolutePos(new BlockPos(1, 1, 1)));
        for (int time : new int[] {0, 6000, 12000, 18000}) {
            WorldTime.freezeAt(level, time);
            helper.assertFalse(level.environmentAttributes().getValue(EnvironmentAttributes.MONSTERS_BURN, position),
                    "pas de brûlure au soleil à l'heure " + time);
        }
        WorldTime.freezeAt(level, WorldTime.USE_DEFAULT);
        helper.succeed();
    }

    /**
     * Deux ennemis peuvent partager un type de mob : une "brute" est un zombie, mais avec ses
     * propres stats, sa propre XP et sa propre IA, parce qu'elle est marquée de son identifiant
     * à l'apparition. Un zombie apparu sans spawner reste, lui, l'ennemi "zombie".
     */
    static void enemyVariants(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        Identifier bruteId = Identifier.fromNamespaceAndPath(DungeonDefendersMod.MODID, "brute");
        EnemyDefinition brute = EnemyRegistry.byId(bruteId);
        helper.assertTrue(brute != null, "la brute livrée est chargée");
        // Depuis le 2026-11-28, la brute est l'ogre de l'Atelier : c'est le seul ennemi de ce type, son repli par type
        // donne donc la brute.
        helper.assertValueEqual(BuiltInRegistries.ENTITY_TYPE.getKey(brute.entityType()),
                Identifier.fromNamespaceAndPath(DungeonDefendersMod.MODID, "ogre"), "la brute est un ogre");
        helper.assertValueEqual(EnemyRegistry.idFor(brute.entityType()), Optional.of(bruteId), "repli par type = brute");

        Entity spawned = brute.spawn(level, bruteId, helper.absolutePos(new BlockPos(1, 1, 1)));
        helper.assertTrue(spawned instanceof net.minecraft.world.entity.Mob, "une brute apparaît");
        net.minecraft.world.entity.Mob zombie = (net.minecraft.world.entity.Mob) spawned;
        helper.assertValueEqual(zombie.getMaxHealth(), 60.0F, "PV max de la brute");
        helper.assertValueEqual(zombie.getHealth(), 60.0F, "PV de départ de la brute");
        helper.assertValueEqual(EnemyRegistry.idFor(zombie), Optional.of(bruteId), "identité de la brute");
        helper.assertValueEqual(EnemyRegistry.xpValueFor(zombie), 40, "XP de la brute");
        helper.assertTrue(zombie.goalSelector.getAvailableGoals().stream()
                .anyMatch(goal -> goal.getGoal() instanceof AttackPriorityTargetGoal), "IA de mêlée reçue");
        zombie.discard();
        helper.succeed();
    }

    /**
     * Amélioration d'une tour avec les réglages livrés (4 niveaux, +25 % de PV/dégâts par niveau,
     * un niveau = 75 % du coût de pose) : un Spike Blockade (30 PV, 30 de mana) monte à 38, 45
     * puis 53 PV, chaque niveau coûte 23, et tout le mana investi est compté pour le
     * remboursement.
     */
    static void towerUpgrade(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, ModBlocks.SPIKE_BLOCKADE.get());
        AbstractTowerBlockEntity tower = helper.getBlockEntity(pos, AbstractTowerBlockEntity.class);

        helper.assertValueEqual(tower.getTowerLevel(), 1, "niveau à la pose");
        helper.assertValueEqual(tower.getMaxTowerLevel(), 4, "niveau maximum");
        helper.assertValueEqual(tower.getUpgradeCost(), 23, "prix d'un niveau");
        helper.assertValueEqual(tower.getInvestedMana(), 30, "mana investi à la pose");

        tower.damage(10);
        helper.assertTrue(tower.upgrade(), "amélioration au niveau 2");
        helper.assertValueEqual(tower.getMaxHealth(), 38, "PV max au niveau 2");
        helper.assertValueEqual(tower.getHealth(), 28, "PV actuels : les 8 PV gagnés s'ajoutent, pas de soin complet");

        helper.assertTrue(tower.upgrade(), "amélioration au niveau 3");
        helper.assertTrue(tower.upgrade(), "amélioration au niveau 4");
        helper.assertValueEqual(tower.getTowerLevel(), 4, "niveau atteint");
        helper.assertValueEqual(tower.getMaxHealth(), 53, "PV max au niveau 4");
        helper.assertValueEqual(tower.getInvestedMana(), 99, "mana investi : pose + 3 niveaux");
        helper.assertFalse(tower.upgrade(), "pas d'amélioration au-delà du maximum");
        helper.succeed();
    }

    /**
     * Chaque tour du catalogue appartient à exactement un héros, chaque héros en a six, et le
     * bloc de chaque tour crée bien un block entity de CETTE tour (une erreur de câblage dans
     * ModBlocks ou DungeonDefendersMod donnerait les stats d'une autre).
     */
    static void heroRosters(GameTestHelper helper) {
        for (TowerDefinition tower : TowerDefinition.values()) {
            long owners = java.util.Arrays.stream(HeroDefinition.values()).filter(hero -> hero.canPlace(tower)).count();
            helper.assertValueEqual(owners, 1L, "nombre de héros pouvant poser " + tower.id());

            BlockPos pos = new BlockPos(1, 1, 1);
            helper.setBlock(pos, tower.block());
            AbstractTowerBlockEntity blockEntity = helper.getBlockEntity(pos, AbstractTowerBlockEntity.class);
            helper.assertValueEqual(blockEntity.definition(), tower, "tour du block entity de " + tower.id());
            helper.assertValueEqual(blockEntity.getHealth(), tower.defaultStats().intValue(TowerStat.MAX_HEALTH),
                    "PV de départ de " + tower.id());
        }
        for (HeroDefinition hero : HeroDefinition.values()) {
            helper.assertValueEqual(hero.towers().size(), 6, "nombre de tours de " + hero.id());
        }
        helper.succeed();
    }

    /**
     * Tours de soutien de l'Alchimiste : l'Alambic givrant ralentit un monstre à portée ; le
     * Pylône catalyseur donne +25 % de dégâts à une tour voisine (pas à lui-même), un bonus plus
     * faible ne remplace pas un plus fort, et le bonus monte avec le niveau du pylône ; le
     * Condenseur de mana ne compte que pour les morts dans son rayon, et plus du tout une fois
     * retiré.
     */
    static void alchemistSupportTowers(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();

        BlockPos stillPos = new BlockPos(1, 1, 1);
        helper.setBlock(stillPos, ModBlocks.FROST_STILL.get());
        Zombie zombie = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(3, 1, 1));
        helper.getBlockEntity(stillPos, FrostStillBlockEntity.class).serverTick(level);
        MobEffectInstance slowness = zombie.getEffect(MobEffects.SLOWNESS);
        helper.assertTrue(slowness != null, "monstre ralenti par l'Alambic givrant");
        helper.assertValueEqual(slowness.getAmplifier(), 1, "Lenteur II (effect_level 2)");
        zombie.discard();

        BlockPos pylonPos = new BlockPos(1, 1, 3);
        BlockPos spikePos = new BlockPos(3, 1, 3);
        helper.setBlock(pylonPos, ModBlocks.CATALYST_PYLON.get());
        helper.setBlock(spikePos, ModBlocks.SPIKE_BLOCKADE.get());
        CatalystPylonBlockEntity pylon = helper.getBlockEntity(pylonPos, CatalystPylonBlockEntity.class);
        AbstractTowerBlockEntity spike = helper.getBlockEntity(spikePos, AbstractTowerBlockEntity.class);
        helper.assertValueEqual(spike.damageMultiplier(), 1.0D, "aucun bonus avant l'impulsion");
        pylon.serverTick(level);
        helper.assertValueEqual(spike.damageMultiplier(), 1.25D, "bonus du pylône sur la tour voisine");
        helper.assertValueEqual(pylon.damageMultiplier(), 1.0D, "le pylône ne se renforce pas lui-même");
        spike.applyDamageBoost(1.1D, level.getGameTime() + 100);
        helper.assertValueEqual(spike.damageMultiplier(), 1.25D, "un bonus plus faible ne remplace pas le plus fort");
        spike.applyDamageBoost(1.5D, level.getGameTime() + 100);
        helper.assertValueEqual(spike.damageMultiplier(), 1.5D, "un bonus plus fort l'emporte");

        BlockPos condenserPos = new BlockPos(5, 1, 1);
        helper.setBlock(condenserPos, ModBlocks.MANA_CONDENSER.get());
        Vec3 near = helper.absoluteVec(new Vec3(5.5D, 1.0D, 3.5D));
        Vec3 far = helper.absoluteVec(new Vec3(5.5D, 1.0D, 30.5D));
        helper.assertValueEqual(ManaCondenserBlockEntity.bonusManaAt(level, near), 5, "bonus de mana à portée");
        helper.assertValueEqual(ManaCondenserBlockEntity.bonusManaAt(level, far), 0, "aucun bonus hors de portée");
        AbstractTowerBlockEntity condenser = helper.getBlockEntity(condenserPos, AbstractTowerBlockEntity.class);
        helper.assertTrue(!condenser.isPlayingAttack(), "pas de geste pour une simple question de bonus");
        helper.assertValueEqual(ManaCondenserBlockEntity.condenseAt(level, near), 5, "cristal condensé à portée");
        helper.assertTrue(condenser.isPlayingAttack(), "le condenseur joue son geste en condensant le cristal");
        condenser.upgrade();
        helper.assertValueEqual(ManaCondenserBlockEntity.bonusManaAt(level, near), 6, "bonus au niveau 2 (5 x 1,25 arrondi)");
        helper.setBlock(condenserPos, net.minecraft.world.level.block.Blocks.AIR);
        helper.assertValueEqual(ManaCondenserBlockEntity.bonusManaAt(level, near), 0, "plus de bonus une fois le condenseur retiré");
        helper.succeed();
    }

    /**
     * Tours offensives de l'Alchimiste : la corrosion du Projecteur d'acide fait subir plus de
     * dégâts qu'à un monstre témoin, et seulement dans son cône ; la Cuve instable blesse ses
     * voisins quand elle est détruite au combat, pas quand on la retire ; le Lance-fioles pose
     * une flaque sur un monstre à portée.
     */
    static void alchemistDamageTowers(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();

        // Projecteur orienté au nord (par défaut) : le monstre au nord est arrosé, pas celui au sud.
        BlockPos sprayerPos = new BlockPos(3, 1, 4);
        helper.setBlock(sprayerPos, ModBlocks.ACID_SPRAYER.get());
        Zombie sprayed = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(3, 1, 1));
        Zombie behind = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(3, 1, 6));
        helper.getBlockEntity(sprayerPos, AcidSprayerBlockEntity.class).serverTick(level);
        helper.assertTrue(sprayed.getHealth() < sprayed.getMaxHealth(), "monstre dans le cône blessé");
        helper.assertValueEqual(behind.getHealth(), behind.getMaxHealth(), "monstre derrière le projecteur épargné");
        helper.assertValueEqual(Corrosion.factor(sprayed), 1.3D, "corrosion posée (+30 %)");
        helper.assertValueEqual(Corrosion.factor(behind), 1.0D, "pas de corrosion hors du cône");

        // Même coup sur un monstre corrodé et sur un témoin : le corrodé perd plus de PV.
        Zombie corroded = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(6, 1, 1));
        Zombie control = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(6, 1, 3));
        Corrosion.apply(corroded, 1.5D, level.getGameTime() + 100);
        corroded.hurtServer(level, level.damageSources().generic(), 6.0F);
        control.hurtServer(level, level.damageSources().generic(), 6.0F);
        float corrodedLoss = corroded.getMaxHealth() - corroded.getHealth();
        float controlLoss = control.getMaxHealth() - control.getHealth();
        helper.assertTrue(controlLoss > 0.0F, "le témoin est blessé");
        helper.assertTrue(Math.abs(corrodedLoss - controlLoss * 1.5F) < 0.01F,
                "corrodé : " + corrodedLoss + " PV perdus, attendu 1,5 x " + controlLoss);
        sprayed.discard();
        behind.discard();
        corroded.discard();
        control.discard();

        // Cuve instable : retirée à la main, rien ; détruite par des dégâts, explosion.
        BlockPos vatPos = new BlockPos(1, 1, 1);
        Zombie neighbour = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(1, 1, 2));
        helper.setBlock(vatPos, ModBlocks.VOLATILE_VAT.get());
        helper.setBlock(vatPos, net.minecraft.world.level.block.Blocks.AIR);
        helper.assertValueEqual(neighbour.getHealth(), neighbour.getMaxHealth(), "aucune explosion au retrait");
        neighbour.discard();

        BlockPos launcherPos = new BlockPos(5, 1, 5);
        helper.setBlock(launcherPos, ModBlocks.FLASK_LAUNCHER.get());
        FlaskLauncherBlockEntity launcher = helper.getBlockEntity(launcherPos, FlaskLauncherBlockEntity.class);
        launcher.serverTick(level);
        helper.assertValueEqual(launcher.activePuddles(), 0, "pas de tir sans cible");
        Zombie target = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(5, 1, 2));
        // serverTick limite lui-même la cadence : on appelle pulse par le tick du jeu suivant.
        helper.runAfterDelay(12, () -> {
            helper.assertValueEqual(launcher.activePuddles(), 1, "une flaque posée sur la cible");
            target.discard();
            // Après la Fiole (le voisin serait sa cible) : la Cuve détruite au combat. Avec son modèle animé, elle joue
            // destroy, l'explosion tombe à son impact, puis le bloc disparaît ; sans modèle, tout de suite.
            Zombie victim = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(1, 1, 2));
            helper.setBlock(vatPos, ModBlocks.VOLATILE_VAT.get());
            AbstractTowerBlockEntity vat = helper.getBlockEntity(vatPos, AbstractTowerBlockEntity.class);
            vat.damage(1000);
            helper.assertTrue(vat.isDying() || victim.getHealth() < victim.getMaxHealth(), "destruction au combat lancée");
            helper.runAfterDelay(30, () -> {
                helper.assertTrue(victim.getHealth() < victim.getMaxHealth(), "explosion à la destruction au combat");
                helper.assertBlockPresent(net.minecraft.world.level.block.Blocks.AIR, vatPos);
                victim.discard();
                helper.succeed();
            });
        });
    }

    /**
     * Tours de l'Ingénieur : la Barricade blindée se répare seule ; la Station de réparation
     * soigne sa voisine mais pas elle-même, sans dépasser les PV max ; un bouclier (Champ de
     * force) annule les dégâts ; la Bobine magnétique tire un monstre vers elle ; le Marteau-pilon
     * blesse et repousse.
     */
    static void engineerTowers(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();

        BlockPos barricadePos = new BlockPos(1, 1, 1);
        helper.setBlock(barricadePos, ModBlocks.IRON_BARRICADE.get());
        IronBarricadeBlockEntity barricade = helper.getBlockEntity(barricadePos, IronBarricadeBlockEntity.class);
        barricade.damage(10);
        helper.assertValueEqual(barricade.getHealth(), 50, "barricade entamée");
        barricade.serverTick(level);
        helper.assertValueEqual(barricade.getHealth(), 51, "la barricade se répare seule");

        barricade.applyShield(level.getGameTime() + 100);
        barricade.damage(30);
        helper.assertValueEqual(barricade.getHealth(), 51, "aucun dégât sous bouclier");

        BlockPos stationPos = new BlockPos(1, 1, 4);
        BlockPos spikePos = new BlockPos(3, 1, 4);
        helper.setBlock(stationPos, ModBlocks.REPAIR_STATION.get());
        helper.setBlock(spikePos, ModBlocks.SPIKE_BLOCKADE.get());
        RepairStationBlockEntity station = helper.getBlockEntity(stationPos, RepairStationBlockEntity.class);
        AbstractTowerBlockEntity spike = helper.getBlockEntity(spikePos, AbstractTowerBlockEntity.class);
        station.damage(5);
        spike.damage(1);
        station.serverTick(level);
        helper.assertValueEqual(spike.getHealth(), 30, "tour voisine réparée, sans dépasser ses PV max");
        helper.assertValueEqual(station.getHealth(), 15, "la station ne se répare pas elle-même");

        BlockPos coilPos = new BlockPos(6, 1, 1);
        helper.setBlock(coilPos, ModBlocks.MAGNET_COIL.get());
        Zombie pulled = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(6, 1, 4));
        pulled.setOnGround(true);
        helper.getBlockEntity(coilPos, MagnetCoilBlockEntity.class).serverTick(level);
        helper.assertTrue(pulled.getDeltaMovement().z < 0.0D, "monstre tiré vers la bobine (z décroissant)");
        pulled.discard();

        BlockPos slammerPos = new BlockPos(4, 1, 7);
        helper.setBlock(slammerPos, ModBlocks.PISTON_SLAMMER.get());
        Zombie slammed = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(4, 1, 5));
        slammed.setOnGround(true);
        helper.getBlockEntity(slammerPos, PistonSlammerBlockEntity.class).serverTick(level);
        helper.assertTrue(slammed.getHealth() < slammed.getMaxHealth(), "monstre blessé par le Marteau-pilon");
        helper.assertTrue(slammed.getDeltaMovement().z < 0.0D, "monstre repoussé loin du Marteau-pilon");
        slammed.discard();
        helper.succeed();
    }

    /**
     * Tours du Géomancien : la Haie de ronces blesse son voisin quand elle encaisse un coup ; le
     * Totem de boue enlise ; le Geyser blesse et projette en l'air ; le Lance-rochers choisit le
     * monstre le plus costaud, pas le plus proche ; l'éclair de la Flèche de cristal rebondit
     * avec des dégâts décroissants et n'atteint pas un monstre trop éloigné. La Pierre de vie
     * (soin des joueurs) n'est pas couverte ici : il faut un vrai joueur.
     */
    static void geomancerTowers(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();

        BlockPos hedgePos = new BlockPos(1, 1, 1);
        helper.setBlock(hedgePos, ModBlocks.THORN_HEDGE.get());
        Zombie attacker = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(1, 1, 2));
        helper.assertValueEqual(attacker.getHealth(), attacker.getMaxHealth(), "la haie ne pique pas d'elle-même");
        helper.getBlockEntity(hedgePos, AbstractTowerBlockEntity.class).damage(5);
        helper.assertTrue(attacker.getHealth() < attacker.getMaxHealth(), "la haie rend le coup");
        attacker.discard();

        BlockPos totemPos = new BlockPos(1, 1, 5);
        helper.setBlock(totemPos, ModBlocks.MUD_TOTEM.get());
        Zombie rooted = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(3, 1, 5));
        helper.getBlockEntity(totemPos, MudTotemBlockEntity.class).serverTick(level);
        MobEffectInstance root = rooted.getEffect(MobEffects.SLOWNESS);
        helper.assertTrue(root != null && root.getAmplifier() == 6, "monstre enlisé par le Totem de boue");
        rooted.discard();

        BlockPos geyserPos = new BlockPos(6, 1, 1);
        helper.setBlock(geyserPos, ModBlocks.GEYSER.get());
        Zombie launched = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(6, 1, 3));
        helper.getBlockEntity(geyserPos, GeyserBlockEntity.class).serverTick(level);
        helper.assertTrue(launched.getHealth() < launched.getMaxHealth(), "monstre blessé par le Geyser");
        helper.assertTrue(launched.getDeltaMovement().y > 0.5D, "monstre projeté en l'air");
        launched.discard();

        // Le monstre proche est affaibli, le lointain est intact : c'est le lointain qui est visé.
        BlockPos throwerPos = new BlockPos(10, 1, 1);
        helper.setBlock(throwerPos, ModBlocks.BOULDER_THROWER.get());
        Zombie weakNear = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(10, 1, 3));
        Zombie toughFar = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(10, 1, 8));
        weakNear.setHealth(8.0F);
        helper.getBlockEntity(throwerPos, BoulderThrowerBlockEntity.class).serverTick(level);
        helper.assertValueEqual(weakNear.getHealth(), 8.0F, "le monstre affaibli n'est pas visé");
        helper.assertTrue(toughFar.getHealth() < toughFar.getMaxHealth(), "le monstre le plus costaud est visé");
        weakNear.discard();
        toughFar.discard();

        // Trois monstres à 3 blocs d'intervalle (rebond de 4), un quatrième 9 blocs plus loin.
        BlockPos spirePos = new BlockPos(14, 1, 1);
        helper.setBlock(spirePos, ModBlocks.CRYSTAL_SPIRE.get());
        Zombie first = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(14, 1, 4));
        Zombie second = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(14, 1, 7));
        Zombie third = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(14, 1, 10));
        Zombie tooFar = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(14, 1, 19));
        helper.getBlockEntity(spirePos, CrystalSpireBlockEntity.class).serverTick(level);
        float firstLoss = first.getMaxHealth() - first.getHealth();
        float secondLoss = second.getMaxHealth() - second.getHealth();
        float thirdLoss = third.getMaxHealth() - third.getHealth();
        helper.assertTrue(firstLoss > secondLoss && secondLoss > thirdLoss && thirdLoss > 0.0F,
                "dégâts décroissants à chaque rebond : " + firstLoss + ", " + secondLoss + ", " + thirdLoss);
        helper.assertValueEqual(tooFar.getHealth(), tooFar.getMaxHealth(), "pas de rebond au-delà de la distance de saut");
        first.discard();
        second.discard();
        third.discard();
        tooFar.discard();
        helper.succeed();
    }

    // Fait voler un projectile d'arme jusqu'à son impact, sans attendre les ticks du serveur :
    // le test reste synchrone. 60 ticks couvrent largement la portée de chaque arme.
    private static void flyOut(com.github.c0c0tier.dungeon_defenders.entity.WeaponProjectileEntity projectile) {
        for (int i = 0; i < 60 && !projectile.isRemoved(); i++) {
            projectile.tick();
        }
    }

    // Courbe d'XP (init/ExperienceCurve, balance/progression.json) : valeurs de la courbe
    // choisie par le joueur, raccord au niveau 20, plafond au niveau 80, et montée de niveau.
    static void experienceCurve(GameTestHelper helper) {
        helper.assertValueEqual(ExperienceCurve.required(1, false), 80, "palier du niveau 1");
        assertNear(helper, ExperienceCurve.required(10, false), 59_305, "palier du niveau 10");
        assertNear(helper, ExperienceCurve.required(19, false), 997_557, "palier du niveau 19");
        assertNear(helper, ExperienceCurve.required(20, false), 1_165_161, "palier du niveau 20");
        assertNear(helper, ExperienceCurve.required(79, false), 94_514_117, "palier du niveau 79");
        double before = ExperienceCurve.required(20, false) / (double) ExperienceCurve.required(19, false);
        double after = ExperienceCurve.required(21, false) / (double) ExperienceCurve.required(20, false);
        helper.assertTrue(Math.abs(before - after) < 0.01, "raccord au niveau 20 : x" + before + " puis x" + after);
        helper.assertValueEqual(ExperienceCurve.maxLevel(false), 80, "niveau maximum");
        helper.assertValueEqual(ExperienceCurve.required(80, false), 0, "plus de palier au niveau 80");
        helper.assertValueEqual(ExperienceCurve.compact(950), "950", "affichage compact");
        helper.assertValueEqual(ExperienceCurve.compact(59_305), "59.3 k", "affichage compact (k)");
        helper.assertValueEqual(ExperienceCurve.compact(94_514_117), "94.5 M", "affichage compact (M)");

        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setData(ModAttachments.LEVEL, 1);
        player.setData(ModAttachments.EXPERIENCE, 0);
        // 80 (niv. 1) + 476 (niv. 2) + 10 : niveau 3 avec 10 XP d'avance.
        ModEvents.grantExperience(player, 566);
        helper.assertValueEqual(player.getData(ModAttachments.LEVEL), 3, "niveau après 566 XP");
        helper.assertValueEqual(player.getData(ModAttachments.EXPERIENCE), 10, "XP restante");

        player.setData(ModAttachments.LEVEL, 79);
        player.setData(ModAttachments.EXPERIENCE, 0);
        ModEvents.grantExperience(player, Integer.MAX_VALUE);
        helper.assertValueEqual(player.getData(ModAttachments.LEVEL), 80, "plafond atteint, pas dépassé");
        helper.assertValueEqual(player.getData(ModAttachments.EXPERIENCE), 0, "plus d'XP au plafond");
        ModEvents.grantExperience(player, 1_000);
        helper.assertValueEqual(player.getData(ModAttachments.LEVEL), 80, "reste au niveau 80");
        helper.assertValueEqual(player.getData(ModAttachments.EXPERIENCE), 0, "toujours 0 XP au plafond");
        helper.succeed();
    }

    private static void assertNear(GameTestHelper helper, int actual, int expected, String what) {
        helper.assertTrue(Math.abs(actual - expected) <= Math.max(2, expected / 100_000),
                what + " : " + actual + ", attendu ~" + expected);
    }

    /**
     * Aucune structure de map ne contient d'objet au sol : c'est le signe qu'un bloc a été détruit (et a lâché son objet)
     * quand l'Atelier a enregistré la structure. alchimie_b est arrivée avec 6 cuves de verre en objets au sol, des
     * cuves à deux blocs de haut cassées à la génération.
     */
    static void mapStructuresNoDroppedItems(GameTestHelper helper) {
        java.util.List<String> problems = new java.util.ArrayList<>();
        java.util.List<String> structures = new java.util.ArrayList<>(java.util.List.of("tavern", "tavern_l"));
        playableMaps().forEach(map -> structures.add(map.getNamespace() + ":" + map.getPath()));
        visitMaps().forEach(map -> structures.add(map.toString()));
        for (String name : structures) {
            Identifier id = name.contains(":") ? Identifier.parse(name)
                    : Identifier.fromNamespaceAndPath(DungeonDefendersMod.MODID, name);
            String path = "/data/" + id.getNamespace() + "/structure/" + id.getPath() + ".nbt";
            try (java.io.InputStream in = DungeonDefendersMod.class.getResourceAsStream(path)) {
                if (in == null) {
                    continue;
                }
                net.minecraft.nbt.CompoundTag root = net.minecraft.nbt.NbtIo.readCompressed(in, net.minecraft.nbt.NbtAccounter.unlimitedHeap());
                for (net.minecraft.nbt.Tag entity : root.getListOrEmpty("entities")) {
                    if (entity instanceof net.minecraft.nbt.CompoundTag tag
                            && tag.getCompoundOrEmpty("nbt").getStringOr("id", "").equals("minecraft:item")) {
                        problems.add(name + " : " + tag.getCompoundOrEmpty("nbt").getCompoundOrEmpty("Item").getStringOr("id", "?"));
                    }
                }
            } catch (java.io.IOException exception) {
                problems.add(name + " illisible : " + exception.getMessage());
            }
        }
        helper.assertTrue(problems.isEmpty(), "objets au sol dans des structures (blocs cassés à l'enregistrement) : " + problems);
        helper.succeed();
    }

    /**
     * L'eau de map est un vrai fluide : une source posée sur un sol plein se répand sur les cases voisines, compte comme
     * de l'eau (tag minecraft:water : nage, noyade, chemin des monstres), et ses sources ne se recréent pas seules.
     */
    static void mapWaterFlows(GameTestHelper helper) {
        for (int x = 0; x <= 6; x++) {
            for (int z = 0; z <= 6; z++) {
                helper.setBlock(new BlockPos(x, 1, z), net.minecraft.world.level.block.Blocks.STONE);
            }
        }
        helper.setBlock(new BlockPos(3, 2, 3), com.github.c0c0tier.dungeon_defenders.init.ModFluids.MAP_WATER.block());
        helper.runAfterDelay(60, () -> {
            net.minecraft.world.level.material.FluidState source = helper.getLevel().getFluidState(helper.absolutePos(new BlockPos(3, 2, 3)));
            helper.assertTrue(source.is(net.minecraft.tags.FluidTags.WATER), "la source compte comme de l'eau");
            helper.assertTrue(source.isSource(), "la source reste une source");
            net.minecraft.world.level.material.FluidState neighbour = helper.getLevel().getFluidState(helper.absolutePos(new BlockPos(4, 2, 3)));
            helper.assertFalse(neighbour.isEmpty(), "l'eau se répand sur la case voisine");
            helper.assertFalse(neighbour.isSource(), "la case voisine est de l'eau qui coule, pas une nouvelle source");
            helper.succeed();
        });
    }

    /** Les blocs de décor « eau » de l'Atelier sont remplacés par l'eau de map à la pose d'une map. */
    static void mapWaterReplacesDecor(GameTestHelper helper) {
        for (String id : java.util.List.of("puits_eau", "jardins_eau")) {
            Block decor = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getValue(
                    Identifier.fromNamespaceAndPath(DungeonDefendersMod.MODID, id));
            helper.assertTrue(decor != net.minecraft.world.level.block.Blocks.AIR, id + " existe");
            helper.setBlock(new BlockPos(2, 2, 2), decor);
            int count = com.github.c0c0tier.dungeon_defenders.MapWater.replaceDecor(helper.getLevel(),
                    helper.absolutePos(new BlockPos(0, 0, 0)), new net.minecraft.core.Vec3i(5, 5, 5));
            helper.assertTrue(count == 1, id + " : un bloc remplacé (" + count + ")");
            helper.assertTrue(helper.getBlockState(new BlockPos(2, 2, 2)).is((id.equals("puits_eau") ? com.github.c0c0tier.dungeon_defenders.init.ModFluids.WELL_WATER
                    : com.github.c0c0tier.dungeon_defenders.init.ModFluids.MAP_WATER).block()),
                    id + " devient l'eau de map");
            helper.setBlock(new BlockPos(2, 2, 2), net.minecraft.world.level.block.Blocks.AIR);
        }
        helper.succeed();
    }

    // Enregistrement d'une map décorée (/dd_save_map) : ce qui dépasse la boîte d'origine est pris, agrandie du même
    // nombre de blocs des deux côtés, le marqueur d'arrivée revient dans la structure sans rester dans le monde.
    static void mapSaveCapture(GameTestHelper helper) {
        var level = helper.getLevel();
        // En hauteur : la marge balayée autour de la boîte ne doit rencontrer que ce que le test pose.
        BlockPos origin = new BlockPos(3, 20, 3);
        helper.setBlock(origin, net.minecraft.world.level.block.Blocks.STONE);
        helper.setBlock(new BlockPos(6, 24, 4), net.minecraft.world.level.block.Blocks.GOLD_BLOCK);
        BlockPos marker = new BlockPos(4, 21, 4);
        var template = new net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate();
        com.github.c0c0tier.dungeon_defenders.MapSaver.capture(level, template, helper.absolutePos(origin),
                new net.minecraft.core.Vec3i(3, 3, 3), helper.absolutePos(marker), 2);
        helper.assertValueEqual(template.getSize(), new net.minecraft.core.Vec3i(5, 5, 3), "taille agrandie");
        var settings = new net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings();
        var markers = template.filterBlocks(BlockPos.ZERO, settings, ModBlocks.PLAYER_SPAWN.get());
        helper.assertValueEqual(markers.size(), 1, "marqueur d'arrivée enregistré");
        helper.assertTrue(helper.getBlockState(marker).isAir(), "le marqueur ne reste pas dans le monde");
        helper.assertValueEqual(template.filterBlocks(BlockPos.ZERO, settings, net.minecraft.world.level.block.Blocks.GOLD_BLOCK).size(),
                1, "le bloc ajouté hors de la boîte est pris");
        helper.setBlock(origin, net.minecraft.world.level.block.Blocks.AIR);
        helper.setBlock(new BlockPos(6, 24, 4), net.minecraft.world.level.block.Blocks.AIR);
        helper.succeed();
    }

    // Ambreval : une tour figée ne fait plus rien ; des monstres nés en combat (éclosion, appel du boss) s'ajoutent au
    // total de la vague, et la vague suivante repart sans eux.
    static void ambrevalFreezeAndExtraEnemies(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, ModBlocks.SPIKE_BLOCKADE.get());
        var tower = helper.getBlockEntity(pos, com.github.c0c0tier.dungeon_defenders.block.entity.AbstractTowerBlockEntity.class);
        helper.assertFalse(tower.isDisabled(), "tour active");
        tower.freeze(level, 100);
        helper.assertTrue(tower.isFrozen() && tower.isDisabled(), "tour figée");
        tower.slowAttacks(2.0D, level.getGameTime() + 100);
        helper.assertValueEqual(tower.attackIntervalFactor(), 2.0D, "tour ralentie");

        level.setData(ModAttachments.GAME_PHASE, GamePhase.COMBAT.ordinal());
        PhaseTransitions.recomputeWaveEnemiesTotal(level);
        int before = level.getData(ModAttachments.WAVE_ENEMIES_TOTAL);
        PhaseTransitions.addWaveEnemies(level, 2);
        helper.assertValueEqual(level.getData(ModAttachments.WAVE_ENEMIES_TOTAL), before + 2, "monstres nés en combat");
        PhaseTransitions.recomputeWaveEnemiesTotal(level);
        helper.assertValueEqual(level.getData(ModAttachments.WAVE_ENEMIES_TOTAL), before + 2, "gardés au recalcul");
        PhaseTransitions.enterBuild(level);
        helper.assertValueEqual(level.getData(ModAttachments.WAVE_EXTRA_ENEMIES), 0, "remis à zéro à la vague suivante");
        helper.setBlock(pos, net.minecraft.world.level.block.Blocks.AIR);
        helper.succeed();
    }

    // Éditeur de maps : les noms deviennent des identifiants propres, la campagne est protégée, l'enregistrement dans une
    // map de campagne est refusé.
    static void mapEditorRules(GameTestHelper helper) {
        helper.assertValueEqual(com.github.c0c0tier.dungeon_defenders.MapEditorRules.userMapId("Mon Château d'été !").toString(),
                "mes_maps:map/mon_chateau_d_ete", "nom nettoyé");
        helper.assertTrue(com.github.c0c0tier.dungeon_defenders.MapEditorRules.userMapId("  ?! ") == null, "nom vide refusé");
        for (String id : List.of("dungeon_defenders:map/puits_a", "dungeon_defenders_ambreval:map/ambreval_01")) {
            helper.assertTrue(com.github.c0c0tier.dungeon_defenders.MapEditorRules.isCampaign(Identifier.parse(id)), id + " est de campagne");
        }
        for (String id : List.of("mes_maps:map/test", "dungeon_defenders_chemins:map/chemin_01")) {
            helper.assertFalse(com.github.c0c0tier.dungeon_defenders.MapEditorRules.isCampaign(Identifier.parse(id)), id + " est modifiable");
        }
        ServerLevel level = helper.getLevel();
        level.setData(ModAttachments.CURRENT_MAP, "dungeon_defenders:map/puits_a");
        try {
            com.github.c0c0tier.dungeon_defenders.MapSaver.save(level);
            helper.assertTrue(false, "l'enregistrement dans une map de campagne devait être refusé");
        } catch (com.github.c0c0tier.dungeon_defenders.MapSaver.Refused refused) {
            helper.assertValueEqual(refused.getMessage(), "campaign", "refus « campaign »");
        } finally {
            level.setData(ModAttachments.CURRENT_MAP, "");
        }
        helper.succeed();
    }

    // La Résinière : la Gouttière grandit à chaque nouveau monstre, la Racine-piège fige, la Bouture fait repousser une
    // tour voisine une fois par vague.
    static void resiniereTowers(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        level.setData(ModAttachments.GAME_PHASE, GamePhase.COMBAT.ordinal());

        BlockPos gutterPos = new BlockPos(1, 1, 1);
        helper.setBlock(gutterPos, ModBlocks.BLEEDING_GUTTER.get());
        var gutter = helper.getBlockEntity(gutterPos, com.github.c0c0tier.dungeon_defenders.block.entity.BleedingGutterBlockEntity.class);
        Zombie first = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(1, 1, 2));
        gutter.serverTick(level);
        helper.assertValueEqual(gutter.growth(), 1, "un cran par nouveau monstre");
        helper.assertTrue(first.getEffect(MobEffects.SLOWNESS) == null, "pas encore collante");
        first.discard();

        BlockPos trapPos = new BlockPos(5, 1, 1);
        helper.setBlock(trapPos, ModBlocks.ROOT_TRAP.get());
        Zombie trapped = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(5, 1, 2));
        helper.getBlockEntity(trapPos, com.github.c0c0tier.dungeon_defenders.block.entity.RootTrapBlockEntity.class).serverTick(level);
        helper.assertTrue(com.github.c0c0tier.dungeon_defenders.ambreval.AmberFreeze.isFrozen(trapped), "monstre figé par la racine");
        trapped.discard();

        BlockPos cuttingPos = new BlockPos(1, 1, 5);
        BlockPos wallPos = new BlockPos(3, 1, 5);
        helper.setBlock(cuttingPos, ModBlocks.CUTTING.get());
        helper.setBlock(wallPos, ModBlocks.SPIKE_BLOCKADE.get());
        var wall = helper.getBlockEntity(wallPos, AbstractTowerBlockEntity.class);
        wall.damage(wall.getMaxHealth());
        helper.assertValueEqual(wall.getHealth(), wall.getMaxHealth(), "la tour repousse à neuf");
        wall.damage(wall.getMaxHealth());
        helper.assertTrue(level.getBlockEntity(helper.absolutePos(wallPos)) == null || wall.isDying(), "une seule fois par vague");
        for (BlockPos pos : List.of(gutterPos, trapPos, cuttingPos, wallPos)) {
            helper.setBlock(pos, net.minecraft.world.level.block.Blocks.AIR);
        }
        helper.succeed();
    }

    // Import d'une map reçue (/dd_map importer) : noms de fichiers, et tri de ce qu'un fichier étranger peut contenir.
    static void mapShareImport(GameTestHelper helper) {
        var share = com.github.c0c0tier.dungeon_defenders.MapShare.class;
        helper.assertValueEqual(String.valueOf(com.github.c0c0tier.dungeon_defenders.MapShare.idOfFile("mon_pack__chateau.nbt")),
                "mon_pack:map/chateau", share.getSimpleName() + " : pack et map");
        helper.assertValueEqual(String.valueOf(com.github.c0c0tier.dungeon_defenders.MapShare.idOfFile("Mon Château (1).nbt")),
                "mes_maps:map/mon_ch_teau_1", "nom libre");
        helper.assertTrue(com.github.c0c0tier.dungeon_defenders.MapShare.idOfFile("..__x.nbt") == null, "pas de sortie de dossier");

        var tag = new net.minecraft.nbt.CompoundTag();
        var size = new net.minecraft.nbt.ListTag();
        for (int i = 0; i < 3; i++) {
            size.add(net.minecraft.nbt.IntTag.valueOf(2));
        }
        tag.put("size", size);
        var palette = new net.minecraft.nbt.ListTag();
        var command = new net.minecraft.nbt.CompoundTag();
        command.putString("Name", "minecraft:command_block");
        palette.add(command);
        tag.put("palette", palette);
        var block = new net.minecraft.nbt.CompoundTag();
        var pos = new net.minecraft.nbt.ListTag();
        for (int i = 0; i < 3; i++) {
            pos.add(net.minecraft.nbt.IntTag.valueOf(0));
        }
        block.put("pos", pos);
        block.putInt("state", 0);
        block.put("nbt", new net.minecraft.nbt.CompoundTag());
        var blocks = new net.minecraft.nbt.ListTag();
        blocks.add(block);
        tag.put("blocks", blocks);
        try {
            var sanitized = com.github.c0c0tier.dungeon_defenders.MapShare.sanitize(tag);
            helper.assertValueEqual(sanitized.removed(), 1, "bloc de commande retiré");
        } catch (com.github.c0c0tier.dungeon_defenders.MapShare.Refused refused) {
            helper.fail("fichier refusé : " + refused.getMessage());
        }
        helper.assertValueEqual(palette.getCompoundOrEmpty(0).getStringOr("Name", ""), "minecraft:air", "remplacé par du vide");
        helper.assertFalse(block.contains("nbt"), "sans son contenu");
        helper.succeed();
    }

    // Les liquides de décor des lieux : ils éclairent ou non, mais ne noient pas et ne passent pas pour de l'eau.
    static void decorLiquidsHarmless(GameTestHelper helper) {
        for (var liquid : List.of(com.github.c0c0tier.dungeon_defenders.init.ModFluids.MOLTEN_METAL,
                com.github.c0c0tier.dungeon_defenders.init.ModFluids.GREEN_POTION,
                com.github.c0c0tier.dungeon_defenders.init.ModFluids.AMBER,
                com.github.c0c0tier.dungeon_defenders.init.ModFluids.PURPLE_POTION)) {
            var state = liquid.block().defaultBlockState();
            helper.assertTrue(state.getFluidState().isSource(), liquid.block() + " : une source");
            helper.assertFalse(state.getFluidState().is(net.minecraft.tags.FluidTags.WATER), liquid.block() + " : pas de l'eau");
        }
        helper.assertValueEqual(com.github.c0c0tier.dungeon_defenders.init.ModFluids.MOLTEN_METAL.block().defaultBlockState()
                .getLightEmission(), 15, "lumière du métal fondu");
        helper.succeed();
    }

    // Un lieu à visiter : un seul marqueur d'arrivée, aucun spawner ni cristal d'Eternia (il resterait en Construction),
    // aucun objet au sol, et une eau enfermée : à côté et sous chaque bloc d'eau, de l'eau ou un bloc qui l'arrête.
    static void placesContent(GameTestHelper helper) {
        var level = helper.getLevel();
        var settings = new net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings();
        for (Identifier mapId : visitMaps().toList()) {
            String id = mapId.toString();
            var template = level.getStructureManager().get(mapId).orElse(null);
            helper.assertTrue(template != null, id + " : structure trouvée");
            helper.assertValueEqual(template.filterBlocks(BlockPos.ZERO, settings, ModBlocks.PLAYER_SPAWN.get()).size(), 1,
                    id + " : marqueur d'arrivée");
            helper.assertTrue(template.filterBlocks(BlockPos.ZERO, settings, ModBlocks.SPAWNER.get()).isEmpty(), id + " : aucun spawner");
            helper.assertTrue(template.filterBlocks(BlockPos.ZERO, settings, ModBlocks.ETERNIA_CRYSTAL.get()).isEmpty(),
                    id + " : aucun cristal");
            var tag = template.save(new net.minecraft.nbt.CompoundTag());
            helper.assertTrue(tag.getListOrEmpty("entities").compoundStream().noneMatch(
                    e -> e.getCompoundOrEmpty("nbt").getStringOr("id", "").equals("minecraft:item")), id + " : aucun objet au sol");
            var palette = tag.getListOrEmpty("palette");
            var states = new java.util.HashMap<BlockPos, net.minecraft.world.level.block.state.BlockState>();
            var lookup = level.holderLookup(net.minecraft.core.registries.Registries.BLOCK);
            tag.getListOrEmpty("blocks").compoundStream().forEach(block -> {
                var pos = block.getListOrEmpty("pos");
                states.put(new BlockPos(pos.getIntOr(0, 0), pos.getIntOr(1, 0), pos.getIntOr(2, 0)),
                        net.minecraft.nbt.NbtUtils.readBlockState(lookup, palette.getCompoundOrEmpty(block.getIntOr("state", 0))));
            });
            var leaks = new java.util.ArrayList<BlockPos>();
            states.forEach((pos, state) -> {
                if (!isLiquid(state)) {
                    return;
                }
                for (var side : new net.minecraft.core.Direction[] {net.minecraft.core.Direction.DOWN, net.minecraft.core.Direction.NORTH,
                        net.minecraft.core.Direction.SOUTH, net.minecraft.core.Direction.EAST, net.minecraft.core.Direction.WEST}) {
                    var next = states.get(pos.relative(side));
                    if (next == null || !isLiquid(next) && !next.blocksMotion()) {
                        leaks.add(pos);
                        return;
                    }
                }
            });
            helper.assertTrue(leaks.isEmpty(), id + " : l'eau peut s'échapper en " + leaks.stream().limit(5).toList()
                    + " (" + leaks.size() + " blocs)");
        }
        for (String id : CHEMINS) {
            var template = level.getStructureManager()
                    .get(Identifier.fromNamespaceAndPath("dungeon_defenders_chemins", "map/" + id)).orElse(null);
            helper.assertTrue(template != null, id + " : structure trouvée");
            helper.assertValueEqual(template.filterBlocks(BlockPos.ZERO, settings, ModBlocks.PLAYER_SPAWN.get()).size(), 1,
                    id + " : marqueur d'arrivée");
            helper.assertValueEqual(template.filterBlocks(BlockPos.ZERO, settings, ModBlocks.MAP_CONFIG.get()).size(), 1,
                    id + " : bloc de configuration");
            helper.assertTrue(!template.filterBlocks(BlockPos.ZERO, settings, ModBlocks.MANA_CHEST.get()).isEmpty(),
                    id + " : coffres de mana");
        }
        helper.succeed();
    }

    private static boolean isLiquid(net.minecraft.world.level.block.state.BlockState state) {
        String path = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        return path.equals("jardins_eau") || path.equals("puits_eau") || !state.getFluidState().isEmpty() && state.liquid();
    }

    // Les tours (et le cristal) sont dessinées par des modèles qui ne remplissent pas leur cube :
    // elles ne doivent pas cacher les faces des blocs voisins (noOcclusion dans ModBlocks).
    static void towerBlocksNoOcclusion(GameTestHelper helper) {
        for (TowerDefinition tower : TowerDefinition.values()) {
            helper.assertFalse(tower.block().defaultBlockState().canOcclude(),
                    "la tour " + tower.id() + " cache les faces de ses voisins");
        }
        helper.assertFalse(ModBlocks.ETERNIA_CRYSTAL.get().defaultBlockState().canOcclude(),
                "le cristal d'Eternia cache les faces de ses voisins");
        helper.assertFalse(ModBlocks.MANA_CHEST.get().defaultBlockState().canOcclude(),
                "le coffre de mana cache les faces de ses voisins");
        helper.succeed();
    }

    /**
     * L'archer elfe noir tire sur un joueur à distance au lieu de venir le frapper au corps à corps : avec un joueur à
     * 9 blocs, il reste loin de lui et lance des flèches.
     */
    static void atelierArcherRanged(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        // La zone de test est entourée de barrières invisibles, qui couperaient la vue : on dégage un couloir.
        for (BlockPos pos : BlockPos.betweenClosed(new BlockPos(0, 0, 0), new BlockPos(3, 0, 12))) {
            helper.setBlock(pos, net.minecraft.world.level.block.Blocks.STONE);
        }
        for (BlockPos pos : BlockPos.betweenClosed(new BlockPos(0, 1, 0), new BlockPos(3, 3, 12))) {
            helper.setBlock(pos, net.minecraft.world.level.block.Blocks.AIR);
        }
        var archerType = com.github.c0c0tier.dungeon_defenders.atelier.AtelierEntities.types().get("dark_elf_archer");
        helper.assertTrue(archerType != null, "archer chargé");
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.snapTo(Vec3.atBottomCenterOf(helper.absolutePos(new BlockPos(1, 1, 11))));
        var archer = helper.spawn(archerType.get(), new BlockPos(1, 1, 2));
        archer.setTarget(player);
        AtomicInteger arrows = new AtomicInteger();
        AtomicInteger closest = new AtomicInteger(Integer.MAX_VALUE);
        helper.onEachTick(() -> {
            if (archer.getTarget() != player) {
                archer.setTarget(player);
            }
            closest.set(Math.min(closest.get(), (int) Math.floor(archer.distanceTo(player))));
            arrows.set(Math.max(arrows.get(), level.getEntitiesOfClass(
                    com.github.c0c0tier.dungeon_defenders.atelier.AtelierProjectile.class,
                    new net.minecraft.world.phys.AABB(helper.absolutePos(new BlockPos(0, 0, 0))).inflate(16)).size()));
        });
        helper.runAfterDelay(70, () -> {
            helper.assertTrue(arrows.get() > 0, "l'archer a tiré une flèche sur le joueur (cible "
                    + archer.getTarget() + ", distance " + archer.distanceTo(player) + ", vue "
                    + archer.getSensing().hasLineOfSight(player) + ", buts actifs "
                    + archer.goalSelector.getAvailableGoals().stream().filter(g -> g.isRunning())
                            .map(g -> g.getGoal().getClass().getSimpleName()).toList()
                    + ", noAi " + archer.isNoAi() + ")");
            helper.assertTrue(closest.get() >= 4, "l'archer est resté à distance (au plus près : " + closest.get() + " blocs)");
            archer.discard();
            helper.succeed();
        });
    }

    /**
     * Un monstre tombé dans une fosse d'où il ne peut plus rejoindre le cristal meurt au bout d'une dizaine de secondes
     * (SeekEterniaCrystalGoal), pour que la vague puisse finir.
     */
    static void trappedMonsterDies(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        for (BlockPos pos : BlockPos.betweenClosed(new BlockPos(0, 0, 0), new BlockPos(4, 4, 4))) {
            helper.setBlock(pos, net.minecraft.world.level.block.Blocks.AIR);
        }
        for (BlockPos pos : BlockPos.betweenClosed(new BlockPos(0, 0, 0), new BlockPos(2, 4, 2))) {
            helper.setBlock(pos, net.minecraft.world.level.block.Blocks.STONE);
        }
        helper.setBlock(new BlockPos(1, 1, 1), net.minecraft.world.level.block.Blocks.AIR);
        helper.setBlock(new BlockPos(1, 2, 1), net.minecraft.world.level.block.Blocks.AIR);
        helper.setBlock(new BlockPos(1, 3, 1), net.minecraft.world.level.block.Blocks.AIR);
        BlockPos crystal = helper.absolutePos(new BlockPos(4, 1, 4));
        level.setData(ModAttachments.CRYSTAL_POS, crystal);
        Zombie zombie = helper.spawn(EntityType.ZOMBIE, new BlockPos(1, 1, 1));
        zombie.goalSelector.removeAllGoals(goal -> true);
        zombie.targetSelector.removeAllGoals(goal -> true);
        zombie.goalSelector.addGoal(0, new com.github.c0c0tier.dungeon_defenders.entity.ai.SeekEterniaCrystalGoal(zombie));
        helper.succeedWhen(() -> {
            helper.assertTrue(!zombie.isAlive(), "le monstre piégé est mort");
            if (crystal.equals(level.getData(ModAttachments.CRYSTAL_POS))) {
                level.removeData(ModAttachments.CRYSTAL_POS);
            }
        });
    }

    /**
     * Armes de héros : chaque héros a la sienne ; changer de héros retire l'ancienne et donne la
     * nouvelle, en un seul exemplaire ; le Pistolet à rivets blesse le monstre visé ; le bonus de
     * niveau (+5 % par niveau) s'applique ; la Sacoche de fioles blesse une zone mais pas un
     * monstre éloigné ; le Bâton ralentit.
     */
    static void heroWeapons(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);

        java.util.Set<Item> weapons = new java.util.HashSet<>();
        for (HeroDefinition hero : HeroDefinition.values()) {
            helper.assertTrue(weapons.add(hero.weapon()), "arme propre à " + hero.id());
            helper.assertTrue(HeroWeapons.isHeroWeapon(hero.weapon()), "arme reconnue pour " + hero.id());
        }

        player.setData(ModAttachments.HERO, HeroDefinition.ENGINEER.ordinal());
        HeroWeapons.ensure(player);
        for (net.minecraft.world.entity.EquipmentSlot slot : List.of(net.minecraft.world.entity.EquipmentSlot.HEAD, net.minecraft.world.entity.EquipmentSlot.CHEST,
                net.minecraft.world.entity.EquipmentSlot.LEGS, net.minecraft.world.entity.EquipmentSlot.FEET)) {
            var worn = player.getItemBySlot(slot).get(net.minecraft.core.component.DataComponents.EQUIPPABLE);
            helper.assertTrue(worn != null && worn.assetId().map(key -> key.identifier().getPath().equals("engineer")).orElse(false),
                    "tenue de l'Ingénieur sur " + slot);
        }
        player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD, net.minecraft.world.item.ItemStack.EMPTY);
        HeroWeapons.ensure(player);
        helper.assertFalse(player.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.HEAD).isEmpty(), "casque rendu");
        helper.assertValueEqual(player.getInventory().countItem(ModBlocks.ENGINEER_RIVET_GUN.get()), 1, "arme de l'Ingénieur donnée");
        player.setData(ModAttachments.HERO, HeroDefinition.ALCHEMIST.ordinal());
        HeroWeapons.ensure(player);
        HeroWeapons.ensure(player);
        helper.assertValueEqual(player.getInventory().countItem(ModBlocks.ENGINEER_RIVET_GUN.get()), 0, "ancienne arme retirée");
        helper.assertValueEqual(player.getInventory().countItem(ModBlocks.ALCHEMIST_FLASKS.get()), 1, "nouvelle arme en un seul exemplaire");

        // Le joueur regarde vers +z (lacet 0), à hauteur d'homme ; les monstres sont devant lui.
        Vec3 stand = helper.absoluteVec(new Vec3(2.5D, 1.0D, 2.5D));
        player.setPos(stand.x, stand.y, stand.z);
        player.setYRot(0.0F);
        // Le regard d'un être vivant suit la rotation de sa TÊTE, laissée quelconque sur un
        // joueur factice : sans cette ligne le tir part de travers et le test échoue une fois
        // sur deux.
        player.setYHeadRot(0.0F);
        player.setXRot(0.0F);
        BlockPos front = new BlockPos(2, 1, 7);
        // La zone de test est entourée de barrières invisibles, qui arrêteraient le tir comme
        // n'importe quel bloc : on dégage un couloir devant le joueur.
        for (BlockPos pos : BlockPos.betweenClosed(new BlockPos(1, 1, 0), new BlockPos(4, 3, 16))) {
            helper.setBlock(pos, net.minecraft.world.level.block.Blocks.AIR);
        }

        HeroWeaponItem rivetGun = ModBlocks.ENGINEER_RIVET_GUN.get();
        Zombie target = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, front);
        flyOut(rivetGun.fire(level, player));
        float baseLoss = target.getMaxHealth() - target.getHealth();
        helper.assertTrue(baseLoss > 0.0F, "le Pistolet à rivets blesse le monstre visé");
        target.discard();

        player.setData(ModAttachments.LEVEL, 5);
        Zombie second = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, front);
        flyOut(rivetGun.fire(level, player));
        float boostedLoss = second.getMaxHealth() - second.getHealth();
        helper.assertTrue(Math.abs(boostedLoss - baseLoss * 1.2F) < 0.01F,
                "niveau 5 : " + boostedLoss + " PV perdus, attendu 1,2 x " + baseLoss);
        second.discard();
        player.setData(ModAttachments.LEVEL, 1);

        Zombie center = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, front);
        Zombie beside = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(3, 1, 8));
        Zombie away = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(2, 1, 14));
        flyOut(ModBlocks.ALCHEMIST_FLASKS.get().fire(level, player));
        helper.assertTrue(center.getHealth() < center.getMaxHealth(), "fiole : monstre visé blessé");
        helper.assertTrue(beside.getHealth() < beside.getMaxHealth(), "fiole : voisin blessé (zone)");
        helper.assertValueEqual(away.getHealth(), away.getMaxHealth(), "fiole : monstre éloigné épargné");
        center.discard();
        beside.discard();
        away.discard();

        Zombie slowed = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, front);
        flyOut(ModBlocks.GEOMANCER_STAFF.get().fire(level, player));
        helper.assertTrue(slowed.getHealth() < slowed.getMaxHealth(), "bâton : monstre blessé");
        helper.assertTrue(slowed.hasEffect(MobEffects.SLOWNESS), "bâton : monstre ralenti");
        slowed.discard();
        helper.succeed();
    }

    /**
     * Caractéristiques : un point par niveau au-delà du premier ; la Vitalité augmente les PV
     * max, la Puissance les dégâts du joueur (en plus du bonus de niveau), la Rapidité la
     * vitesse ; plus de point, plus de dépense ; tout reprendre rend les points et retire les
     * bonus. La Maîtrise des tours du poseur multiplie les dégâts d'une tour, jamais sous x1.
     */
    static void heroStatPoints(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        float baseHealth = player.getMaxHealth();
        double baseSpeed = player.getAttributeValue(Attributes.MOVEMENT_SPEED);

        helper.assertValueEqual(HeroStat.available(player), 0, "aucun point au niveau 1");
        helper.assertFalse(HeroStat.VITALITY.spend(player), "pas de dépense sans point");

        player.setData(ModAttachments.LEVEL, 5);
        helper.assertValueEqual(HeroStat.available(player), 4, "quatre points au niveau 5");
        helper.assertTrue(HeroStat.VITALITY.spend(player), "premier point de Vitalité");
        helper.assertTrue(HeroStat.VITALITY.spend(player), "second point de Vitalité");
        helper.assertTrue(HeroStat.POWER.spend(player), "point de Puissance");
        helper.assertTrue(HeroStat.SWIFTNESS.spend(player), "point de Rapidité");
        helper.assertFalse(HeroStat.TOWER_MASTERY.spend(player), "plus de point à dépenser");
        helper.assertValueEqual(HeroStat.available(player), 0, "tous les points dépensés");

        helper.assertValueEqual(player.getMaxHealth(), baseHealth + 4.0F, "Vitalité : +2 PV max par point");
        helper.assertTrue(Math.abs(player.getAttributeValue(Attributes.MOVEMENT_SPEED) - baseSpeed * 1.02D) < 1.0E-9D,
                "Rapidité : +2 % de vitesse par point");
        // Niveau 5 : x1,20 ; un point de Puissance : x1,03.
        helper.assertTrue(Math.abs(ModEvents.playerDamageMultiplier(player) - 1.2D * 1.03D) < 1.0E-9D,
                "Puissance multipliée au bonus de niveau");

        HeroStat.reset(player);
        helper.assertValueEqual(HeroStat.available(player), 4, "points rendus");
        helper.assertValueEqual(player.getMaxHealth(), baseHealth, "PV max revenus à la normale");
        helper.assertTrue(Math.abs(ModEvents.playerDamageMultiplier(player) - 1.2D) < 1.0E-9D, "Puissance retirée");

        BlockPos pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, ModBlocks.SPIKE_BLOCKADE.get());
        AbstractTowerBlockEntity tower = helper.getBlockEntity(pos, AbstractTowerBlockEntity.class);
        tower.setOwnerBonus(1.3D);
        helper.assertValueEqual(tower.damageMultiplier(), 1.3D, "Maîtrise des tours du poseur");
        tower.setOwnerBonus(0.5D);
        helper.assertValueEqual(tower.damageMultiplier(), 1.0D, "jamais sous x1");
        helper.succeed();
    }

    /**
     * Génération du butin : une arme a toujours un bonus de dégâts et exactement le nombre de
     * bonus secondaires de sa rareté ; elle est plus forte à une vague avancée ; elle survit à
     * l'aller-retour vers un objet au sol ; l'objet posé ne se ramasse pas en marchant dessus.
     */
    static void lootGeneration(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        RandomSource random = RandomSource.create(42L);

        for (LootRarity rarity : LootRarity.values()) {
            for (int i = 0; i < 20; i++) {
                LootWeapon weapon = LootGenerator.roll(random, HeroDefinition.ENGINEER, rarity, 1);
                helper.assertTrue(weapon.damage() > 0.0D, "bonus de dégâts présent (" + rarity + ")");
                helper.assertValueEqual(weapon.heroDefinition(), HeroDefinition.ENGINEER, "héros de l'arme");
                helper.assertValueEqual(weapon.lootRarity(), rarity, "rareté de l'arme");
                int secondaries = (weapon.health() > 0.0D ? 1 : 0) + (weapon.speed() > 0.0D ? 1 : 0)
                        + (weapon.towerDamage() > 0.0D ? 1 : 0);
                helper.assertValueEqual(secondaries, rarity.secondaryBonuses(), "bonus secondaires (" + rarity + ")");
                helper.assertValueEqual(weapon.statLines().size(), 1 + rarity.secondaryBonuses(), "lignes affichées");
            }
        }

        // Vague 21 : force doublée (+5 % par vague). Le minimum possible y dépasse le maximum de
        // la vague 1 pour une même rareté (0,04 x 2 = 0,08).
        LootWeapon late = LootGenerator.roll(random, HeroDefinition.SQUIRE, LootRarity.COMMON, 21);
        helper.assertTrue(late.damage() >= 0.08D, "butin plus fort à une vague avancée : " + late.damage());

        LootWeapon original = LootGenerator.roll(random, HeroDefinition.GEOMANCER, LootRarity.LEGENDARY, 3);
        helper.assertValueEqual(LootWeapon.fromStack(original.toStack()).orElse(null), original, "aller-retour par l'objet au sol");
        helper.assertTrue(LootWeapon.fromStack(new ItemStack(ModBlocks.SQUIRE_SWORD.get())).isEmpty(),
                "une arme de base n'est pas du butin");

        ItemEntity dropped = LootGenerator.drop(level, helper.absoluteVec(new Vec3(1.5D, 1.0D, 1.5D)), original);
        helper.assertTrue(dropped.hasPickUpDelay(), "le butin ne se ramasse pas en marchant dessus");
        dropped.discard();
        helper.succeed();
    }

    /**
     * Équipement : ranger et équiper un objet au sol (trop loin : refusé) ; équiper remplace
     * l'arme en place, qui part dans l'inventaire ; l'arme d'un autre héros se range mais ne
     * s'équipe pas ; les bonus s'appliquent (dégâts, PV max, tours) ; chaque héros garde son
     * arme équipée ; échange depuis l'inventaire, déséquiper, détruire ; inventaire plein.
     */
    static void lootEquipment(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        Vec3 stand = helper.absoluteVec(new Vec3(1.5D, 1.0D, 1.5D));
        player.setPos(stand.x, stand.y, stand.z);
        player.setData(ModAttachments.HERO, HeroDefinition.ALCHEMIST.ordinal());
        float baseHealth = player.getMaxHealth();

        LootWeapon first = new LootWeapon(HeroDefinition.ALCHEMIST.id(), LootRarity.RARE.name(), 0.10D, 4.0D, 0.0D, 0.05D);
        LootWeapon second = new LootWeapon(HeroDefinition.ALCHEMIST.id(), LootRarity.EPIC.name(), 0.20D, 0.0D, 0.0D, 0.0D);
        LootWeapon foreign = new LootWeapon(HeroDefinition.ENGINEER.id(), LootRarity.COMMON.name(), 0.05D, 0.0D, 0.0D, 0.0D);

        ItemEntity far = LootGenerator.drop(level, stand.add(0.0D, 0.0D, 8.0D), first);
        helper.assertFalse(Equipment.pickUp(player, far, false), "objet trop loin : refusé");
        helper.assertTrue(far.isAlive(), "l'objet trop loin reste au sol");
        far.discard();

        ItemEntity onGround = LootGenerator.drop(level, stand, first);
        helper.assertTrue(Equipment.pickUp(player, onGround, true), "équiper directement depuis le sol");
        helper.assertFalse(onGround.isAlive(), "l'objet ramassé disparaît");
        helper.assertValueEqual(Equipment.equipped(player), first, "arme équipée");
        helper.assertValueEqual(Equipment.inventory(player).size(), 0, "rien dans l'inventaire");
        helper.assertValueEqual(Equipment.damageMultiplier(player), 1.10D, "bonus de dégâts de l'arme");
        helper.assertValueEqual(Equipment.towerDamageBonus(player), 0.05D, "bonus aux tours de l'arme");
        helper.assertValueEqual(player.getMaxHealth(), baseHealth + 4.0F, "PV max de l'arme");

        ItemEntity better = LootGenerator.drop(level, stand, second);
        helper.assertTrue(Equipment.pickUp(player, better, true), "équiper une seconde arme");
        helper.assertValueEqual(Equipment.equipped(player), second, "la nouvelle arme remplace l'ancienne");
        helper.assertValueEqual(Equipment.inventory(player), List.of(first), "l'ancienne part dans l'inventaire");
        helper.assertValueEqual(player.getMaxHealth(), baseHealth, "les PV de l'ancienne arme sont retirés");

        ItemEntity other = LootGenerator.drop(level, stand, foreign);
        helper.assertFalse(Equipment.pickUp(player, other, true), "arme d'un autre héros : pas équipable");
        helper.assertTrue(other.isAlive(), "elle reste au sol");
        helper.assertTrue(Equipment.pickUp(player, other, false), "mais elle se range");
        helper.assertValueEqual(Equipment.inventory(player), List.of(first, foreign), "inventaire après rangement");

        // Chaque héros a sa propre arme équipée.
        player.setData(ModAttachments.HERO, HeroDefinition.ENGINEER.ordinal());
        helper.assertTrue(Equipment.equipped(player) == null, "l'Ingénieur n'a pas d'arme de butin");
        helper.assertTrue(Equipment.equipFromInventory(player, 1), "l'Ingénieur équipe la sienne depuis l'inventaire");
        helper.assertValueEqual(Equipment.inventory(player), List.of(first), "la case équipée est retirée de l'inventaire");
        player.setData(ModAttachments.HERO, HeroDefinition.ALCHEMIST.ordinal());
        helper.assertValueEqual(Equipment.equipped(player), second, "l'Alchimiste a gardé la sienne");

        helper.assertTrue(Equipment.equipFromInventory(player, 0), "échange avec une case de l'inventaire");
        helper.assertValueEqual(Equipment.equipped(player), first, "arme échangée");
        helper.assertValueEqual(Equipment.inventory(player), List.of(second), "l'ancienne a pris la case");
        helper.assertTrue(Equipment.unequip(player), "déséquiper");
        helper.assertTrue(Equipment.equipped(player) == null, "plus d'arme de butin");
        helper.assertValueEqual(Equipment.damageMultiplier(player), 1.0D, "plus de bonus");
        helper.assertValueEqual(Equipment.inventory(player).size(), 2, "l'arme déséquipée est rangée");
        helper.assertTrue(Equipment.discard(player, 0), "détruire une case");
        helper.assertFalse(Equipment.discard(player, 5), "case inexistante");
        helper.assertValueEqual(Equipment.inventory(player).size(), 1, "inventaire après destruction");

        while (Equipment.inventory(player).size() < Equipment.CAPACITY) {
            Equipment.store(player, foreign);
        }
        helper.assertFalse(Equipment.store(player, foreign), "inventaire plein : refusé");
        helper.assertValueEqual(Equipment.inventory(player).size(), Equipment.CAPACITY, "capacité respectée");
        helper.succeed();
    }

    private static SpawnerBlockEntity.SpawnEntry parseEntry(GameTestHelper helper, Tag enemy) {
        CompoundTag tag = new CompoundTag();
        tag.put("Enemy", enemy);
        tag.putInt("BaseCount", 5);
        tag.putInt("Spawned", 0);
        tag.putInt("Accumulator", 0);
        tag.putInt("EffectiveTotal", 5);
        return SpawnerBlockEntity.SpawnEntry.CODEC.parse(NbtOps.INSTANCE, tag).getOrThrow();
    }

    /**
     * Chaque monstre de l'Atelier chargé (doc/ATELIER.md), sans rien de propre à un monstre : il apparaît en
     * AtelierMonster (donc Monster, ce que visent les tours), avec les PV, dégâts et vitesse de sa fiche, il reçoit l'IA
     * de vague de Dungeon Defenders (celle de son enemy/<id>.json, sinon la mêlée par défaut), et son coup ne tombe
     * qu'à l'impact de son animation « attack », puis pas de second coup avant la fin de l'animation. Sans monstre
     * chargé, rien à vérifier.
     */
    static void atelierMonsters(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        List<AtelierMonster> spawned = new ArrayList<>();
        Map<AtelierMonster, AtomicInteger> hits = new HashMap<>();
        Map<AtelierMonster, Integer> expectedTicks = new HashMap<>();
        for (Map.Entry<String, FicheMonstre> entry : Atelier.monstres().entrySet()) {
            FicheMonstre fiche = entry.getValue();
            EntityType<AtelierMonster> type = AtelierEntities.types().get(entry.getKey()).get();
            Entity entity = type.spawn(level, helper.absolutePos(new BlockPos(1, 1, 1)), EntitySpawnReason.COMMAND);
            helper.assertTrue(entity instanceof AtelierMonster, fiche.id() + " apparaît en AtelierMonster");
            AtelierMonster monster = (AtelierMonster) entity;
            monster.setNoAi(true);
            helper.assertValueEqual(monster.fiche(), fiche, fiche.id() + " : fiche retrouvée par son type");
            EnemyDefinition definition = EnemyRegistry.definitionFor(type).orElse(null);
            if (definition == null || definition.maxHealth().isEmpty()) {
                helper.assertValueEqual(monster.getMaxHealth(), fiche.stats().pv(), fiche.id() + " : PV de la fiche");
            }
            helper.assertValueEqual((float) monster.getAttributeValue(Attributes.ATTACK_DAMAGE), fiche.stats().degats(),
                    fiche.id() + " : dégâts de la fiche");
            helper.assertTrue(monster.goalSelector.getAvailableGoals().stream().anyMatch(goal ->
                            goal.getGoal() instanceof AttackPriorityTargetGoal || goal.getGoal() instanceof RangedAttackEterniaCrystalGoal),
                    fiche.id() + " : IA de vague reçue");

            AtomicInteger counter = new AtomicInteger();
            helper.assertTrue(monster.beginAttack(counter::incrementAndGet), fiche.id() + " : premier coup lancé");
            helper.assertFalse(monster.beginAttack(counter::incrementAndGet), fiche.id() + " : pas de second coup pendant le premier");
            // Le kamikaze frappe avec son rôle d'explosion (Capacites).
            Optional<String> attack = fiche.animation(Atelier.capacites(fiche.id()).explosion()
                    .map(com.github.c0c0tier.dungeon_defenders.atelier.Capacites.Explosion::role).orElse("attack"));
            if (attack.isPresent()) {
                helper.assertValueEqual(counter.get(), 0, fiche.id() + " : les dégâts attendent l'impact");
                expectedTicks.put(monster, 4 + Math.round(Atelier.impact(fiche.id(), attack.get()).secondes() * 20.0F));
            } else {
                helper.assertValueEqual(counter.get(), 1, fiche.id() + " : sans animation, le coup tombe tout de suite");
                expectedTicks.put(monster, 0);
            }
            spawned.add(monster);
            hits.put(monster, counter);

            // Le lien avec les vagues : son enemy/<id>.json (écrit par l'Atelier) le fait apparaître comme le ferait un
            // spawner de map, marqué de son identité d'ennemi (XP, score, total de vague).
            if (definition != null) {
                Identifier enemyId = EnemyRegistry.idFor(type).orElseThrow();
                Entity wave = definition.spawn(level, enemyId, helper.absolutePos(new BlockPos(1, 1, 1)));
                helper.assertTrue(wave instanceof AtelierMonster, fiche.id() + " : apparaît dans une vague");
                helper.assertValueEqual(EnemyRegistry.idFor(wave), Optional.of(enemyId), fiche.id() + " : identité d'ennemi");
                wave.discard();
            }
        }
        int longest = expectedTicks.values().stream().max(Integer::compare).orElse(0);
        helper.runAfterDelay(longest + 2, () -> {
            for (AtelierMonster monster : spawned) {
                helper.assertValueEqual(hits.get(monster).get(), 1, monster.fiche().id() + " : un seul coup, tombé à l'impact");
                monster.discard();
            }
            helper.succeed();
        });
    }

    /**
     * Chaque objet et chaque bloc de l'Atelier chargé (doc/ATELIER.md) est enregistré avec les réglages de sa fiche : pile,
     * rareté, nourriture ; dureté, lumière, outil requis, et pour un bloc {@code modele}, une forme qui suit ses boîtes.
     * Sans fiche chargée, rien à vérifier.
     */
    static void atelierItemsAndBlocks(GameTestHelper helper) {
        for (FicheObjet objet : Atelier.objets().values()) {
            Item item = BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath(DungeonDefendersMod.MODID, objet.id()));
            helper.assertTrue(item != Items.AIR, objet.id() + " : objet enregistré");
            ItemStack stack = new ItemStack(item);
            helper.assertValueEqual(stack.getMaxStackSize(), objet.pile(), objet.id() + " : taille de pile");
            helper.assertValueEqual(stack.getRarity(), objet.rarete().rarity, objet.id() + " : rareté");
            helper.assertValueEqual(stack.has(DataComponents.FOOD), objet.nourriture().isPresent(), objet.id() + " : nourriture");
        }
        BlockPos pos = new BlockPos(1, 1, 1);
        for (FicheBloc bloc : Atelier.blocs().values()) {
            Identifier id = Identifier.fromNamespaceAndPath(DungeonDefendersMod.MODID, bloc.id());
            Block block = BuiltInRegistries.BLOCK.getValue(id);
            helper.assertTrue(block != Blocks.AIR, bloc.id() + " : bloc enregistré");
            helper.assertTrue(BuiltInRegistries.ITEM.getValue(id) != Items.AIR, bloc.id() + " : son objet est enregistré");
            helper.setBlock(pos, block);
            BlockState state = helper.getBlockState(pos);
            helper.assertValueEqual(state.getDestroySpeed(helper.getLevel(), helper.absolutePos(pos)), bloc.durete(), bloc.id() + " : dureté");
            helper.assertValueEqual(state.getLightEmission(), bloc.lumiere(), bloc.id() + " : lumière");
            helper.assertValueEqual(state.requiresCorrectToolForDrops(), bloc.niveau() != FicheBloc.Niveau.AUCUN, bloc.id() + " : outil requis");
            if (bloc.type() != FicheBloc.Type.SIMPLE) {
                Class<? extends Block> attendue = switch (bloc.type()) {
                    case PORTE -> DoorBlock.class;
                    case TRAPPE -> TrapDoorBlock.class;
                    case ESCALIER -> StairBlock.class;
                    case DALLE -> SlabBlock.class;
                    case BARRIERE -> FenceBlock.class;
                    case PORTILLON -> FenceGateBlock.class;
                    case SIMPLE -> Block.class;
                };
                helper.assertTrue(attendue.isInstance(block), bloc.id() + " : " + bloc.type().getSerializedName() + " vanilla");
            } else if (bloc.orientation() == FicheBloc.Orientation.AXE) {
                helper.assertTrue(block instanceof RotatedPillarBlock, bloc.id() + " : dans un axe, comme une bûche");
            } else if (bloc.modele() && !Atelier.parties(bloc.id()).isEmpty()) {
                // Sur plusieurs blocs (la cheminée) : un état par partie, l'ancrage (0) porte le modèle.
                helper.assertTrue(block instanceof com.github.c0c0tier.dungeon_defenders.atelier.BlocMultiple,
                        bloc.id() + " : bloc sur plusieurs blocs");
                helper.assertTrue(block.getStateDefinition().getProperty("partie") != null, bloc.id() + " : état partie");
            } else if (bloc.modele()) {
                helper.assertTrue(block instanceof BlocModele, bloc.id() + " : bloc modèle");
                if (bloc.orientation() == FicheBloc.Orientation.HORIZONTALE) {
                    helper.assertTrue(block instanceof BlocModeleOriente, bloc.id() + " : se tourne vers le joueur");
                    // Tourné vers l'est (un quart de tour horaire) : (x, z) -> (16 - z, x).
                    helper.setBlock(pos, state.setValue(BlocModeleOriente.FACING, Direction.EAST));
                    AABB est = helper.getBlockState(pos).getShape(helper.getLevel(), helper.absolutePos(pos)).bounds();
                    double minX = Atelier.forme(bloc.id()).stream().mapToDouble(b -> 16 - b[5]).min().orElseThrow() / 16.0D;
                    double maxX = Atelier.forme(bloc.id()).stream().mapToDouble(b -> 16 - b[2]).max().orElseThrow() / 16.0D;
                    helper.assertTrue(Math.abs(est.minX - minX) < 1.0E-6 && Math.abs(est.maxX - maxX) < 1.0E-6,
                            bloc.id() + " : la forme tourne avec le bloc");
                    helper.setBlock(pos, state);
                }
                AABB bounds = state.getShape(helper.getLevel(), helper.absolutePos(pos)).bounds();
                double minY = Atelier.forme(bloc.id()).stream().mapToDouble(b -> b[1]).min().orElseThrow() / 16.0D;
                double maxY = Atelier.forme(bloc.id()).stream().mapToDouble(b -> b[4]).max().orElseThrow() / 16.0D;
                helper.assertTrue(Math.abs(bounds.minY - minY) < 1.0E-6 && Math.abs(bounds.maxY - maxY) < 1.0E-6,
                        bloc.id() + " : la forme suit ses boîtes");
                // « collision »: false dans sa forme : sélectionnable, mais on passe au travers (monstres compris).
                boolean traversable = state.getCollisionShape(helper.getLevel(), helper.absolutePos(pos)).isEmpty();
                helper.assertTrue(traversable == Atelier.sansCollision(bloc.id()), bloc.id() + " : collision "
                        + (Atelier.sansCollision(bloc.id()) ? "absente attendue" : "attendue"));
            }
            helper.setBlock(pos, Blocks.AIR);
        }
        helper.succeed();
    }
}
