package com.github.c0c0tier.dungeon_defenders;

import com.github.c0c0tier.dungeon_defenders.atelier.Atelier;
import com.github.c0c0tier.dungeon_defenders.atelier.AtelierEntities;
import com.github.c0c0tier.dungeon_defenders.atelier.FicheMonstre;
import com.github.c0c0tier.dungeon_defenders.client.atelier.AtelierMonsterRenderer;
import com.github.c0c0tier.dungeon_defenders.client.atelier.BlocAnimeRenderer;
import com.github.c0c0tier.dungeon_defenders.client.atelier.EterniaCrystalGeoRenderer;
import com.github.c0c0tier.dungeon_defenders.atelier.AtelierObjets;
import com.github.c0c0tier.dungeon_defenders.block.entity.EterniaCrystalBlockEntityRenderer;
import com.github.c0c0tier.dungeon_defenders.block.entity.SpawnerBlockEntityRenderer;
import com.github.c0c0tier.dungeon_defenders.block.entity.TowerHealthBarRenderer;
import com.github.c0c0tier.dungeon_defenders.client.ClientDisplayConfig;
import com.github.c0c0tier.dungeon_defenders.client.ModKeyMappings;
import com.github.c0c0tier.dungeon_defenders.client.gui.AbilitySlotsOverlay;
import com.github.c0c0tier.dungeon_defenders.client.gui.CharacterOverlay;
import com.github.c0c0tier.dungeon_defenders.client.gui.ExperienceOverlay;
import com.github.c0c0tier.dungeon_defenders.client.gui.HealthOverlay;
import com.github.c0c0tier.dungeon_defenders.client.gui.ManaOverlay;
import com.github.c0c0tier.dungeon_defenders.client.gui.MapOverlay;
import com.github.c0c0tier.dungeon_defenders.client.gui.PhaseOverlay;
import com.github.c0c0tier.dungeon_defenders.client.gui.ScoreGainOverlay;
import com.github.c0c0tier.dungeon_defenders.client.gui.CombatCountdownOverlay;
import com.github.c0c0tier.dungeon_defenders.client.gui.ProgressionFeedbackOverlay;
import com.github.c0c0tier.dungeon_defenders.client.gui.ScoreOverlay;
import com.github.c0c0tier.dungeon_defenders.client.gui.TowerInspectOverlay;
import com.github.c0c0tier.dungeon_defenders.client.gui.WaveEnemiesOverlay;
import com.github.c0c0tier.dungeon_defenders.client.gui.WaveOverlay;
import com.github.c0c0tier.dungeon_defenders.client.gui.screen.GameOverScreen;
import com.github.c0c0tier.dungeon_defenders.client.gui.screen.ManaChestConfigScreen;
import com.github.c0c0tier.dungeon_defenders.client.gui.screen.MapConfigScreen;
import com.github.c0c0tier.dungeon_defenders.client.gui.screen.MapSelectionScreen;
import com.github.c0c0tier.dungeon_defenders.client.gui.screen.SpawnerConfigScreen;
import com.github.c0c0tier.dungeon_defenders.entity.MobHealthBarRenderer;
import com.github.c0c0tier.dungeon_defenders.client.ClientEnemyDefinitions;
import com.github.c0c0tier.dungeon_defenders.init.GameBalance;
import com.github.c0c0tier.dungeon_defenders.init.TowerStatsRegistry;
import com.github.c0c0tier.dungeon_defenders.init.ModEntities;
import com.github.c0c0tier.dungeon_defenders.init.ModMenus;
import com.github.c0c0tier.dungeon_defenders.init.ScoreSource;
import com.github.c0c0tier.dungeon_defenders.client.ClientAbilityState;
import com.github.c0c0tier.dungeon_defenders.network.AbilityCooldownPayload;
import com.github.c0c0tier.dungeon_defenders.client.ClientMapPreviews;
import com.github.c0c0tier.dungeon_defenders.network.GameOverPayload;
import com.github.c0c0tier.dungeon_defenders.network.MapPreviewPayload;
import com.github.c0c0tier.dungeon_defenders.network.OpenForgePayload;
import com.github.c0c0tier.dungeon_defenders.network.OpenMapSelectionPayload;
import com.github.c0c0tier.dungeon_defenders.client.gui.LootPromptOverlay;
import com.github.c0c0tier.dungeon_defenders.client.gui.screen.ForgeScreen;
import com.github.c0c0tier.dungeon_defenders.network.EnemyDefinitionsPayload;
import com.github.c0c0tier.dungeon_defenders.network.GameBalancePayload;
import com.github.c0c0tier.dungeon_defenders.network.ScoreGainPayload;
import com.github.c0c0tier.dungeon_defenders.network.TowerStatsPayload;
import com.google.common.reflect.TypeToken;
import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.entity.ExperienceOrbRenderer;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.GuiLayer;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.client.network.event.RegisterClientPayloadHandlersEvent;
import net.neoforged.neoforge.client.renderstate.RegisterRenderStateModifiersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;

// This class will not load on dedicated servers. Accessing client side code from here is safe.
@Mod(value = DungeonDefendersMod.MODID, dist = Dist.CLIENT)
// You can use EventBusSubscriber to automatically register all static methods in the class annotated with @SubscribeEvent
@EventBusSubscriber(modid = DungeonDefendersMod.MODID, value = Dist.CLIENT)
public class DungeonDefendersModClient {
    // Couche vide réutilisée pour masquer des éléments du HUD vanilla : pas de contenu, une
    // seule instance suffit pour tous.
    private static final GuiLayer HIDDEN = (guiGraphics, deltaTracker) -> {};

    public DungeonDefendersModClient(ModContainer container) {
        // Allows NeoForge to create a config screen for this mod's configs.
        // The config screen is accessed by going to the Mods screen > clicking on your mod > clicking on config.
        // Do not forget to add translations for your config options to the en_us.json file.
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);

        // Type CLIENT (pas COMMON comme Config.SPEC dans DungeonDefendersMod) : préférences
        // d'affichage HUD, propres à ce joueur, jamais lues côté serveur — voir
        // ClientDisplayConfig pour le pourquoi et le patron pour en ajouter d'autres.
        container.registerConfig(ModConfig.Type.CLIENT, ClientDisplayConfig.SPEC);
    }

    // Les liquides de map (ModFluids) : textures de Modèles, peintes comme les décors qui simulaient l'eau, sans teinte.
    @SubscribeEvent
    static void onRegisterFluidModels(net.neoforged.neoforge.client.event.RegisterFluidModelsEvent event) {
        registerFluidModel(event, com.github.c0c0tier.dungeon_defenders.init.ModFluids.MAP_WATER, "eau_ruisseau");
        registerFluidModel(event, com.github.c0c0tier.dungeon_defenders.init.ModFluids.WELL_WATER, "eau_puits");
        registerFluidModel(event, com.github.c0c0tier.dungeon_defenders.init.ModFluids.MOLTEN_METAL, "metal_fondu");
        registerFluidModel(event, com.github.c0c0tier.dungeon_defenders.init.ModFluids.GREEN_POTION, "potion_verte");
        registerFluidModel(event, com.github.c0c0tier.dungeon_defenders.init.ModFluids.PURPLE_POTION, "potion_violette");
        registerFluidModel(event, com.github.c0c0tier.dungeon_defenders.init.ModFluids.AMBER, "ambre_coulant");
    }

    private static void registerFluidModel(net.neoforged.neoforge.client.event.RegisterFluidModelsEvent event,
            com.github.c0c0tier.dungeon_defenders.init.ModFluids.Liquid fluid, String texture) {
        var model = new net.minecraft.client.renderer.block.FluidModel.Unbaked(liquidTexture(texture + "_still"),
                liquidTexture(texture + "_flow"), null, (net.neoforged.neoforge.client.fluid.FluidTintSource) null);
        event.register(model, fluid::source, fluid::flowing);
    }

    private static net.minecraft.client.resources.model.sprite.Material liquidTexture(String name) {
        return new net.minecraft.client.resources.model.sprite.Material(
                net.minecraft.resources.Identifier.fromNamespaceAndPath(DungeonDefendersMod.MODID, "block/liquide/" + name));
    }

    @SubscribeEvent
    static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        // C'est l'événement qui fournit le BlockEntityRendererProvider.Context attendu
        // par le constructeur du renderer.
        // Le cristal d'Eternia : le modèle animé dd_cristal_v2 de l'Atelier et sa barre de vie s'il est déployé, sinon
        // la barre seule (sur le modèle fixe).
        var cristal = Atelier.anime("dd_cristal_v2");
        if (cristal.isPresent()) {
            event.registerBlockEntityRenderer(DungeonDefendersMod.ETERNIA_CRYSTAL_BE.get(),
                    context -> new EterniaCrystalGeoRenderer<>(context, cristal.get()));
        } else {
            event.registerBlockEntityRenderer(
                    DungeonDefendersMod.ETERNIA_CRYSTAL_BE.get(),
                    EterniaCrystalBlockEntityRenderer::new
            );
        }
        // Les blocs animés de l'Atelier (anime dans leur fiche) : les décors dd_*, puis les blocs du jeu qui prennent
        // leur modèle (sans modèle animé déployé, ils gardent leur modèle fixe et n'ont pas de renderer).
        AtelierObjets.animes().forEach((id, type) -> Atelier.anime(id).ifPresent(anime ->
                event.registerBlockEntityRenderer(type.get(), context -> new BlocAnimeRenderer<>(context, anime))));
        Atelier.anime("dd_forge_v2").ifPresent(anime -> event.registerBlockEntityRenderer(
                DungeonDefendersMod.FORGE_BE.get(), context -> new BlocAnimeRenderer<>(context, anime)));
        Atelier.anime("dd_coffre_mana").ifPresent(anime -> event.registerBlockEntityRenderer(
                DungeonDefendersMod.MANA_CHEST_BE.get(), context -> new BlocAnimeRenderer<>(context, anime)));
        Atelier.anime("dd_dummy").ifPresent(anime -> event.registerBlockEntityRenderer(
                DungeonDefendersMod.TRAINING_DUMMY_BE.get(), context -> new BlocAnimeRenderer<>(context, anime)));
        cristal.ifPresent(anime -> event.registerBlockEntityRenderer(
                DungeonDefendersMod.TAVERN_CRYSTAL_BE.get(), context -> new BlocAnimeRenderer<>(context, anime)));
        event.registerBlockEntityRenderer(
                DungeonDefendersMod.SPAWNER_BE.get(),
                SpawnerBlockEntityRenderer::new
        );
        // TowerHealthBarRenderer est générique sur AbstractTowerBlockEntity : un seul renderer
        // pour toute catégorie de tour, enregistré une fois par BlockEntityType concret (voir
        // TowerHealthBarRenderer, doc/05-etat-et-problemes-connus.md).
        registerTower(event, DungeonDefendersMod.SPIKE_BLOCKADE_BE.get());
        registerTower(event, DungeonDefendersMod.HARPOON_TURRET_BE.get());
        // Le reste du roster de l'Écuyer n'avait jamais été enregistré ici (aucune barre de vie
        // pour ces quatre tours) : corrigé le 2026-11-16 en ajoutant celles de l'Alchimiste.
        registerTower(event, DungeonDefendersMod.BOUNCER_BLOCKADE_BE.get());
        registerTower(event, DungeonDefendersMod.SLICE_N_DICE_BLOCKADE_BE.get());
        registerTower(event, DungeonDefendersMod.BOWLING_BALL_TURRET_BE.get());
        registerTower(event, DungeonDefendersMod.MORTAR_TURRET_BE.get());
        registerTower(event, DungeonDefendersMod.FROST_STILL_BE.get());
        registerTower(event, DungeonDefendersMod.ACID_SPRAYER_BE.get());
        registerTower(event, DungeonDefendersMod.VOLATILE_VAT_BE.get());
        registerTower(event, DungeonDefendersMod.CATALYST_PYLON_BE.get());
        registerTower(event, DungeonDefendersMod.MANA_CONDENSER_BE.get());
        registerTower(event, DungeonDefendersMod.FLASK_LAUNCHER_BE.get());
        // Roster de l'Ingénieur.
        registerTower(event, DungeonDefendersMod.IRON_BARRICADE_BE.get());
        registerTower(event, DungeonDefendersMod.REPEATER_TURRET_BE.get());
        registerTower(event, DungeonDefendersMod.LONGSHOT_TURRET_BE.get());
        registerTower(event, DungeonDefendersMod.MAGNET_COIL_BE.get());
        registerTower(event, DungeonDefendersMod.REPAIR_STATION_BE.get());
        registerTower(event, DungeonDefendersMod.PISTON_SLAMMER_BE.get());
        // Roster de du Géomancien.
        registerTower(event, DungeonDefendersMod.THORN_HEDGE_BE.get());
        registerTower(event, DungeonDefendersMod.MUD_TOTEM_BE.get());
        registerTower(event, DungeonDefendersMod.GEYSER_BE.get());
        registerTower(event, DungeonDefendersMod.BOULDER_THROWER_BE.get());
        registerTower(event, DungeonDefendersMod.CRYSTAL_SPIRE_BE.get());
        registerTower(event, DungeonDefendersMod.LIFESTONE_BE.get());
        registerTower(event, DungeonDefendersMod.BLEEDING_GUTTER_BE.get());
        registerTower(event, DungeonDefendersMod.FIREFLY_LANTERN_BE.get());
        registerTower(event, DungeonDefendersMod.TRUNK_HIVE_BE.get());
        registerTower(event, DungeonDefendersMod.RESIN_PRESS_BE.get());
        registerTower(event, DungeonDefendersMod.ROOT_TRAP_BE.get());
        registerTower(event, DungeonDefendersMod.CUTTING_BE.get());
        // Réutilise tel quel le renderer vanilla de l'orbe d'XP (pas final, paramétré sur
        // ExperienceOrb) : le cristal de mana aura donc l'air d'une orbe d'XP verte/jaune, pas
        // encore de couleur "mana" dédiée — voir doc/05-etat-et-problemes-connus.md.
        event.registerEntityRenderer(
                ModEntities.MANA_CRYSTAL.get(),
                ExperienceOrbRenderer::new
        );
        // Mannequin d'entraînement : l'entité n'est plus dessinée. C'est son bloc (TrainingDummyBlock) qui montre le
        // mannequin avec le modèle dd_dummy de l'Atelier (2026-11-27) ; l'entité reste la cible invisible des tours.
        event.registerEntityRenderer(
                ModEntities.TRAINING_DUMMY.get(),
                NoopRenderer::new
        );
        // Projectile des armes de héros : l'item porté dessiné à plat face à la caméra, comme une
        // boule de neige vanilla — aucun modèle à faire (voir WeaponProjectileEntity).
        event.registerEntityRenderer(
                ModEntities.WEAPON_PROJECTILE.get(),
                ThrownItemRenderer::new
        );
        // Monstres de l'Atelier (doc/ATELIER.md) : un seul renderer GeckoLib, réglé par la fiche.
        AtelierEntities.types().forEach((id, type) -> {
            FicheMonstre fiche = Atelier.monstre(id);
            event.registerEntityRenderer(type.get(), context -> new AtelierMonsterRenderer(context, fiche));
        });
        // Projectiles de l'Atelier : tournés selon leur vol ; sans modèle, rien n'est dessiné (seule la traînée se voit).
        AtelierEntities.projectileTypes().forEach((id, type) -> {
            var projectile = Atelier.projectiles().get(id);
            if (projectile.modele().isPresent()) {
                event.registerEntityRenderer(type.get(),
                        context -> new com.github.c0c0tier.dungeon_defenders.client.atelier.ProjectileRenderer(context, projectile));
            } else {
                event.registerEntityRenderer(type.get(), net.minecraft.client.renderer.entity.NoopRenderer::new);
            }
        });
    }

    /**
     * Le renderer d'une tour : son modèle animé de l'Atelier s'il est déployé (TowerGeoRenderer, barre de vie comprise),
     * sinon la seule barre de vie au-dessus du modèle de bloc provisoire. Le type de block entity porte l'id de la tour.
     */
    private static <T extends com.github.c0c0tier.dungeon_defenders.block.entity.AbstractTowerBlockEntity> void registerTower(
            EntityRenderersEvent.RegisterRenderers event, net.minecraft.world.level.block.entity.BlockEntityType<T> type) {
        String id = net.minecraft.core.registries.BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(type).getPath();
        Atelier.tour(id).ifPresentOrElse(
                fiche -> event.registerBlockEntityRenderer(type,
                        context -> new com.github.c0c0tier.dungeon_defenders.client.atelier.TowerGeoRenderer<>(context, fiche)),
                () -> event.registerBlockEntityRenderer(type, TowerHealthBarRenderer::new));
    }

    // La vie n'existe pas nativement sur un EntityRenderState vanilla (voir
    // doc/05-etat-et-problemes-connus.md) : ce modificateur l'y ajoute pour toute entité
    // vivante (coût négligeable), lue ensuite par MobHealthBarRenderer (RenderLivingEvent.Post,
    // pas un RenderLayer — voir cette classe pour le pourquoi) via ContextKey, limité là-bas au
    // zombie/squelette, seuls monstres du mod pour l'instant.
    @SubscribeEvent
    static void onRegisterRenderStateModifiers(RegisterRenderStateModifiersEvent event) {
        event.registerEntityModifier(
                new TypeToken<LivingEntityRenderer<LivingEntity, LivingEntityRenderState, ?>>() {},
                (entity, state) -> {
                    state.setRenderData(MobHealthBarRenderer.HEALTH, entity.getHealth());
                    state.setRenderData(MobHealthBarRenderer.MAX_HEALTH, entity.getMaxHealth());
                    state.setRenderData(MobHealthBarRenderer.ENTITY_ID, entity.getId());
                });
    }

    @SubscribeEvent
    static void onRegisterGuiLayers(RegisterGuiLayersEvent event) {
        event.registerAboveAll(
                Identifier.fromNamespaceAndPath(DungeonDefendersMod.MODID, "mana_overlay"),
                new ManaOverlay());
        event.registerAboveAll(
                Identifier.fromNamespaceAndPath(DungeonDefendersMod.MODID, "health_overlay"),
                new HealthOverlay());
        event.registerAboveAll(
                Identifier.fromNamespaceAndPath(DungeonDefendersMod.MODID, "experience_overlay"),
                new ExperienceOverlay());
        event.registerAboveAll(
                Identifier.fromNamespaceAndPath(DungeonDefendersMod.MODID, "wave_overlay"),
                new WaveOverlay());
        event.registerAboveAll(
                Identifier.fromNamespaceAndPath(DungeonDefendersMod.MODID, "wave_enemies_overlay"),
                new WaveEnemiesOverlay());
        event.registerAboveAll(
                Identifier.fromNamespaceAndPath(DungeonDefendersMod.MODID, "phase_overlay"),
                new PhaseOverlay());
        event.registerAboveAll(
                Identifier.fromNamespaceAndPath(DungeonDefendersMod.MODID, "score_overlay"),
                new ScoreOverlay());
        event.registerAboveAll(
                Identifier.fromNamespaceAndPath(DungeonDefendersMod.MODID, "score_gain_overlay"),
                ScoreGainOverlay.INSTANCE);
        event.registerAboveAll(
                Identifier.fromNamespaceAndPath(DungeonDefendersMod.MODID, "character_overlay"),
                new CharacterOverlay());
        event.registerAboveAll(
                Identifier.fromNamespaceAndPath(DungeonDefendersMod.MODID, "ability_slots_overlay"),
                new AbilitySlotsOverlay());
        event.registerAboveAll(
                Identifier.fromNamespaceAndPath(DungeonDefendersMod.MODID, "tower_inspect_overlay"),
                new TowerInspectOverlay());
        event.registerAboveAll(
                Identifier.fromNamespaceAndPath(DungeonDefendersMod.MODID, "combat_countdown_overlay"),
                new CombatCountdownOverlay());
        event.registerAboveAll(
                Identifier.fromNamespaceAndPath(DungeonDefendersMod.MODID, "progression_feedback_overlay"),
                new ProgressionFeedbackOverlay());
        // Plein écran ; comme le fond couvre tout l'écran, l'ordre exact d'empilement avec les
        // autres registerAboveAll n'a pas d'impact visible même si un autre layer passait
        // dessus par endroits.
        event.registerAboveAll(
                Identifier.fromNamespaceAndPath(DungeonDefendersMod.MODID, "loot_prompt_overlay"),
                new LootPromptOverlay());
        event.registerAboveAll(
                Identifier.fromNamespaceAndPath(DungeonDefendersMod.MODID, "minimap_overlay"),
                new com.github.c0c0tier.dungeon_defenders.client.gui.MiniMapOverlay());
        event.registerAboveAll(
                Identifier.fromNamespaceAndPath(DungeonDefendersMod.MODID, "map_overlay"),
                new MapOverlay());

        // Les cœurs vanilla ne sont pas prévus pour 100 PV (ils s'étalent sur plusieurs
        // rangées) et feraient doublon avec HealthOverlay : on les masque plutôt que de
        // les laisser déborder.
        event.replaceLayer(VanillaGuiLayers.PLAYER_HEALTH, HIDDEN);

        // La barre d'armure n'a pas d'équivalent custom pour l'instant, mais masquée quand
        // même pour rester cohérent avec le reste du HUD vanilla retiré ci-dessous.
        event.replaceLayer(VanillaGuiLayers.ARMOR_LEVEL, HIDDEN);

        // HUD vanilla masqué au profit d'une interface custom (à construire) : faim,
        // expérience et barre d'inventaire. Voir doc/05-etat-et-problemes-connus.md.
        event.replaceLayer(VanillaGuiLayers.FOOD_LEVEL, HIDDEN);
        event.replaceLayer(VanillaGuiLayers.HOTBAR, HIDDEN);

        // EXPERIENCE_LEVEL ne masque que le numéro de niveau : la barre d'XP elle-même (le
        // rectangle vert) est rendue séparément par le "contextual info bar" de cette version
        // (Gui#nextContextualInfoState, ExperienceBarRenderer) — sans ces deux couches en plus,
        // la barre revient dès que le jeu décide d'afficher l'info contextuelle "expérience"
        // (essentiellement tout le temps en survie, hors monture/locator actifs).
        event.replaceLayer(VanillaGuiLayers.EXPERIENCE_LEVEL, HIDDEN);
        event.replaceLayer(VanillaGuiLayers.CONTEXTUAL_INFO_BAR, HIDDEN);
        event.replaceLayer(VanillaGuiLayers.CONTEXTUAL_INFO_BAR_BACKGROUND, HIDDEN);
    }

    @SubscribeEvent
    static void onRegisterMenuScreens(RegisterMenuScreensEvent event) {
        event.<com.github.c0c0tier.dungeon_defenders.menu.SpawnerConfigMenu, SpawnerConfigScreen>register(ModMenus.SPAWNER_CONFIG.get(), SpawnerConfigScreen::new);
        event.register(ModMenus.MANA_CHEST_CONFIG.get(), ManaChestConfigScreen::new);
        event.register(ModMenus.MAP_CONFIG.get(), MapConfigScreen::new);
    }

    // Handlers des paquets clientbound du mod (voir ModNetworking, qui n'enregistre que les
    // TYPE/STREAM_CODEC, sans handler) : ne peuvent vivre qu'ici, une classe strictement
    // cliente — GameOverPayload ouvre GameOverScreen, ScoreGainPayload alimente
    // ScoreGainOverlay, ni l'une ni l'autre ne doit jamais être chargée sur un serveur dédié.
    @SubscribeEvent
    static void onRegisterClientPayloadHandlers(RegisterClientPayloadHandlersEvent event) {
        event.register(ScoreGainPayload.TYPE, DungeonDefendersModClient::handleScoreGain);
        event.register(MapPreviewPayload.TYPE, DungeonDefendersModClient::handleMapPreview);
        // Les ennemis data-driven (icônes, noms, ordre, types de mob) : reçus à la connexion et
        // après chaque /reload, voir init/EnemyRegistry#onDatapackSync.
        event.register(EnemyDefinitionsPayload.TYPE, (payload, context) ->
                context.enqueueWork(() -> ClientEnemyDefinitions.replace(payload.enemies())));
        // Les chiffres data-driven des tours (coût, portée, PV max) : même calendrier.
        event.register(TowerStatsPayload.TYPE, (payload, context) ->
                context.enqueueWork(() -> TowerStatsRegistry.replaceClient(payload)));
        event.register(GameBalancePayload.TYPE, (payload, context) ->
                context.enqueueWork(() -> GameBalance.replaceClient(payload)));
        event.register(GameOverPayload.TYPE, (payload, context) ->
                context.enqueueWork(() -> Minecraft.getInstance().setScreen(new GameOverScreen(payload.victory(), payload.finalScore()))));
        // L'écran de choix de map ne s'ouvre plus directement depuis TavernCrystalBlock : ce
        // bloc est chargé aussi sur un serveur dédié, où nommer une classe cliente fait
        // planter le chargement du mod — voir OpenMapSelectionPayload.
        event.register(OpenMapSelectionPayload.TYPE, (payload, context) ->
                context.enqueueWork(() -> Minecraft.getInstance().setScreen(new MapSelectionScreen(payload.maps()))));
        event.register(com.github.c0c0tier.dungeon_defenders.network.OpenStartMenuPayload.TYPE, (payload, context) ->
                context.enqueueWork(() -> Minecraft.getInstance().setScreen(
                        new com.github.c0c0tier.dungeon_defenders.client.gui.screen.StartMenuScreen())));
        event.register(com.github.c0c0tier.dungeon_defenders.build.BuildSelectionPayload.TYPE, (payload, context) ->
                context.enqueueWork(() -> com.github.c0c0tier.dungeon_defenders.client.BuildClientEvents.select(payload.first(), payload.second())));
        event.register(com.github.c0c0tier.dungeon_defenders.build.PieceListPayload.TYPE, (payload, context) ->
                context.enqueueWork(() -> com.github.c0c0tier.dungeon_defenders.client.gui.screen.BuildMenuScreen.pieces(payload.pieces())));
        event.register(com.github.c0c0tier.dungeon_defenders.build.VersionListPayload.TYPE, (payload, context) ->
                context.enqueueWork(() -> com.github.c0c0tier.dungeon_defenders.client.gui.screen.VersionsScreen.received(payload.versions())));
        event.register(com.github.c0c0tier.dungeon_defenders.build.WaveBoardPayload.TYPE, (payload, context) ->
                context.enqueueWork(() -> {
                    if (Minecraft.getInstance().screen instanceof com.github.c0c0tier.dungeon_defenders.client.gui.screen.WaveBoardScreen open) {
                        open.refresh(payload);
                    } else {
                        Minecraft.getInstance().setScreen(new com.github.c0c0tier.dungeon_defenders.client.gui.screen.WaveBoardScreen(payload));
                    }
                }));
        event.register(com.github.c0c0tier.dungeon_defenders.network.OpenMapEditorPayload.TYPE, (payload, context) ->
                context.enqueueWork(() -> Minecraft.getInstance().setScreen(
                        new com.github.c0c0tier.dungeon_defenders.client.gui.screen.MapEditorScreen(payload.maps(), payload.currentMap()))));
        event.register(OpenForgePayload.TYPE, (payload, context) ->
                context.enqueueWork(() -> Minecraft.getInstance().setScreen(new ForgeScreen())));
        event.register(AbilityCooldownPayload.TYPE, (payload, context) ->
                context.enqueueWork(() -> ClientAbilityState.startCooldown(payload.slotOrdinal(), payload.cooldownTicks())));
    }

    // Aperçu d'une map créée en jeu : chargé comme texture dynamique (voir ClientMapPreviews).
    private static void handleMapPreview(MapPreviewPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> ClientMapPreviews.put(payload.structureId(), payload.png()));
    }

    private static void handleScoreGain(ScoreGainPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            // Pas de borne-check sur l'ordinal de source ici, contrairement à ModNetworking : ce
            // paquet vient du serveur (autoritaire dans ce mod co-op), pas d'un client — même
            // confiance que les autres ordinaux d'enum synchronisés par attachment (GamePhase,
            // GameDifficulty...). L'ennemi, lui, est un identifiant : s'il est inconnu de la
            // copie client (ClientEnemyDefinitions), le popup s'affiche simplement sans icône.
            ScoreGainOverlay.INSTANCE.addPopup(payload.amount(), ScoreSource.values()[payload.sourceOrdinal()],
                    payload.enemy().orElse(null));
        });
    }

    @SubscribeEvent
    static void onRegisterKeyMappings(RegisterKeyMappingsEvent event) {
        ModKeyMappings.register(event);
    }

    // Libère Tab de la liste des joueurs vanilla : demandé en jeu (2026-09-07), maintenant que
    // ModKeyMappings.MAP_OVERLAY partage ce code physique et que la liste vanilla n'a plus
    // d'usage dans ce mod. Simple changement de la touche VIVE (KeyMapping#setKey), pas de la
    // touche par défaut (non mutable après construction) : refait à chaque lancement du jeu —
    // un rebind manuel du joueur sur cette touche ne survivrait donc pas à un redémarrage,
    // acceptable puisqu'elle n'a plus aucun rôle ici. enqueueWork : FMLClientSetupEvent tourne
    // en parallèle des autres mods, ce genre d'effet de bord doit attendre le thread principal.
    @SubscribeEvent
    static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> Minecraft.getInstance().options.keyPlayerList.setKey(InputConstants.UNKNOWN));
        // L'onglet « Monstres » montre les ennemis que le client a reçus du serveur (pas ceux du serveur intégré, absent
        // en multijoueur).
        com.github.c0c0tier.dungeon_defenders.item.EnemyEggItem.setEnemies(() -> ClientEnemyDefinitions.sorted().stream()
                .map(e -> new com.github.c0c0tier.dungeon_defenders.item.EnemyEggItem.Entry(e.id(), e.icon()))
                .toList());
    }

    // Plus de hotbar (HUD masqué, HOTBAR ci-dessus, et à terme un seul item par main plutôt
    // que 9 emplacements) : les touches 1-9 ne doivent plus rien faire — mais uniquement en
    // survie (décidé avec le joueur, 2026-08-26) : un créatif construit des maps et a besoin
    // de sa hotbar/molette normales pour changer d'item. Vidées avant que Minecraft#tick() ne
    // les lise lui-même (Pre se déclenche en tête de tick, avant handleKeybinds()) plutôt que
    // d'essayer de défaire le changement de slot après coup.
    @SubscribeEvent
    static void onClientTickPre(ClientTickEvent.Pre event) {
        if (!isSurvivalPlayer()) {
            return;
        }
        for (KeyMapping hotbarKey : Minecraft.getInstance().options.keyHotbarSlots) {
            while (hotbarKey.consumeClick()) {
                // Volontairement vide : on absorbe le clic sans rien faire.
            }
        }
    }

    // Même raisonnement pour la molette : plus de hotbar à faire défiler, en survie seulement.
    @SubscribeEvent
    static void onMouseScroll(InputEvent.MouseScrollingEvent event) {
        if (isSurvivalPlayer()) {
            event.setCanceled(true);
        }
    }

    private static boolean isSurvivalPlayer() {
        LocalPlayer player = Minecraft.getInstance().player;
        return player != null && !player.isCreative();
    }
}
