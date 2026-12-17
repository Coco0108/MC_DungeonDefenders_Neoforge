package com.github.c0c0tier.dungeon_defenders;

import com.github.c0c0tier.dungeon_defenders.block.entity.BouncerBlockadeBlockEntity;
import com.github.c0c0tier.dungeon_defenders.block.entity.BowlingBallTurretBlockEntity;
import com.github.c0c0tier.dungeon_defenders.block.entity.EterniaCrystalBlockEntity;
import com.github.c0c0tier.dungeon_defenders.block.entity.HarpoonTurretBlockEntity;
import com.github.c0c0tier.dungeon_defenders.block.entity.ManaChestBlockEntity;
import com.github.c0c0tier.dungeon_defenders.block.entity.MapConfigBlockEntity;
import com.github.c0c0tier.dungeon_defenders.block.entity.FrostStillBlockEntity;
import com.github.c0c0tier.dungeon_defenders.block.entity.AcidSprayerBlockEntity;
import com.github.c0c0tier.dungeon_defenders.block.entity.VolatileVatBlockEntity;
import com.github.c0c0tier.dungeon_defenders.block.entity.CatalystPylonBlockEntity;
import com.github.c0c0tier.dungeon_defenders.block.entity.ManaCondenserBlockEntity;
import com.github.c0c0tier.dungeon_defenders.block.entity.FlaskLauncherBlockEntity;
import com.github.c0c0tier.dungeon_defenders.block.entity.IronBarricadeBlockEntity;
import com.github.c0c0tier.dungeon_defenders.block.entity.RepeaterTurretBlockEntity;
import com.github.c0c0tier.dungeon_defenders.block.entity.LongshotTurretBlockEntity;
import com.github.c0c0tier.dungeon_defenders.block.entity.MagnetCoilBlockEntity;
import com.github.c0c0tier.dungeon_defenders.block.entity.RepairStationBlockEntity;
import com.github.c0c0tier.dungeon_defenders.block.entity.PistonSlammerBlockEntity;
import com.github.c0c0tier.dungeon_defenders.block.entity.ThornHedgeBlockEntity;
import com.github.c0c0tier.dungeon_defenders.block.entity.MudTotemBlockEntity;
import com.github.c0c0tier.dungeon_defenders.block.entity.GeyserBlockEntity;
import com.github.c0c0tier.dungeon_defenders.block.entity.BoulderThrowerBlockEntity;
import com.github.c0c0tier.dungeon_defenders.block.entity.CrystalSpireBlockEntity;
import com.github.c0c0tier.dungeon_defenders.block.entity.LifestoneBlockEntity;
import com.github.c0c0tier.dungeon_defenders.block.entity.MortarTurretBlockEntity;
import com.github.c0c0tier.dungeon_defenders.block.entity.SliceNDiceBlockadeBlockEntity;
import com.github.c0c0tier.dungeon_defenders.block.entity.SpawnerBlockEntity;
import com.github.c0c0tier.dungeon_defenders.block.entity.SpikeBlockadeBlockEntity;
import com.github.c0c0tier.dungeon_defenders.block.entity.TrainingDummyBlockEntity;
import com.github.c0c0tier.dungeon_defenders.entity.TrainingDummyEntity;
import com.github.c0c0tier.dungeon_defenders.init.ModAttachments;
import com.github.c0c0tier.dungeon_defenders.init.ModBlocks;
import com.github.c0c0tier.dungeon_defenders.init.ModFluids;
import com.github.c0c0tier.dungeon_defenders.init.ModChunkTickets;
import com.github.c0c0tier.dungeon_defenders.init.ModEntities;
import com.github.c0c0tier.dungeon_defenders.init.ModMenus;
import com.mojang.logging.LogUtils;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import com.github.c0c0tier.dungeon_defenders.atelier.AtelierEntities;
import com.github.c0c0tier.dungeon_defenders.atelier.AtelierLoader;
import com.github.c0c0tier.dungeon_defenders.atelier.AtelierObjets;
import com.github.c0c0tier.dungeon_defenders.atelier.AtelierSounds;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.slf4j.Logger;

@Mod(DungeonDefendersMod.MODID)
public class DungeonDefendersMod {
    public static final String MODID = "dungeon_defenders";
    private static final Logger LOGGER = LogUtils.getLogger();

    // 1. Déclarations des Registres (On garde uniquement ce qui n'est pas dans ModBlocks)
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, MODID);
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);

    // 2. Le Block Entity (Il fait référence au bloc stocké dans ModBlocks pour casser la boucle)
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<EterniaCrystalBlockEntity>> ETERNIA_CRYSTAL_BE =
            BLOCK_ENTITIES.register("eternia_crystal", () -> new BlockEntityType<>(
                    EterniaCrystalBlockEntity::new,
                    ModBlocks.ETERNIA_CRYSTAL.get()
            ));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SpawnerBlockEntity>> SPAWNER_BE =
            BLOCK_ENTITIES.register("spawner", () -> new BlockEntityType<>(
                    SpawnerBlockEntity::new,
                    ModBlocks.SPAWNER.get()
            ));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SpikeBlockadeBlockEntity>> SPIKE_BLOCKADE_BE =
            BLOCK_ENTITIES.register("spike_blockade", () -> new BlockEntityType<>(
                    SpikeBlockadeBlockEntity::new,
                    ModBlocks.SPIKE_BLOCKADE.get()
            ));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<HarpoonTurretBlockEntity>> HARPOON_TURRET_BE =
            BLOCK_ENTITIES.register("harpoon_turret", () -> new BlockEntityType<>(
                    HarpoonTurretBlockEntity::new,
                    ModBlocks.HARPOON_TURRET.get()
            ));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ManaChestBlockEntity>> MANA_CHEST_BE =
            BLOCK_ENTITIES.register("mana_chest", () -> new BlockEntityType<>(
                    ManaChestBlockEntity::new,
                    ModBlocks.MANA_CHEST.get()
            ));

    // Reste du roster de tours de l'Écuyer (2026-08-29) : mêmes catégories que ci-dessus
    // (Blockade pour Bouncer/Slice N Dice, Turret pour Bowling Ball/Mortar), voir chaque block
    // entity pour le détail du comportement.
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BouncerBlockadeBlockEntity>> BOUNCER_BLOCKADE_BE =
            BLOCK_ENTITIES.register("bouncer_blockade", () -> new BlockEntityType<>(
                    BouncerBlockadeBlockEntity::new,
                    ModBlocks.BOUNCER_BLOCKADE.get()
            ));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SliceNDiceBlockadeBlockEntity>> SLICE_N_DICE_BLOCKADE_BE =
            BLOCK_ENTITIES.register("slice_n_dice_blockade", () -> new BlockEntityType<>(
                    SliceNDiceBlockadeBlockEntity::new,
                    ModBlocks.SLICE_N_DICE_BLOCKADE.get()
            ));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BowlingBallTurretBlockEntity>> BOWLING_BALL_TURRET_BE =
            BLOCK_ENTITIES.register("bowling_ball_turret", () -> new BlockEntityType<>(
                    BowlingBallTurretBlockEntity::new,
                    ModBlocks.BOWLING_BALL_TURRET.get()
            ));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MortarTurretBlockEntity>> MORTAR_TURRET_BE =
            BLOCK_ENTITIES.register("mortar_turret", () -> new BlockEntityType<>(
                    MortarTurretBlockEntity::new,
                    ModBlocks.MORTAR_TURRET.get()
            ));

    // Roster de l'Alchimiste (2026-11-16), voir ModBlocks.
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FrostStillBlockEntity>> FROST_STILL_BE =
            BLOCK_ENTITIES.register("frost_still", () -> new BlockEntityType<>(
                    FrostStillBlockEntity::new,
                    ModBlocks.FROST_STILL.get()
            ));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AcidSprayerBlockEntity>> ACID_SPRAYER_BE =
            BLOCK_ENTITIES.register("acid_sprayer", () -> new BlockEntityType<>(
                    AcidSprayerBlockEntity::new,
                    ModBlocks.ACID_SPRAYER.get()
            ));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<VolatileVatBlockEntity>> VOLATILE_VAT_BE =
            BLOCK_ENTITIES.register("volatile_vat", () -> new BlockEntityType<>(
                    VolatileVatBlockEntity::new,
                    ModBlocks.VOLATILE_VAT.get()
            ));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CatalystPylonBlockEntity>> CATALYST_PYLON_BE =
            BLOCK_ENTITIES.register("catalyst_pylon", () -> new BlockEntityType<>(
                    CatalystPylonBlockEntity::new,
                    ModBlocks.CATALYST_PYLON.get()
            ));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ManaCondenserBlockEntity>> MANA_CONDENSER_BE =
            BLOCK_ENTITIES.register("mana_condenser", () -> new BlockEntityType<>(
                    ManaCondenserBlockEntity::new,
                    ModBlocks.MANA_CONDENSER.get()
            ));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FlaskLauncherBlockEntity>> FLASK_LAUNCHER_BE =
            BLOCK_ENTITIES.register("flask_launcher", () -> new BlockEntityType<>(
                    FlaskLauncherBlockEntity::new,
                    ModBlocks.FLASK_LAUNCHER.get()
            ));

    // Roster de l'Ingénieur (2026-11-16), voir ModBlocks.
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<IronBarricadeBlockEntity>> IRON_BARRICADE_BE =
            BLOCK_ENTITIES.register("iron_barricade", () -> new BlockEntityType<>(
                    IronBarricadeBlockEntity::new,
                    ModBlocks.IRON_BARRICADE.get()
            ));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RepeaterTurretBlockEntity>> REPEATER_TURRET_BE =
            BLOCK_ENTITIES.register("repeater_turret", () -> new BlockEntityType<>(
                    RepeaterTurretBlockEntity::new,
                    ModBlocks.REPEATER_TURRET.get()
            ));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<LongshotTurretBlockEntity>> LONGSHOT_TURRET_BE =
            BLOCK_ENTITIES.register("longshot_turret", () -> new BlockEntityType<>(
                    LongshotTurretBlockEntity::new,
                    ModBlocks.LONGSHOT_TURRET.get()
            ));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MagnetCoilBlockEntity>> MAGNET_COIL_BE =
            BLOCK_ENTITIES.register("magnet_coil", () -> new BlockEntityType<>(
                    MagnetCoilBlockEntity::new,
                    ModBlocks.MAGNET_COIL.get()
            ));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RepairStationBlockEntity>> REPAIR_STATION_BE =
            BLOCK_ENTITIES.register("repair_station", () -> new BlockEntityType<>(
                    RepairStationBlockEntity::new,
                    ModBlocks.REPAIR_STATION.get()
            ));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PistonSlammerBlockEntity>> PISTON_SLAMMER_BE =
            BLOCK_ENTITIES.register("piston_slammer", () -> new BlockEntityType<>(
                    PistonSlammerBlockEntity::new,
                    ModBlocks.PISTON_SLAMMER.get()
            ));

    // Roster de du Géomancien (2026-11-16), voir ModBlocks.
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ThornHedgeBlockEntity>> THORN_HEDGE_BE =
            BLOCK_ENTITIES.register("thorn_hedge", () -> new BlockEntityType<>(
                    ThornHedgeBlockEntity::new,
                    ModBlocks.THORN_HEDGE.get()
            ));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MudTotemBlockEntity>> MUD_TOTEM_BE =
            BLOCK_ENTITIES.register("mud_totem", () -> new BlockEntityType<>(
                    MudTotemBlockEntity::new,
                    ModBlocks.MUD_TOTEM.get()
            ));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<GeyserBlockEntity>> GEYSER_BE =
            BLOCK_ENTITIES.register("geyser", () -> new BlockEntityType<>(
                    GeyserBlockEntity::new,
                    ModBlocks.GEYSER.get()
            ));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BoulderThrowerBlockEntity>> BOULDER_THROWER_BE =
            BLOCK_ENTITIES.register("boulder_thrower", () -> new BlockEntityType<>(
                    BoulderThrowerBlockEntity::new,
                    ModBlocks.BOULDER_THROWER.get()
            ));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CrystalSpireBlockEntity>> CRYSTAL_SPIRE_BE =
            BLOCK_ENTITIES.register("crystal_spire", () -> new BlockEntityType<>(
                    CrystalSpireBlockEntity::new,
                    ModBlocks.CRYSTAL_SPIRE.get()
            ));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<LifestoneBlockEntity>> LIFESTONE_BE =
            BLOCK_ENTITIES.register("lifestone", () -> new BlockEntityType<>(
                    LifestoneBlockEntity::new,
                    ModBlocks.LIFESTONE.get()
            ));

    // Roster de la Résinière (Ambreval, 2026-12-08), voir ModBlocks.
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<com.github.c0c0tier.dungeon_defenders.block.entity.BleedingGutterBlockEntity>> BLEEDING_GUTTER_BE =
            BLOCK_ENTITIES.register("bleeding_gutter", () -> new BlockEntityType<>(com.github.c0c0tier.dungeon_defenders.block.entity.BleedingGutterBlockEntity::new, ModBlocks.BLEEDING_GUTTER.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<com.github.c0c0tier.dungeon_defenders.block.entity.FireflyLanternBlockEntity>> FIREFLY_LANTERN_BE =
            BLOCK_ENTITIES.register("firefly_lantern", () -> new BlockEntityType<>(com.github.c0c0tier.dungeon_defenders.block.entity.FireflyLanternBlockEntity::new, ModBlocks.FIREFLY_LANTERN.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<com.github.c0c0tier.dungeon_defenders.block.entity.TrunkHiveBlockEntity>> TRUNK_HIVE_BE =
            BLOCK_ENTITIES.register("trunk_hive", () -> new BlockEntityType<>(com.github.c0c0tier.dungeon_defenders.block.entity.TrunkHiveBlockEntity::new, ModBlocks.TRUNK_HIVE.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<com.github.c0c0tier.dungeon_defenders.block.entity.ResinPressBlockEntity>> RESIN_PRESS_BE =
            BLOCK_ENTITIES.register("resin_press", () -> new BlockEntityType<>(com.github.c0c0tier.dungeon_defenders.block.entity.ResinPressBlockEntity::new, ModBlocks.RESIN_PRESS.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<com.github.c0c0tier.dungeon_defenders.block.entity.RootTrapBlockEntity>> ROOT_TRAP_BE =
            BLOCK_ENTITIES.register("root_trap", () -> new BlockEntityType<>(com.github.c0c0tier.dungeon_defenders.block.entity.RootTrapBlockEntity::new, ModBlocks.ROOT_TRAP.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<com.github.c0c0tier.dungeon_defenders.block.entity.CuttingBlockEntity>> CUTTING_BE =
            BLOCK_ENTITIES.register("cutting", () -> new BlockEntityType<>(com.github.c0c0tier.dungeon_defenders.block.entity.CuttingBlockEntity::new, ModBlocks.CUTTING.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<com.github.c0c0tier.dungeon_defenders.block.entity.MoltShellBlockEntity>> MOLT_SHELL_BE =
            BLOCK_ENTITIES.register("molt_shell", () -> new BlockEntityType<>(com.github.c0c0tier.dungeon_defenders.block.entity.MoltShellBlockEntity::new, ModBlocks.MOLT_SHELL.get()));

    // La Forge et le cristal de la taverne ont un block entity depuis le 2026-11-28, pour leur modèle animé (Atelier).
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<com.github.c0c0tier.dungeon_defenders.block.entity.ForgeBlockEntity>> FORGE_BE =
            BLOCK_ENTITIES.register("forge", () -> new BlockEntityType<>(
                    com.github.c0c0tier.dungeon_defenders.block.entity.ForgeBlockEntity::new,
                    ModBlocks.FORGE.get()
            ));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<com.github.c0c0tier.dungeon_defenders.block.entity.TavernCrystalBlockEntity>> TAVERN_CRYSTAL_BE =
            BLOCK_ENTITIES.register("tavern_crystal", () -> new BlockEntityType<>(
                    com.github.c0c0tier.dungeon_defenders.block.entity.TavernCrystalBlockEntity::new,
                    ModBlocks.TAVERN_CRYSTAL.get()
            ));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TrainingDummyBlockEntity>> TRAINING_DUMMY_BE =
            BLOCK_ENTITIES.register("training_dummy", () -> new BlockEntityType<>(
                    TrainingDummyBlockEntity::new,
                    ModBlocks.TRAINING_DUMMY.get()
            ));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MapConfigBlockEntity>> MAP_CONFIG_BE =
            BLOCK_ENTITIES.register("map_config", () -> new BlockEntityType<>(
                    MapConfigBlockEntity::new,
                    ModBlocks.MAP_CONFIG.get()
            ));

    // 3. L'onglet Créatif
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> DUNGEON_DEFENDERS_TAB = CREATIVE_MODE_TABS.register("dungeon_defenders_tab",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.dungeon_defenders"))
                    .icon(() -> ModBlocks.ETERNIA_CRYSTAL_ITEM.get().getDefaultInstance())
                    .displayItems((parameters, output) -> {
                        output.accept(ModBlocks.ETERNIA_CRYSTAL_ITEM.get());
                        // Pas de SPIKE_BLOCKADE_ITEM ni HARPOON_TURRET_ITEM ici : les tours
                        // (toute catégorie) ne se posent plus qu'via la roue
                        // (TowerWheelScreen) — voir TowerBlockItem, dont useOn() ne fait plus
                        // rien.
                        output.accept(ModBlocks.MANA_TEST_WAND.get());
                        output.accept(ModBlocks.MANA_FILL_WAND.get());
                        output.accept(ModBlocks.BUILD_MANUAL.get());
                        output.accept(ModBlocks.BUILD_WAND.get());
                        output.accept(ModBlocks.BUILD_BRUSH.get());
                        output.accept(ModBlocks.SPAWNER_ITEM.get());
                        output.accept(ModBlocks.TAVERN_CRYSTAL_ITEM.get());
                        output.accept(ModBlocks.MANA_CHEST_ITEM.get());
                        output.accept(ModBlocks.PLAYER_SPAWN_ITEM.get());
                        output.accept(ModBlocks.TRAINING_DUMMY_ITEM.get());
                        output.accept(ModBlocks.NO_BUILD_ZONE_ITEM.get());
                        output.accept(ModBlocks.MAP_CONFIG_ITEM.get());
                        output.accept(ModBlocks.FORGE_ITEM.get());
                        output.accept(ModBlocks.MAP_EDITOR_TABLE_ITEM.get());
                    })
                    .build());

    // 3bis. L'onglet « Monstres » : un œuf par ennemi (EnemyEggItem), puis les œufs des monstres de l'Atelier s'il y en a
    // (AtelierEntities). Les onglets de blocs de l'Atelier viennent après (AtelierObjets).
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MONSTERS_TAB = CREATIVE_MODE_TABS.register("monstres",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.dungeon_defenders.monstres"))
                    .icon(() -> com.github.c0c0tier.dungeon_defenders.item.EnemyEggItem.of(
                            net.minecraft.resources.Identifier.fromNamespaceAndPath(MODID, "zombie"), net.minecraft.world.item.Items.ZOMBIE_SPAWN_EGG))
                    .withTabsBefore(DUNGEON_DEFENDERS_TAB.getKey())
                    .displayItems((parameters, output) -> com.github.c0c0tier.dungeon_defenders.item.EnemyEggItem.enemies()
                            .forEach(enemy -> output.accept(com.github.c0c0tier.dungeon_defenders.item.EnemyEggItem.of(enemy.id(), enemy.icon()))))
                    .build());

    public DungeonDefendersMod(IEventBus modEventBus, ModContainer container) {
        // On enregistre tes deux fichiers de registres sur le bus
        ModFluids.register(modEventBus);
        ModBlocks.register(modEventBus);
        com.github.c0c0tier.dungeon_defenders.init.ModDataComponents.register(modEventBus);
        ModAttachments.register(modEventBus);
        ModMenus.register(modEventBus);
        // Type des gametests du mod (voir ModGameTestInstance) : sans lui, un client ne peut pas rejoindre un monde
        // quand les gametests sont actifs.
        com.github.c0c0tier.dungeon_defenders.gametest.ModGameTestInstance.TYPES.register(modEventBus);
        ModEntities.register(modEventBus);
        // Monstres de l'Atelier (doc/ATELIER.md) : les fiches sont lues AVANT leur enregistrement,
        // chaque monstre ayant son propre type d'entité et chaque son son événement. Un id déjà pris
        // par une entité du mod est refusé (avec un message), jamais enregistré deux fois.
        AtelierLoader.load(container.getModInfo().getOwningFile().getFile().getContents(),
                ModEntities.ENTITY_TYPES.getEntries().stream()
                        .map(entry -> entry.getId().getPath())
                        .collect(java.util.stream.Collectors.toSet()),
                java.util.stream.Stream.concat(ModBlocks.ITEMS.getEntries().stream(), ModBlocks.BLOCKS.getEntries().stream())
                        .map(entry -> entry.getId().getPath())
                        .collect(java.util.stream.Collectors.toSet()));
        AtelierEntities.register(modEventBus);
        AtelierObjets.register(modEventBus);
        AtelierSounds.register(modEventBus);
        ModChunkTickets.register(modEventBus);
        BLOCK_ENTITIES.register(modEventBus);
        CREATIVE_MODE_TABS.register(modEventBus);

        // Tout Mob custom doit fournir ses attributs par défaut, sinon le jeu plante à la
        // première invocation. Événement du bus MOD, d'où l'inscription ici plutôt qu'un
        // @SubscribeEvent (cette classe n'est pas un @EventBusSubscriber).
        modEventBus.addListener(DungeonDefendersMod::onEntityAttributeCreation);

        container.registerConfig(ModConfig.Type.COMMON, Config.SPEC);

        LOGGER.info("Le mod Dungeon Defenders est initialisé proprement !");
    }

    private static void onEntityAttributeCreation(EntityAttributeCreationEvent event) {
        event.put(ModEntities.TRAINING_DUMMY.get(), TrainingDummyEntity.createAttributes().build());
    }
}