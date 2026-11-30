package com.github.c0c0tier.dungeon_defenders.init;

// Les réglages GLOBAUX d'équilibrage qu'un JSON peut modifier (doc/data-driven/equilibrage.md) :
// tout ce qui n'appartient ni à un ennemi ni à une tour en particulier. Chaque valeur vit dans
// data/<namespace>/dungeon_defenders/balance/<fichier>.json, sous la clé indiquée, et a ici sa
// valeur PAR DÉFAUT — celle d'avant la migration, utilisée telle quelle si le fichier manque ou
// est invalide.
//
// Ajouter un réglage : une ligne ici, sa clé dans le JSON correspondant, et lire
// GameBalance.get(...) là où la constante était utilisée. Rien d'autre (chargement, /reload,
// synchro client : tout est générique).
public enum BalanceValue {

    // balance/difficulty.json — multiplicateur du nombre d'ennemis par spawner (DifficultyScaling).
    DIFFICULTY_EASY_MULTIPLIER("difficulty", "easy_multiplier", 0.75D, 0.01D, false),
    DIFFICULTY_NORMAL_MULTIPLIER("difficulty", "normal_multiplier", 1.0D, 0.01D, false),
    DIFFICULTY_HARD_MULTIPLIER("difficulty", "hard_multiplier", 1.5D, 0.01D, false),
    // +10 % d'ennemis par vague au-delà de la première.
    PER_WAVE_INCREASE("difficulty", "per_wave_increase", 0.1D, 0.0D, false),

    // balance/towers.json — part du coût en mana rendue quand le joueur retire une tour.
    TOWER_REFUND_RATIO("towers", "refund_ratio", 0.5D, 0.0D, false),
    // Amélioration des tours (AbstractTowerBlockEntity) : niveau maximum, prix d'un niveau en
    // part du coût de pose, et bonus de PV/dégâts par niveau au-delà du premier (0.25 = +25 %).
    TOWER_MAX_LEVEL("towers", "max_level", 4.0D, 1.0D, true),
    TOWER_UPGRADE_COST_RATIO("towers", "upgrade_cost_ratio", 0.75D, 0.0D, false),
    TOWER_UPGRADE_STAT_BONUS("towers", "upgrade_stat_bonus", 0.25D, 0.0D, false),

    // balance/progression.json — courbe d'expérience (init/ExperienceCurve), choisie par le
    // joueur le 2026-11-30 : XP pour passer le niveau n = xp_base · n^exposant, où l'exposant
    // vaut xp_early_exponent + xp_early_exponent_per_level · n sous xp_curve_switch_level, puis
    // xp_exponent. max_level : niveau plafond (on n'y gagne plus d'XP), à relever quand du
    // contenu s'ajoutera.
    XP_BASE("progression", "xp_base", 80.0D, 1.0D, false),
    XP_EARLY_EXPONENT("progression", "xp_early_exponent", 2.5D, 0.0D, false),
    XP_EARLY_EXPONENT_PER_LEVEL("progression", "xp_early_exponent_per_level", 0.037D, 0.0D, false),
    XP_CURVE_SWITCH_LEVEL("progression", "xp_curve_switch_level", 20.0D, 1.0D, true),
    XP_EXPONENT("progression", "xp_exponent", 3.2D, 0.0D, false),
    MAX_LEVEL("progression", "max_level", 80.0D, 1.0D, true),

    // Caractéristiques (init/HeroStat) : points gagnés par niveau, plafond par caractéristique,
    // et ce que rapporte un point (PV pour la Vitalité ; 0.03 = +3 % pour les autres).
    STAT_POINTS_PER_LEVEL("progression", "stat_points_per_level", 1.0D, 0.0D, true),
    STAT_MAX_POINTS("progression", "stat_max_points", 20.0D, 0.0D, true),
    STAT_VITALITY_HEALTH_PER_POINT("progression", "vitality_health_per_point", 2.0D, 0.0D, false),
    STAT_POWER_DAMAGE_PER_POINT("progression", "power_damage_per_point", 0.03D, 0.0D, false),
    STAT_SWIFTNESS_SPEED_PER_POINT("progression", "swiftness_speed_per_point", 0.02D, 0.0D, false),
    STAT_TOWER_MASTERY_DAMAGE_PER_POINT("progression", "tower_mastery_damage_per_point", 0.03D, 0.0D, false),

    // balance/score.json — voir ScoreKeeper.
    // Bonus de score quand une vague est nettoyée, puis quand la map est gagnée.
    SCORE_WAVE_CLEAR_BONUS("score", "wave_clear_bonus", 50.0D, 0.0D, false),
    SCORE_VICTORY_BONUS("score", "victory_bonus", 200.0D, 0.0D, false),
    // Multiplicateurs du bonus de vague : aucun joueur blessé / cristal intact pendant la vague.
    SCORE_NO_PLAYER_DAMAGE_MULTIPLIER("score", "no_player_damage_multiplier", 1.5D, 1.0D, false),
    SCORE_NO_CRYSTAL_DAMAGE_MULTIPLIER("score", "no_crystal_damage_multiplier", 1.5D, 1.0D, false),
    // ... et aucune tour détruite par les monstres (une tour retirée par le joueur ne compte pas).
    SCORE_NO_TOWER_LOST_MULTIPLIER("score", "no_tower_lost_multiplier", 1.25D, 1.0D, false),
    // Multiplicateur de TOUT gain de score selon la difficulté choisie.
    SCORE_EASY_MULTIPLIER("score", "easy_multiplier", 0.75D, 0.0D, false),
    SCORE_NORMAL_MULTIPLIER("score", "normal_multiplier", 1.0D, 0.0D, false),
    SCORE_HARD_MULTIPLIER("score", "hard_multiplier", 1.5D, 0.0D, false),

    // balance/pacing.json — secondes entre le vote "prêt" unanime et le début du Combat
    // (CombatCountdown). 0 = démarrage immédiat.
    COMBAT_COUNTDOWN_SECONDS("pacing", "combat_countdown_seconds", 3.0D, 0.0D, true),

    // balance/loot.json — butin (loot/LootGenerator) : chance qu'un monstre tué en Combat lâche
    // une arme, armes offertes à chaque joueur quand une vague est nettoyée, et force gagnée par
    // le butin à chaque vague au-delà de la première (0.05 = +5 %).
    LOOT_DROP_CHANCE("loot", "drop_chance", 0.04D, 0.0D, false),
    LOOT_WAVE_CLEAR_DROPS("loot", "wave_clear_drops", 1.0D, 0.0D, true),
    LOOT_POWER_PER_WAVE("loot", "power_per_wave", 0.05D, 0.0D, false),

    // balance/weapons.json — armes de héros (item/HeroWeaponItem) : dégâts, portée du tir, rayon
    // de la zone touchée et recharge entre deux tirs.
    WEAPON_FLASK_DAMAGE("weapons", "flask_damage", 3.0D, 0.0D, false),
    WEAPON_FLASK_RANGE("weapons", "flask_range", 16.0D, 1.0D, false),
    WEAPON_FLASK_RADIUS("weapons", "flask_radius", 2.5D, 0.0D, false),
    WEAPON_FLASK_COOLDOWN_TICKS("weapons", "flask_cooldown_ticks", 14.0D, 1.0D, true),
    WEAPON_RIVET_DAMAGE("weapons", "rivet_damage", 4.0D, 0.0D, false),
    WEAPON_RIVET_RANGE("weapons", "rivet_range", 24.0D, 1.0D, false),
    WEAPON_RIVET_COOLDOWN_TICKS("weapons", "rivet_cooldown_ticks", 8.0D, 1.0D, true),
    WEAPON_STAFF_DAMAGE("weapons", "staff_damage", 3.0D, 0.0D, false),
    WEAPON_STAFF_RANGE("weapons", "staff_range", 10.0D, 1.0D, false),
    WEAPON_STAFF_RADIUS("weapons", "staff_radius", 1.5D, 0.0D, false),
    WEAPON_STAFF_COOLDOWN_TICKS("weapons", "staff_cooldown_ticks", 16.0D, 1.0D, true),
    // Bonus de dégâts de TOUT ce qu'un joueur inflige (arme, épée, sorts) par niveau au-delà du
    // premier : 0.05 = +5 % par niveau. C'est ce qui donne un effet au niveau du personnage.
    PLAYER_DAMAGE_PER_LEVEL("weapons", "player_damage_per_level", 0.05D, 0.0D, false);

    private final String file;
    private final String key;
    private final double defaultValue;
    private final double min;
    private final boolean integer;

    BalanceValue(String file, String key, double defaultValue, double min, boolean integer) {
        this.file = file;
        this.key = key;
        this.defaultValue = defaultValue;
        this.min = min;
        this.integer = integer;
    }

    /** Nom du fichier (sans extension) dans le dossier balance/. */
    public String file() {
        return this.file;
    }

    public String key() {
        return this.key;
    }

    public double defaultValue() {
        return this.defaultValue;
    }

    public double min() {
        return this.min;
    }

    public boolean isInteger() {
        return this.integer;
    }

    /** Identifiant unique sur le réseau : `<fichier>/<clé>`. */
    public String networkName() {
        return this.file + "/" + this.key;
    }
}
