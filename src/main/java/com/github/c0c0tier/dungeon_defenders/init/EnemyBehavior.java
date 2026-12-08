package com.github.c0c0tier.dungeon_defenders.init;

import com.github.c0c0tier.dungeon_defenders.DungeonDefendersMod;
import com.github.c0c0tier.dungeon_defenders.entity.ai.AttackPriorityTargetGoal;
import com.github.c0c0tier.dungeon_defenders.entity.ai.RangedAttackEterniaCrystalGoal;
import com.github.c0c0tier.dungeon_defenders.entity.ai.SeekEterniaCrystalGoal;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.monster.skeleton.AbstractSkeleton;

import java.util.Map;
import java.util.Optional;

// "Types de comportement en Java, paramètres en JSON" (doc/data-driven/ennemis.md, §3) : le
// code définit un petit nombre de TYPES d'IA ; chaque JSON d'ennemi choisit le sien via
// "behavior": { "type": ..., ...paramètres }. Aucune logique d'IA n'est décrite en JSON.
//
// Les deux types reproduisent exactement la répartition qui existait avant (le test
// `instanceof AbstractSkeleton` de ModEvents.onMonsterSpawn), avec les mêmes goals, les mêmes
// priorités et les mêmes valeurs par défaut — voir legacyFor(...), qui sert aussi de repli pour
// tout monstre sans définition.
//
// Pas de registre NeoForge pour les types : une simple table suffit tant qu'aucun addon n'a
// besoin d'ajouter les siens.
public sealed interface EnemyBehavior permits EnemyBehavior.MeleePriority, EnemyBehavior.RangedCrystal,
        EnemyBehavior.Hatching, EnemyBehavior.TowerFreezer, EnemyBehavior.AmberBoss {

    Identifier MELEE_PRIORITY_ID = Identifier.fromNamespaceAndPath(DungeonDefendersMod.MODID, "melee_priority");
    Identifier RANGED_CRYSTAL_ID = Identifier.fromNamespaceAndPath(DungeonDefendersMod.MODID, "ranged_crystal");
    Identifier HATCHING_ID = Identifier.fromNamespaceAndPath(DungeonDefendersMod.MODID, "hatching");
    Identifier TOWER_FREEZER_ID = Identifier.fromNamespaceAndPath(DungeonDefendersMod.MODID, "tower_freezer");
    Identifier AMBER_BOSS_ID = Identifier.fromNamespaceAndPath(DungeonDefendersMod.MODID, "amber_boss");

    /** Ajoute les goals de ce comportement au monstre qui vient d'apparaître. */
    void applyGoals(PathfinderMob mob);

    Identifier typeId();

    /**
     * Mêlée à paliers de priorité (Block > Corps à corps > Cristal > Tourelle), puis convergence
     * vers le cristal. Un seul paramètre, optionnel : damage_per_hit. Sans lui, les dégâts restent
     * lus dans Config.DAMAGE_PER_HIT ; les vitesses sont des constantes des goals.
     */
    record MeleePriority(Optional<Integer> damagePerHit) implements EnemyBehavior {
        public static final MeleePriority INSTANCE = new MeleePriority(Optional.empty());
        // "damage_per_hit" optionnel (2026-11-10) : absent, les dégâts restent ceux de la config
        // (damagePerHit), comme avant — c'est le cas du zombie livré.
        static final MapCodec<MeleePriority> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                Codec.intRange(0, Integer.MAX_VALUE).optionalFieldOf("damage_per_hit").forGetter(MeleePriority::damagePerHit)
        ).apply(instance, MeleePriority::new));

        @Override
        public void applyGoals(PathfinderMob mob) {
            mob.goalSelector.addGoal(0, new AttackPriorityTargetGoal(mob, this.damagePerHit));
            mob.goalSelector.addGoal(1, new SeekEterniaCrystalGoal(mob));
        }

        @Override
        public Identifier typeId() {
            return MELEE_PRIORITY_ID;
        }
    }

    /**
     * Tir à distance sur le cristal uniquement (ignore Blockade/Turret), puis convergence vers le
     * cristal hors de portée. Paramètres optionnels, défauts = constantes historiques de
     * RangedAttackEterniaCrystalGoal.
     */
    record RangedCrystal(int damagePerShot, int ticksBetweenShots, double shootRange) implements EnemyBehavior {
        public static final RangedCrystal DEFAULTS = new RangedCrystal(
                RangedAttackEterniaCrystalGoal.DEFAULT_DAMAGE_PER_HIT,
                RangedAttackEterniaCrystalGoal.DEFAULT_TICKS_BETWEEN_SHOTS,
                RangedAttackEterniaCrystalGoal.DEFAULT_SHOOT_RANGE);

        static final MapCodec<RangedCrystal> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                Codec.intRange(0, Integer.MAX_VALUE).optionalFieldOf("damage_per_shot", DEFAULTS.damagePerShot)
                        .forGetter(RangedCrystal::damagePerShot),
                Codec.intRange(1, Integer.MAX_VALUE).optionalFieldOf("ticks_between_shots", DEFAULTS.ticksBetweenShots)
                        .forGetter(RangedCrystal::ticksBetweenShots),
                Codec.doubleRange(0.5D, 256.0D).optionalFieldOf("shoot_range", DEFAULTS.shootRange)
                        .forGetter(RangedCrystal::shootRange)
        ).apply(instance, RangedCrystal::new));

        @Override
        public void applyGoals(PathfinderMob mob) {
            mob.goalSelector.addGoal(1, new RangedAttackEterniaCrystalGoal(mob, this.damagePerShot, this.ticksBetweenShots, this.shootRange));
            mob.goalSelector.addGoal(2, new SeekEterniaCrystalGoal(mob));
        }

        @Override
        public Identifier typeId() {
            return RANGED_CRYSTAL_ID;
        }
    }

    // --- Ambreval (doc/DEMANDE_ATELIER_CAMPAGNE_THEMATIQUE.md) : la mêlée habituelle, plus une mécanique ---

    /** La Chrysalide d'ambre : pas tuée en {@code hatch_ticks}, elle éclot en {@code count} ennemis {@code into}. */
    record Hatching(Optional<Integer> damagePerHit, int hatchTicks, Identifier into, int count) implements EnemyBehavior {
        static final MapCodec<Hatching> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                Codec.intRange(0, Integer.MAX_VALUE).optionalFieldOf("damage_per_hit").forGetter(Hatching::damagePerHit),
                Codec.intRange(20, 72000).optionalFieldOf("hatch_ticks", 400).forGetter(Hatching::hatchTicks),
                Identifier.CODEC.fieldOf("into").forGetter(Hatching::into),
                Codec.intRange(1, 8).optionalFieldOf("count", 3).forGetter(Hatching::count)
        ).apply(instance, Hatching::new));

        @Override
        public void applyGoals(PathfinderMob mob) {
            mob.goalSelector.addGoal(-1, new com.github.c0c0tier.dungeon_defenders.ambreval.HatchGoal(mob, this));
            new MeleePriority(this.damagePerHit).applyGoals(mob);
        }

        @Override
        public Identifier typeId() {
            return HATCHING_ID;
        }
    }

    /**
     * Le Résinier figé : une tour à {@code seek_range} blocs le détourne, il la fige {@code freeze_ticks}, puis reprend
     * sa route ({@code cooldown_ticks} avant la suivante). À sa mort, une flaque ralentit les monstres.
     */
    record TowerFreezer(Optional<Integer> damagePerHit, double seekRange, int freezeTicks, int cooldownTicks,
            double puddleRadius, int puddleTicks) implements EnemyBehavior {
        static final MapCodec<TowerFreezer> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                Codec.intRange(0, Integer.MAX_VALUE).optionalFieldOf("damage_per_hit").forGetter(TowerFreezer::damagePerHit),
                Codec.doubleRange(1.0D, 32.0D).optionalFieldOf("seek_range", 6.0D).forGetter(TowerFreezer::seekRange),
                Codec.intRange(1, 6000).optionalFieldOf("freeze_ticks", 160).forGetter(TowerFreezer::freezeTicks),
                Codec.intRange(0, 6000).optionalFieldOf("cooldown_ticks", 200).forGetter(TowerFreezer::cooldownTicks),
                Codec.doubleRange(0.5D, 8.0D).optionalFieldOf("puddle_radius", 2.5D).forGetter(TowerFreezer::puddleRadius),
                Codec.intRange(0, 6000).optionalFieldOf("puddle_ticks", 160).forGetter(TowerFreezer::puddleTicks)
        ).apply(instance, TowerFreezer::new));

        @Override
        public void applyGoals(PathfinderMob mob) {
            mob.goalSelector.addGoal(-1, new com.github.c0c0tier.dungeon_defenders.ambreval.FreezeTowerGoal(mob, this));
            new MeleePriority(this.damagePerHit).applyGoals(mob);
        }

        @Override
        public Identifier typeId() {
            return TOWER_FREEZER_ID;
        }
    }

    /** Le Scarabée-Reliquaire : crachat, appel de {@code calls}, puis bonds sous la moitié de ses PV. */
    record AmberBoss(Optional<Integer> damagePerHit, int spitIntervalTicks, int slowTicks, Identifier calls, int callCount,
            int callIntervalTicks, int leapIntervalTicks) implements EnemyBehavior {
        static final MapCodec<AmberBoss> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                Codec.intRange(0, Integer.MAX_VALUE).optionalFieldOf("damage_per_hit").forGetter(AmberBoss::damagePerHit),
                Codec.intRange(20, 6000).optionalFieldOf("spit_interval_ticks", 160).forGetter(AmberBoss::spitIntervalTicks),
                Codec.intRange(1, 6000).optionalFieldOf("slow_ticks", 200).forGetter(AmberBoss::slowTicks),
                Identifier.CODEC.fieldOf("calls").forGetter(AmberBoss::calls),
                Codec.intRange(0, 8).optionalFieldOf("call_count", 2).forGetter(AmberBoss::callCount),
                Codec.intRange(20, 6000).optionalFieldOf("call_interval_ticks", 300).forGetter(AmberBoss::callIntervalTicks),
                Codec.intRange(20, 6000).optionalFieldOf("leap_interval_ticks", 120).forGetter(AmberBoss::leapIntervalTicks)
        ).apply(instance, AmberBoss::new));

        @Override
        public void applyGoals(PathfinderMob mob) {
            mob.goalSelector.addGoal(-1, new com.github.c0c0tier.dungeon_defenders.ambreval.AmberBossGoal(mob, this));
            new MeleePriority(this.damagePerHit).applyGoals(mob);
        }

        @Override
        public Identifier typeId() {
            return AMBER_BOSS_ID;
        }
    }

    Map<Identifier, MapCodec<? extends EnemyBehavior>> CODECS_BY_TYPE = Map.of(
            MELEE_PRIORITY_ID, MeleePriority.CODEC,
            RANGED_CRYSTAL_ID, RangedCrystal.CODEC,
            HATCHING_ID, Hatching.CODEC,
            TOWER_FREEZER_ID, TowerFreezer.CODEC,
            AMBER_BOSS_ID, AmberBoss.CODEC);

    // partialDispatch plutôt que dispatch : un "type" inconnu doit produire une ERREUR de parse
    // (le fichier est alors ignoré et loggé par le chargeur vanilla), pas une exception.
    Codec<EnemyBehavior> CODEC = Identifier.CODEC.partialDispatch(
            "type",
            behavior -> DataResult.success(behavior.typeId()),
            type -> {
                MapCodec<? extends EnemyBehavior> codec = CODECS_BY_TYPE.get(type);
                return codec != null
                        ? DataResult.success(codec)
                        : DataResult.error(() -> "Type de comportement d'ennemi inconnu : " + type
                                + " (connus : " + CODECS_BY_TYPE.keySet() + ")");
            });

    /**
     * Le comportement qu'aurait reçu ce monstre avant la migration : distance pour tout
     * AbstractSkeleton (squelette, stray, wither skeleton...), mêlée pour le reste. Utilisé en
     * repli pour tout monstre SANS définition (un zombie /summon d'un type sans JSON, un stray...) :
     * sans ça, ils perdraient l'IA qu'ils avaient avant.
     */
    static EnemyBehavior legacyFor(PathfinderMob mob) {
        return mob instanceof AbstractSkeleton ? RangedCrystal.DEFAULTS : MeleePriority.INSTANCE;
    }
}
