package com.github.c0c0tier.dungeon_defenders;

import com.github.c0c0tier.dungeon_defenders.ability.AbilityRegistry;
import com.github.c0c0tier.dungeon_defenders.ability.ChannelAbility;
import com.github.c0c0tier.dungeon_defenders.ability.PlayerAbilityChannels;
import com.github.c0c0tier.dungeon_defenders.block.entity.AbstractTowerBlockEntity;
import com.github.c0c0tier.dungeon_defenders.block.entity.ManaCondenserBlockEntity;
import com.github.c0c0tier.dungeon_defenders.entity.Corrosion;
import com.github.c0c0tier.dungeon_defenders.entity.ManaCrystalEntity;
import com.github.c0c0tier.dungeon_defenders.loot.Equipment;
import com.github.c0c0tier.dungeon_defenders.loot.LootWeapon;
import com.github.c0c0tier.dungeon_defenders.loot.LootGenerator;
import com.github.c0c0tier.dungeon_defenders.item.HeroArmor;
import com.github.c0c0tier.dungeon_defenders.item.HeroWeapons;
import com.github.c0c0tier.dungeon_defenders.entity.TrainingDummyEntity;
import com.github.c0c0tier.dungeon_defenders.entity.ai.AttackPriorityTargetGoal;
import com.github.c0c0tier.dungeon_defenders.entity.ai.RangedAttackEterniaCrystalGoal;
import com.github.c0c0tier.dungeon_defenders.init.BalanceValue;
import com.github.c0c0tier.dungeon_defenders.init.EnemyBehavior;
import com.github.c0c0tier.dungeon_defenders.init.EnemyDefinition;
import com.github.c0c0tier.dungeon_defenders.init.EnemyRegistry;
import com.github.c0c0tier.dungeon_defenders.init.ExperienceCurve;
import com.github.c0c0tier.dungeon_defenders.init.GameBalance;
import com.github.c0c0tier.dungeon_defenders.init.AbilitySlot;
import com.github.c0c0tier.dungeon_defenders.init.GamePhase;
import com.github.c0c0tier.dungeon_defenders.init.ManaCrystalType;
import com.github.c0c0tier.dungeon_defenders.init.HeroDefinition;
import com.github.c0c0tier.dungeon_defenders.init.HeroStat;
import com.github.c0c0tier.dungeon_defenders.init.ModAttachments;
import com.github.c0c0tier.dungeon_defenders.init.PhaseTransitions;
import com.github.c0c0tier.dungeon_defenders.init.ScoreKeeper;
import com.github.c0c0tier.dungeon_defenders.init.ScoreSource;
import com.github.c0c0tier.dungeon_defenders.network.ScoreGainPayload;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.item.ItemTossEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingExperienceDropEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.block.BreakBlockEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.Optional;

@EventBusSubscriber(modid = DungeonDefendersMod.MODID)
public class ModEvents {

    // Vie maximale par défaut d'un joueur (vanilla : 20.0). Lue directement par HealthOverlay
    // via player.getMaxHealth(), pas besoin de la partager ailleurs.
    private static final double PLAYER_MAX_HEALTH = 100.0D;

    // Décidé avec le joueur : pas de mécanique de faim dans ce mod, la barre est déjà masquée
    // (DungeonDefendersModClient) mais rien n'empêchait encore la faim de baisser en arrière-
    // plan (sprint, saut, minage...) — repoussée à son maximum à chaque tick serveur plutôt
    // que d'essayer d'annuler chaque source d'exhaustion une par une.
    private static final int FULL_FOOD_LEVEL = 20;
    private static final float FULL_SATURATION = 20.0F;
    private static final float LEVEL_UP_SOUND_VOLUME = 0.75F;
    private static final int LEVEL_UP_PARTICLE_COUNT = 30;

    // Portée de suivi (attribut vanilla FOLLOW_RANGE) donnée à tout monstre équipé de l'IA du
    // mod : c'est ce même attribut que le pathfinder vanilla utilise pour borner la recherche
    // de chemin (pas seulement la détection de cible). La valeur vanilla d'un zombie (35) ou
    // d'un squelette (16) suffit pour un couloir court, mais pas pour traverser une grande map
    // (ex. Sanctuaire en Ruines, 63 blocs de large) jusqu'au cristal — voir
    // SeekEterniaCrystalGoal, qui a justement besoin de pouvoir calculer un chemin sur toute la
    // distance, quelle que soit la taille de la map.
    private static final double MONSTER_FOLLOW_RANGE = 128.0D;
    // Fréquence de synchronisation du mana pendant une canalisation (voir tickAbilityChannel) —
    // toutes les 4 ticks, assez réactif pour un HUD sans envoyer vingt paquets par seconde.
    private static final long MANA_SYNC_INTERVAL_TICKS = 4L;

    @SubscribeEvent
    public static void onMonsterSpawn(EntityJoinLevelEvent event) {
        // Généralisé de Zombie à Monster (les deux goals n'exigent qu'un PathfinderMob, que
        // Monster étend) pour couvrir tout futur ennemi sans avoir à énumérer chaque type.
        if (event.getLevel().isClientSide() || !(event.getEntity() instanceof Monster monster)) {
            return;
        }

        // Le mannequin d'entraînement est un Monster (obligatoire pour que les tourelles le
        // ciblent, voir TrainingDummyEntity) mais ne doit surtout pas recevoir de goal : il est
        // censé rester planté là, pas partir attaquer le Cristal d'Eternia.
        if (monster instanceof TrainingDummyEntity) {
            return;
        }

        // EntityJoinLevelEvent se déclenche aussi au rechargement d'un chunk ou au
        // changement de dimension : sans ce test, un même monstre cumulerait plusieurs
        // fois le goal et attaquerait le cristal plusieurs fois par seconde.
        boolean alreadyAdded = monster.goalSelector.getAvailableGoals().stream()
                .anyMatch(wrapped -> wrapped.getGoal() instanceof RangedAttackEterniaCrystalGoal
                        || wrapped.getGoal() instanceof AttackPriorityTargetGoal);
        if (alreadyAdded) {
            return;
        }

        AttributeInstance followRange = monster.getAttribute(Attributes.FOLLOW_RANGE);
        if (followRange != null) {
            followRange.setBaseValue(MONSTER_FOLLOW_RANGE);
        }

        // Le TYPE d'IA vient du JSON de l'ennemi (init/EnemyBehavior, doc/data-driven/
        // ennemis.md §3) : "melee_priority" (goal à paliers Block > Corps à corps > Cristal >
        // Tourelle, puis SeekEterniaCrystalGoal) ou "ranged_crystal" (tir sur le cristal
        // uniquement, puis SeekEterniaCrystalGoal). Un monstre SANS définition (zombie
        // /summon d'un type sans JSON, stray, wither skeleton...) garde exactement la règle
        // d'avant la migration — distance pour tout AbstractSkeleton, mêlée sinon — pour
        // qu'aucun monstre ne perde l'IA qu'il avait.
        // Un monstre apparu SANS spawner (/summon, œuf) dont le type de mob est celui d'un ennemi
        // devient cet ennemi à part entière : il est marqué et reçoit ses stats, au lieu d'en
        // avoir seulement l'IA et l'XP. Le marquage persistant évite de les réappliquer au
        // rechargement du chunk.
        if (monster.getData(ModAttachments.ENEMY_ID).isEmpty()) {
            EnemyRegistry.idFor(monster.getType()).ifPresent(id -> {
                monster.setData(ModAttachments.ENEMY_ID, id.toString());
                EnemyDefinition definition = EnemyRegistry.byId(id);
                if (definition != null) {
                    definition.applyStats(monster);
                }
            });
        }

        // L'ennemi est celui marqué (par le spawner, ou juste au-dessus), sinon la règle d'avant.
        EnemyBehavior behavior = EnemyRegistry.definitionFor(monster)
                .map(EnemyDefinition::behavior)
                .orElseGet(() -> EnemyBehavior.legacyFor(monster));
        behavior.applyGoals(monster);
    }

    // Générique à TOUTE catégorie de tour (Blockade, Turret, ...) : filtre sur
    // AbstractTowerBlockEntity, pas une catégorie précise, sinon une nouvelle catégorie
    // (catégories sœurs, pas descendantes les unes des autres) échapperait silencieusement à
    // la vérification de mana/phase. Un seul handler, jamais dupliqué par catégorie.
    @SubscribeEvent
    public static void onTowerPlace(BlockEvent.EntityPlaceEvent event) {
        if (event.getLevel().isClientSide() || !(event.getEntity() instanceof Player player)) {
            return;
        }

        if (!(event.getLevel().getBlockEntity(event.getPos()) instanceof AbstractTowerBlockEntity tower)) {
            return;
        }

        if (!(event.getLevel() instanceof Level level)) {
            return;
        }

        // Décidé avec le joueur : les tours ne se posent qu'en Construction (pendant une
        // partie) ou à la Taverne (zone d'essai) — jamais pendant le Combat. Vérifié avant même
        // le mana, pour ne pas laisser croire qu'un refus vient d'un manque de mana alors que
        // c'est la phase qui bloque.
        GamePhase phase = GamePhase.of(level);
        if (!phase.allowsTowerBuilding()) {
            player.sendSystemMessage(Component.translatable("dungeon_defenders.tower.build_phase_only"));
            event.setCanceled(true);
            return;
        }

        // Gratuites à la Taverne (décidé avec le joueur, 2026-09-01) : il n'y a aucun monstre à
        // tuer dans le hub, donc aucune façon d'y gagner du mana — faire payer les essais les
        // rendrait impossibles au bout de deux ou trois tours.
        if (phase == GamePhase.TAVERN) {
            return;
        }

        int manaCost = tower.getManaCost();
        int currentMana = player.getData(ModAttachments.MANA);

        if (currentMana < manaCost) {
            player.sendSystemMessage(Component.translatable(
                    "dungeon_defenders.tower.not_enough_mana", manaCost, currentMana));
            // Annule le placement : NeoForge restaure le bloc précédent (via le BlockSnapshot)
            // et rend l'item au joueur, comme si la pose n'avait jamais eu lieu.
            event.setCanceled(true);
            return;
        }

        int newMana = currentMana - manaCost;
        player.setData(ModAttachments.MANA, newMana);
        player.syncData(ModAttachments.MANA);
        player.sendSystemMessage(Component.translatable(
                "dungeon_defenders.tower.mana_spent", manaCost, newMana, ModAttachments.MAX_MANA));
    }

    // Décidé avec le joueur (2026-08-26) : aucun bloc ne se casse en jeu, point - pas de
    // minage, pas de récolte, ce n'est pas ce genre de jeu. Générique à tout bloc (pas
    // seulement les tours), donc aucun cas particulier ailleurs dans le mod n'est nécessaire.
    // Réservé aux joueurs non créatifs : le créatif reste le seul moyen de construire/modifier
    // une map, même principe que partout ailleurs dans le mod (spawner, coffre de mana...).
    //
    // BreakBlockEvent (pas BlockEvent.BreakEvent, qui n'existe plus dans cette version) se
    // déclenche indépendamment côté client ET côté serveur (voir sa javadoc) : annulé sans
    // condition de camp pour stopper net la prédiction client autant que la casse réelle
    // côté serveur. Le message n'est envoyé que côté serveur (isClientSide() == false) pour
    // ne pas l'afficher en double (une fois localement côté client, une fois via le paquet
    // serveur).
    @SubscribeEvent
    public static void onBlockBreakAttempt(BreakBlockEvent event) {
        Player player = event.getPlayer();
        if (player.isCreative()) {
            return;
        }

        event.setCanceled(true);
        if (!event.getLevel().isClientSide()) {
            player.sendSystemMessage(Component.translatable("dungeon_defenders.block.break_disabled"));
        }
    }

    @SubscribeEvent
    public static void onPlayerJoin(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() || !(event.getEntity() instanceof Player player)) {
            return;
        }

        AttributeInstance maxHealthAttribute = player.getAttribute(Attributes.MAX_HEALTH);
        if (maxHealthAttribute == null) {
            return;
        }

        // Ne complète la vie que si le joueur était déjà à son ancien maximum, pour ne pas
        // effacer des dégâts en cours à chaque rejointe/changement de dimension (l'événement
        // se redéclenche aussi dans ces cas-là, comme pour onMonsterSpawn ci-dessus).
        boolean wasAtPreviousMax = player.getHealth() >= maxHealthAttribute.getValue();
        maxHealthAttribute.setBaseValue(PLAYER_MAX_HEALTH);
        if (wasAtPreviousMax) {
            player.setHealth((float) maxHealthAttribute.getValue());
        }
    }

    // Corrige le tout premier placement d'un joueur qui n'avait jamais rejoint ce monde — voir
    // ModAttachments.FIRST_SPAWN_HANDLED pour le pourquoi (setRespawnData, mis à jour à chaque
    // chargement du monde par TavernSpawn, ne suffit pas pour ce cas précis, retour en jeu
    // 2026-09-11). Le drapeau persistant garantit que ça ne se déclenche qu'une seule fois par
    // joueur, jamais aux reconnexions suivantes une fois sa position déjà correcte.
    @SubscribeEvent
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        Player player = event.getEntity();
        if (!player.level().isClientSide()) {
            // À chaque connexion, pas seulement la première : couvre aussi une sauvegarde
            // d'avant les armes de héros.
            HeroWeapons.ensure(player);
            // Menu de départ (Jouer / Modéliser des maps) : seulement pour qui peut modéliser, et seulement en Taverne
            // (pas au milieu d'une partie en cours).
            if (player instanceof ServerPlayer startPlayer && MapEditor.mayEdit(startPlayer)
                    && GamePhase.of(startPlayer.level()) == GamePhase.TAVERN) {
                startPlayer.connection.send(new com.github.c0c0tier.dungeon_defenders.network.OpenStartMenuPayload().toVanillaClientbound());
            }
            // Vitalité et Rapidité : modificateurs transitoires, à reposer à chaque connexion.
            HeroStat.applyAttributes(player);
            Equipment.applyAttributes(player);
        }
        if (player.level().isClientSide() || player.getData(ModAttachments.FIRST_SPAWN_HANDLED)) {
            return;
        }
        player.setData(ModAttachments.FIRST_SPAWN_HANDLED, true);

        if (!(player.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        BlockPos arrival = TavernSpawn.arrivalPos(serverLevel);
        player.teleportTo(arrival.getX() + 0.5, arrival.getY(), arrival.getZ() + 0.5);
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().isClientSide()) {
            return;
        }

        player.getFoodData().setFoodLevel(FULL_FOOD_LEVEL);
        player.getFoodData().setSaturation(FULL_SATURATION);

        // La tenue du héros reste sur le joueur : une vérification par seconde (item/HeroArmor).
        if (player.tickCount % 20 == 0) {
            HeroArmor.ensure(player);
        }

        if (player instanceof ServerPlayer serverPlayer) {
            tickAbilityChannel(serverPlayer);
        }
    }

    // Fait avancer la canalisation en cours du joueur, s'il y en a une — voir
    // PlayerAbilityChannels/ChannelAbility pour le raisonnement complet (pourquoi le serveur
    // est seul juge de quand ça s'arrête).
    private static void tickAbilityChannel(ServerPlayer player) {
        AbilitySlot slot = PlayerAbilityChannels.activeSlot(player.getUUID());
        if (slot == null) {
            return;
        }

        ChannelAbility ability = AbilityRegistry.resolveChannel(player, slot);
        BlockPos target = PlayerAbilityChannels.activeTarget(player.getUUID());

        if (ability == null || !ability.canContinue(player, target)) {
            PlayerAbilityChannels.stop(player.getUUID());
            return;
        }

        ability.applyTick(player, target);

        // Synchroniser le mana à chaque tick de canalisation serait vingt paquets par seconde
        // pour rien — un intervalle de quelques ticks reste largement assez réactif pour un
        // HUD.
        if (player.level().getGameTime() % MANA_SYNC_INTERVAL_TICKS == 0) {
            player.syncData(ModAttachments.MANA);
        }
    }

    // Interrompt le soin dès qu'un coup est encaissé — comportement confirmé pour Heal Self
    // dans le jeu de référence (voir HealAbility), volontairement PAS étendu à Repair ni Blood
    // Rage, qu'aucune source ne documente comme interrompues par des dégâts.
    @SubscribeEvent
    public static void onPlayerDamagedInterruptHeal(LivingDamageEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || event.getHealthDamage() <= 0.0F) {
            return;
        }
        if (PlayerAbilityChannels.activeSlot(player.getUUID()) == AbilitySlot.HEAL) {
            PlayerAbilityChannels.stop(player.getUUID());
            player.sendSystemMessage(Component.translatable("dungeon_defenders.ability.heal_interrupted"));
        }
    }

    // Un joueur a pris un dégât pendant le Combat : plus de multiplicateur "aucun dégât subi"
    // sur le bonus de fin de cette vague (voir ScoreKeeper). N'importe quelle source compte.
    @SubscribeEvent
    public static void onPlayerDamaged(LivingDamageEvent.Post event) {
        if (!(event.getEntity() instanceof Player player) || player.level().isClientSide()
                || event.getHealthDamage() <= 0.0F) {
            return;
        }
        Level level = player.level();
        if (level.getData(ModAttachments.GAME_PHASE) == GamePhase.COMBAT.ordinal()) {
            level.setData(ModAttachments.WAVE_PLAYER_DAMAGED, true);
        }
    }

    // Récompense de vague nettoyée : wave_clear_drops armes par joueur, chacune pour SON héros.
    // Posées à ses pieds en cours de partie ; rangées directement dans l'inventaire de la Forge
    // après la dernière vague, puisque la victoire renvoie tout le monde à la taverne et qu'un
    // objet resté au sol de la map serait perdu.
    private static void awardWaveClearLoot(Level level, boolean lastWave) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        int drops = GameBalance.getInt(BalanceValue.LOOT_WAVE_CLEAR_DROPS, false);
        int wave = level.getData(ModAttachments.CURRENT_WAVE);
        for (Player player : serverLevel.players()) {
            for (int i = 0; i < drops; i++) {
                LootWeapon weapon = LootGenerator.roll(serverLevel.getRandom(), HeroDefinition.of(player),
                        LootGenerator.rollRarity(serverLevel.getRandom()), wave);
                if (lastWave) {
                    Equipment.store(player, weapon);
                } else {
                    LootGenerator.drop(serverLevel, player.position(), weapon);
                }
            }
        }
    }

    // --- ARMES DE HÉROS (item/HeroWeapons) ---

    // Un joueur qui réapparaît retrouve son arme (elle n'est pas lâchée à la mort, voir plus bas).
    @SubscribeEvent
    public static void onPlayerRespawnGiveWeapon(PlayerEvent.PlayerRespawnEvent event) {
        if (!event.getEntity().level().isClientSide()) {
            HeroWeapons.ensure(event.getEntity());
            HeroStat.applyAttributes(event.getEntity());
            Equipment.applyAttributes(event.getEntity());
            // Le joueur réapparaît avec les PV max vanilla : on le remet à son vrai maximum.
            event.getEntity().setHealth(event.getEntity().getMaxHealth());
        }
    }

    // L'arme d'un héros ne se jette pas : l'objet au sol est annulé et l'arme rendue.
    @SubscribeEvent
    public static void onHeroWeaponTossed(ItemTossEvent event) {
        if (HeroWeapons.isHeroWeapon(event.getEntity().getItem().getItem()) || HeroArmor.isHeroArmor(event.getEntity().getItem().getItem())) {
            event.setCanceled(true);
            HeroWeapons.ensure(event.getPlayer());
        }
    }

    // ... et ne tombe pas à la mort du joueur : sinon un autre joueur pourrait la ramasser.
    @SubscribeEvent
    public static void onPlayerDropsHeroWeapon(LivingDropsEvent event) {
        if (event.getEntity() instanceof Player) {
            event.getDrops().removeIf(drop -> HeroWeapons.isHeroWeapon(drop.getItem().getItem()) || HeroArmor.isHeroArmor(drop.getItem().getItem()));
        }
    }

    // Bonus de niveau : tout ce qu'un joueur inflige à un monstre (arme, épée, sorts) est
    // multiplié par 1 + player_damage_per_level x (niveau - 1). Les tours ne sont pas concernées
    // (leurs dégâts n'ont pas de joueur pour source). Priorité haute : avant la corrosion, pour
    // que les deux bonus se multiplient dans un ordre fixe.
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onPlayerDamageLevelBonus(LivingIncomingDamageEvent event) {
        if (event.getEntity().level().isClientSide()
                || !(event.getEntity() instanceof Monster)
                || !(event.getSource().getEntity() instanceof Player player)) {
            return;
        }
        event.setAmount((float) (event.getAmount() * playerDamageMultiplier(player)));
    }

    /** Multiplicateur de dégâts d'un joueur selon son niveau : x1 au niveau 1. */
    public static double playerDamageMultiplier(Player player) {
        int level = Math.max(1, player.getData(ModAttachments.LEVEL));
        double levelBonus = 1.0D + (level - 1) * GameBalance.get(BalanceValue.PLAYER_DAMAGE_PER_LEVEL, false);
        // ... multiplié par la caractéristique Puissance (init/HeroStat).
        // ... et par l'arme de butin équipée (loot/Equipment).
        return levelBonus * (1.0D + HeroStat.POWER.bonus(player)) * Equipment.damageMultiplier(player);
    }

    // Corrosion (Projecteur d'acide de l'Alchimiste) : un monstre marqué subit plus de dégâts,
    // quelle qu'en soit la source. Incoming et non Post : c'est le seul moment où le montant
    // peut encore être modifié.
    @SubscribeEvent
    public static void onCorrodedMonsterHurt(LivingIncomingDamageEvent event) {
        if (event.getEntity().level().isClientSide() || !(event.getEntity() instanceof Monster monster)) {
            return;
        }
        double factor = Corrosion.factor(monster);
        if (factor != 1.0D) {
            event.setAmount((float) (event.getAmount() * factor));
        }
    }

    @SubscribeEvent
    public static void onMonsterDeath(LivingDeathEvent event) {
        Level level = event.getEntity().level();
        if (level.isClientSide() || !(event.getEntity() instanceof Monster monster)) {
            return;
        }

        // Décidé avec le joueur : tous les monstres, à chaque mort, quelle que soit la phase
        // (contrairement au comptage de vague juste en dessous, qui reste Combat uniquement).
        if (level instanceof ServerLevel serverLevel) {
            serverLevel.addFreshEntity(new ManaCrystalEntity(
                    serverLevel, monster.getX(), monster.getY(), monster.getZ(), ManaCrystalType.SMALL.value()));

            // Condenseur de mana (Alchimiste) : un cristal en plus si le monstre meurt dans le
            // rayon d'un condenseur.
            int bonusMana = ManaCondenserBlockEntity.condenseAt(serverLevel, monster.position());
            if (bonusMana > 0) {
                serverLevel.addFreshEntity(new ManaCrystalEntity(
                        serverLevel, monster.getX(), monster.getY(), monster.getZ(), bonusMana));
            }
        }

        awardExperienceAndScore(level, monster);

        // Ne compte que les morts pendant le combat : un zombie qui traîne encore en phase
        // de construction (rechargement de chunk, etc.) ne doit pas fausser le compteur.
        if (level.getData(ModAttachments.GAME_PHASE) != GamePhase.COMBAT.ordinal()) {
            return;
        }

        // Butin : un monstre tué en Combat a une petite chance de lâcher une arme, pour le héros
        // d'un des joueurs présents (loot/LootGenerator).
        if (level instanceof ServerLevel lootLevel
                && lootLevel.getRandom().nextDouble() < GameBalance.get(BalanceValue.LOOT_DROP_CHANCE, false)) {
            LootGenerator.drop(lootLevel, monster.position(),
                    LootGenerator.rollFor(lootLevel, level.getData(ModAttachments.CURRENT_WAVE)));
        }

        int killed = level.getData(ModAttachments.WAVE_ENEMIES_KILLED) + 1;
        level.setData(ModAttachments.WAVE_ENEMIES_KILLED, killed);
        level.syncData(ModAttachments.WAVE_ENEMIES_KILLED);

        // total > 0 : évite un retour en Construction immédiat si aucun spawner actif n'a
        // encore pu contribuer au total (ex. mort d'un monstre resté du combat précédent
        // avant qu'un spawner n'ait retick).
        int total = level.getData(ModAttachments.WAVE_ENEMIES_TOTAL);
        if (total > 0 && killed >= total) {
            // Capturé avant enterBuild/onVictory, qui font tous les deux avancer/réinitialiser
            // current_wave : c'est la vague qu'on vient de nettoyer qui détermine la victoire,
            // pas celle qui suit.
            // Bonus de fin de vague (et ses multiplicateurs "aucun dégât"), crédité pendant que
            // la vague et son suivi de dégâts sont encore ceux qu'on vient de terminer.
            ScoreKeeper.awardWaveCleared(level);

            boolean wasLastWave = level.getData(ModAttachments.CURRENT_WAVE) >= ModAttachments.waveCount(level);
            // Avant le changement de phase : la récompense a la force de la vague qu'on termine.
            awardWaveClearLoot(level, wasLastWave);
            if (wasLastWave) {
                PhaseTransitions.onVictory(level);
            } else {
                PhaseTransitions.enterBuild(level);
                level.players().forEach(player -> player.sendSystemMessage(
                        Component.translatable("dungeon_defenders.spawner.wave_cleared")));
            }
        }
    }

    // Score de la carte (Level) + XP de personnage (joueur) pour chaque monstre tué, quelle
    // que soit la phase — même inconditionnel que le drop de cristal de mana ci-dessus. Décidé
    // avec le joueur : partagé entre TOUS les joueurs présents plutôt qu'attribué à celui qui a
    // porté le coup fatal, parce que ce sont surtout les tours qui tuent dans ce mod (aucune
    // notion de "quel joueur a tué quoi" n'existe aujourd'hui) — même logique co-op que le
    // ramassage des cristaux de mana, ouvert à tous.
    private static void awardExperienceAndScore(Level level, Monster monster) {
        // "xp_value" du JSON de l'ennemi ; EnemyRegistry.DEFAULT_XP_VALUE (5, comme avant) pour
        // un monstre sans définition.
        int xpValue = EnemyRegistry.xpValueFor(monster);

        // Pas d'ennemi associé (donc pas d'icône dans le popup) si ce monstre n'a pas de
        // définition — même repli qu'avant la migration.
        ScoreKeeper.grant(level, xpValue, ScoreSource.MONSTER_KILLED, EnemyRegistry.idFor(monster));

        for (Player player : level.players()) {
            grantExperience(player, xpValue);
        }
    }

    // Boucle plutôt qu'un seul passage : un gros gain d'XP peut franchir plusieurs paliers d'un
    // coup. Le palier de chaque niveau suit la courbe data-driven d'ExperienceCurve
    // (balance/progression.json) ; au niveau maximum (80 par défaut) on ne gagne plus d'XP.
    public static void grantExperience(Player player, int xpValue) {
        int level = player.getData(ModAttachments.LEVEL);
        if (ExperienceCurve.isMaxLevel(level, false)) {
            return;
        }
        long experience = (long) player.getData(ModAttachments.EXPERIENCE) + Math.max(0, xpValue);

        while (!ExperienceCurve.isMaxLevel(level, false)
                && experience >= ExperienceCurve.required(level, false)) {
            experience -= ExperienceCurve.required(level, false);
            level++;
        }
        if (ExperienceCurve.isMaxLevel(level, false)) {
            experience = 0;
        }

        boolean leveledUp = level != player.getData(ModAttachments.LEVEL);

        player.setData(ModAttachments.EXPERIENCE, (int) experience);
        player.syncData(ModAttachments.EXPERIENCE);
        player.setData(ModAttachments.LEVEL, level);
        player.syncData(ModAttachments.LEVEL);

        if (leveledUp) {
            player.sendSystemMessage(Component.translatable("dungeon_defenders.level.up", level));
            int points = HeroStat.available(player);
            if (points > 0) {
                player.sendSystemMessage(Component.translatable("dungeon_defenders.stats.points_to_spend", points));
            }
            celebrateLevelUp(player);
        }
    }

    // Son et particules du passage de niveau, joués par le serveur pour que TOUS les joueurs
    // proches les perçoivent (la bannière à l'écran, elle, n'est que pour le joueur concerné —
    // voir ProgressionFeedbackOverlay). Le son vanilla de passage de niveau est repris tel quel.
    private static void celebrateLevelUp(Player player) {
        if (!(player.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        serverLevel.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, LEVEL_UP_SOUND_VOLUME, 1.0F);
        serverLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                player.getX(), player.getY() + player.getBbHeight() / 2.0D, player.getZ(),
                LEVEL_UP_PARTICLE_COUNT, 0.4D, 0.6D, 0.4D, 0.0D);
    }

    // Les monstres de ce mod n'ont thématiquement aucune raison de donner de la vraie XP
    // Minecraft (le système "experience" du mod est déjà séparé et sans rapport) — annulé ici
    // plutôt que laissé tel quel. Empêche aussi un vrai risque de bug : ExperienceOrb fusionne
    // automatiquement les orbes proches de même valeur (voir ManaCrystalEntity), une vraie
    // orbe d'XP vanilla pourrait sinon fusionner avec un cristal de mana et corrompre le
    // ramassage.
    @SubscribeEvent
    public static void onExperienceDrop(LivingExperienceDropEvent event) {
        if (event.getEntity() instanceof Monster) {
            event.setCanceled(true);
        }
    }

    // SUPPRIMÉ en fusionnant feature/mana-crystals et feature/tower-removal (intégration
    // locale de test, 2026-08-26) : ce handler existait sur feature/mana-crystals pour
    // rembourser du mana au clic-pioche, avant que feature/tower-removal n'introduise la
    // touche dédiée (voir ModNetworking.handleRemoveTower, même TOWER_MANA_REFUND_RATIO) comme
    // unique vraie façon de retirer une tour, ET onBlockBreakAttempt ci-dessus qui annule déjà
    // toute casse de bloc en survie. Les deux mécanismes ensemble auraient été exploitables :
    // onTowerBreak ne vérifiait pas event.isCanceled() avant de créditer le remboursement, donc
    // un joueur non créatif aurait pu obtenir du mana gratuit en "cassant" une tour dont la
    // casse était en fait annulée par onBlockBreakAttempt, sans jamais la détruire pour de vrai.
    // À régler pour de vrai quand ces deux PR seront réconciliées (celle qui merge en second
    // devra retirer ce handler du même coup) — voir la conversation avec le joueur.
}
