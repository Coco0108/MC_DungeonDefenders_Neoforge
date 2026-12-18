package com.github.c0c0tier.dungeon_defenders.init;

import com.github.c0c0tier.dungeon_defenders.ability.BloodRageAbility;
import com.github.c0c0tier.dungeon_defenders.ability.BurstAbility;
import com.github.c0c0tier.dungeon_defenders.ability.CatalysisAbility;
import com.github.c0c0tier.dungeon_defenders.ability.ChannelAbility;
import com.github.c0c0tier.dungeon_defenders.ability.CircularSliceAbility;
import com.github.c0c0tier.dungeon_defenders.ability.EarthquakeAbility;
import com.github.c0c0tier.dungeon_defenders.ability.EmergencyRepairAbility;
import com.github.c0c0tier.dungeon_defenders.ability.ForceFieldAbility;
import com.github.c0c0tier.dungeon_defenders.ability.FrostFlaskAbility;
import com.github.c0c0tier.dungeon_defenders.ability.StoneSkinAbility;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;

import java.util.List;
import java.util.Locale;
import java.util.function.Supplier;

// Catalogue des héros jouables — même rôle que TowerDefinition pour les tours : un membre par
// héros, commun au client (écran de choix, filtrage de la roue) et au serveur (validation de
// PlaceTowerPayload).
//
// **Pourquoi cet enum arrive avant les compétences et les armes** : décidé avec le joueur
// (2026-09-03), on construit UN héros complet plutôt que les tours des quatre. La classe de base
// une fois, les différences ensuite — exactement le principe déjà appliqué aux tours
// (AbstractTowerBlockEntity porte le commun, chaque tour concrète ne fixe que ses stats).
// Ajouter un héros deviendra une entrée ici plus ses tours, sans toucher au reste.
//
// Deux membres depuis le 2026-11-16 : l'Écuyer (tours et sorts repris du plan d'origine) et
// l'Alchimiste (conception propre au mod).
public enum HeroDefinition {

    // Circular Slice et Blood Rage : les deux sorts de l'Écuyer confirmés dans le jeu de
    // référence (2026-09-03, voir doc/02-gameplay.md) — pas des sorts inventés. Heal et Repair
    // ne sont PAS ici : génériques à tout héros, voir HealAbility/RepairAbility.
    SQUIRE("squire", List.of(
            TowerDefinition.SPIKE_BLOCKADE,
            TowerDefinition.BOUNCER_BLOCKADE,
            TowerDefinition.SLICE_N_DICE_BLOCKADE,
            TowerDefinition.HARPOON_TURRET,
            TowerDefinition.BOWLING_BALL_TURRET,
            TowerDefinition.MORTAR_TURRET),
            CircularSliceAbility.INSTANCE, BloodRageAbility.INSTANCE, () -> ModBlocks.SQUIRE_SWORD.get()),

    // Deuxième héros (2026-11-16), de conception propre au mod : ni ses tours ni ses sorts ne
    // viennent du jeu de référence. Un héros de soutien : ses tours ralentissent, fragilisent,
    // renforcent les voisines et rapportent du mana, là où l'Écuyer bloque et frappe. Ajouté EN
    // FIN d'enum : l'attachment HERO est persisté par nom, mais synchronisé par ordinal.
    ALCHEMIST("alchemist", List.of(
            TowerDefinition.VOLATILE_VAT,
            TowerDefinition.FROST_STILL,
            TowerDefinition.ACID_SPRAYER,
            TowerDefinition.FLASK_LAUNCHER,
            TowerDefinition.CATALYST_PYLON,
            TowerDefinition.MANA_CONDENSER),
            FrostFlaskAbility.INSTANCE, CatalysisAbility.INSTANCE, () -> ModBlocks.ALCHEMIST_FLASKS.get()),

    // Troisième héros (2026-11-16), lui aussi de conception propre au mod : des machines. Deux
    // tourelles aux profils opposés, et de quoi faire durer une défense (mur qui se répare,
    // station de réparation, sorts qui soignent ou protègent les tours).
    ENGINEER("engineer", List.of(
            TowerDefinition.IRON_BARRICADE,
            TowerDefinition.REPEATER_TURRET,
            TowerDefinition.LONGSHOT_TURRET,
            TowerDefinition.PISTON_SLAMMER,
            TowerDefinition.MAGNET_COIL,
            TowerDefinition.REPAIR_STATION),
            EmergencyRepairAbility.INSTANCE, ForceFieldAbility.INSTANCE, () -> ModBlocks.ENGINEER_RIVET_GUN.get()),

    // Quatrième héros (2026-11-16), de conception propre au mod : la terre. Il contrôle le
    // terrain (enliser, projeter), frappe fort sur peu de cibles, et sa Pierre de vie est la
    // seule tour qui soigne les joueurs.
    GEOMANCER("geomancer", List.of(
            TowerDefinition.THORN_HEDGE,
            TowerDefinition.MUD_TOTEM,
            TowerDefinition.GEYSER,
            TowerDefinition.BOULDER_THROWER,
            TowerDefinition.CRYSTAL_SPIRE,
            TowerDefinition.LIFESTONE),
            EarthquakeAbility.INSTANCE, StoneSkinAbility.INSTANCE, () -> ModBlocks.GEOMANCER_STAFF.get()),

    // Cinquième héros (2026-12-08), d'Ambreval : la Résinière, imaginée avec l'Atelier. Elle fige (gouge, Coulée
    // d'ambre, Racine-piège), détourne (Mue) et fait durer la défense (Gouttière qui grandit, Bouture). Ajoutée EN FIN
    // d'enum, comme l'Alchimiste : l'attachment HERO est synchronisé par ordinal.
    RESINIERE("resiniere", List.of(
            TowerDefinition.BLEEDING_GUTTER,
            TowerDefinition.FIREFLY_LANTERN,
            TowerDefinition.TRUNK_HIVE,
            TowerDefinition.RESIN_PRESS,
            TowerDefinition.ROOT_TRAP,
            TowerDefinition.CUTTING),
            com.github.c0c0tier.dungeon_defenders.ability.AmberFlowAbility.INSTANCE,
            com.github.c0c0tier.dungeon_defenders.ability.MoltAbility.INSTANCE, () -> ModBlocks.RESINIERE_GOUGE.get());

    /** Héros attribué à un joueur qui n'a jamais choisi — voir ModAttachments.HERO. */
    public static final HeroDefinition DEFAULT = SQUIRE;

    private final String id;
    private final List<TowerDefinition> towers;
    private final BurstAbility spell1;
    private final ChannelAbility spell2;
    private final Supplier<? extends Item> weapon;

    HeroDefinition(String id, List<TowerDefinition> towers, BurstAbility spell1, ChannelAbility spell2,
            Supplier<? extends Item> weapon) {
        this.weapon = weapon;
        this.id = id;
        this.towers = towers;
        this.spell1 = spell1;
        this.spell2 = spell2;
    }

    public String id() {
        return this.id;
    }

    /** Les tours que ce héros peut poser, dans l'ordre où la roue les présente. */
    public List<TowerDefinition> towers() {
        return this.towers;
    }

    /** Sort de l'emplacement SPELL_1 — toujours une compétence en salve, voir BurstAbility. */
    public BurstAbility spell1() {
        return this.spell1;
    }

    /** Sort de l'emplacement SPELL_2 — toujours une compétence maintenue, voir ChannelAbility. */
    public ChannelAbility spell2() {
        return this.spell2;
    }

    public Component displayName() {
        return Component.translatable("dungeon_defenders.hero." + this.id);
    }

    public Component description() {
        return Component.translatable("dungeon_defenders.hero." + this.id + ".description");
    }

    /** L'arme du héros, donnée automatiquement au joueur (item/HeroWeapons). */
    public Item weapon() {
        return this.weapon.get();
    }

    /** Icône de l'écran de choix : l'arme du héros, faute de portrait dédié. */
    public Item icon() {
        return weapon();
    }

    public String translationKey() {
        return "dungeon_defenders.hero." + this.name().toLowerCase(Locale.ROOT);
    }

    /** Le héros de ce joueur, lu depuis l'attachment. */
    public static HeroDefinition of(Player player) {
        return values()[player.getData(ModAttachments.HERO)];
    }

    /** @return vrai si ce héros peut poser cette tour — l'autorité vit côté serveur. */
    public boolean canPlace(TowerDefinition tower) {
        return this.towers.contains(tower);
    }
}
