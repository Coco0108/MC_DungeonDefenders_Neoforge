package com.github.c0c0tier.dungeon_defenders.item;

import com.github.c0c0tier.dungeon_defenders.DungeonDefendersMod;
import com.github.c0c0tier.dungeon_defenders.init.HeroDefinition;
import com.github.c0c0tier.dungeon_defenders.init.ModBlocks;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.world.item.equipment.Equippable;

import java.util.Map;
import java.util.function.Supplier;

/**
 * La tenue du héros : quatre pièces d'armure posées sur le joueur selon son héros, que les autres joueurs voient.
 * L'apparence est l'« equipment asset » {@code dungeon_defenders:<id du héros>} ({@code assets/.../equipment/}), posé sur
 * la pièce à l'équipement : un seul jeu d'objets sert à tous les héros. Comme l'arme (HeroWeapons), la tenue fait partie
 * du héros : on ne l'enlève pas, ne la jette pas, ne la perd pas à la mort. Aucune protection : c'est de l'apparence.
 */
public final class HeroArmor {

    private static final Map<EquipmentSlot, Supplier<Item>> PIECES = Map.of(
            EquipmentSlot.HEAD, ModBlocks.HERO_HELMET::get,
            EquipmentSlot.CHEST, ModBlocks.HERO_CHESTPLATE::get,
            EquipmentSlot.LEGS, ModBlocks.HERO_LEGGINGS::get,
            EquipmentSlot.FEET, ModBlocks.HERO_BOOTS::get);

    private HeroArmor() {
    }

    public static boolean isHeroArmor(Item item) {
        return PIECES.values().stream().anyMatch(piece -> piece.get() == item);
    }

    /** La pièce de tenue du héros pour cet emplacement, avec son apparence. */
    public static ItemStack piece(HeroDefinition hero, EquipmentSlot slot) {
        ItemStack stack = new ItemStack(PIECES.get(slot).get());
        stack.set(DataComponents.EQUIPPABLE, Equippable.builder(slot).setAsset(asset(hero)).setSwappable(false)
                .setDispensable(false).build());
        return stack;
    }

    private static ResourceKey<EquipmentAsset> asset(HeroDefinition hero) {
        return ResourceKey.create(EquipmentAssets.ROOT_ID, Identifier.fromNamespaceAndPath(DungeonDefendersMod.MODID, hero.id()));
    }

    /** Pose la tenue du héros du joueur, et retire toute pièce de tenue qui traîne ailleurs. */
    public static void ensure(Player player) {
        HeroDefinition hero = HeroDefinition.of(player);
        Inventory inventory = player.getInventory();
        // Hors des emplacements d'armure (sac, barre, main secondaire) : retirée.
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (!stack.isEmpty() && isHeroArmor(stack.getItem())) {
                inventory.setItem(slot, ItemStack.EMPTY);
            }
        }
        for (EquipmentSlot slot : PIECES.keySet()) {
            ItemStack worn = player.getItemBySlot(slot);
            Equippable current = worn.get(DataComponents.EQUIPPABLE);
            ResourceKey<EquipmentAsset> expected = asset(hero);
            boolean right = worn.getItem() == PIECES.get(slot).get() && current != null && current.assetId().filter(expected::equals).isPresent();
            if (!right) {
                player.setItemSlot(slot, piece(hero, slot));
            }
        }
    }
}
