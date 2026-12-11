package com.github.c0c0tier.dungeon_defenders.client.gui;

import com.github.c0c0tier.dungeon_defenders.DungeonDefendersMod;
import com.github.c0c0tier.dungeon_defenders.ability.HeroAbility;
import com.github.c0c0tier.dungeon_defenders.init.HeroDefinition;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

import java.util.HashMap;
import java.util.Map;

/**
 * Les images propres aux héros et à leurs sorts, quand elles existent ; sinon l'objet qui les représentait jusque-là
 * (l'icône du héros, l'objet du sort). Aucune image n'est obligatoire : on peut en ajouter une à la fois.
 * <ul>
 *   <li>Portrait d'un héros : {@code textures/gui/hero/<id du héros>.png}, 32 × 32 px.</li>
 *   <li>Icône d'un sort : {@code textures/gui/ability/<id du sort>.png}, 16 × 16 px. L'id est le dernier mot de sa clé
 *       de langue ({@code dungeon_defenders.ability.<id>}).</li>
 * </ul>
 */
public final class HeroArt {

    public static final int PORTRAIT_SIZE = 32;
    public static final int ABILITY_ICON_SIZE = 16;

    private static final Map<Identifier, Boolean> EXISTS = new HashMap<>();

    private HeroArt() {
    }

    /** Dessine le portrait du héros en {@code size} px de côté (32 sans échelle) ; à défaut, son objet, mis à l'échelle. */
    public static void portrait(GuiGraphicsExtractor g, HeroDefinition hero, int x, int y, int size) {
        Identifier id = Identifier.fromNamespaceAndPath(DungeonDefendersMod.MODID, "textures/gui/hero/" + hero.id() + ".png");
        if (exists(id)) {
            g.blit(RenderPipelines.GUI_TEXTURED, id, x, y, 0, 0, size, size, PORTRAIT_SIZE, PORTRAIT_SIZE);
        } else {
            g.pose().pushMatrix();
            g.pose().translate(x, y);
            g.pose().scale(size / 16.0F);
            g.item(new ItemStack(hero.icon()), 0, 0);
            g.pose().popMatrix();
        }
    }

    /** Dessine l'icône du sort (16 × 16) ; à défaut, son objet. */
    public static void abilityIcon(GuiGraphicsExtractor g, HeroAbility ability, int x, int y) {
        String key = ability.displayName().getContents() instanceof TranslatableContents translatable ? translatable.getKey() : "";
        String name = key.substring(key.lastIndexOf('.') + 1);
        Identifier id = Identifier.fromNamespaceAndPath(DungeonDefendersMod.MODID, "textures/gui/ability/" + name + ".png");
        if (!name.isEmpty() && exists(id)) {
            g.blit(RenderPipelines.GUI_TEXTURED, id, x, y, 0, 0, ABILITY_ICON_SIZE, ABILITY_ICON_SIZE, ABILITY_ICON_SIZE, ABILITY_ICON_SIZE);
        } else {
            g.item(new ItemStack(ability.icon()), x, y);
        }
    }

    /** Vidé à l'ouverture de l'écran de choix : une image ajoutée ou rechargée (F3 + T) est vue sans redémarrer. */
    public static void clearCache() {
        EXISTS.clear();
    }

    private static boolean exists(Identifier id) {
        return EXISTS.computeIfAbsent(id, key -> Minecraft.getInstance().getResourceManager().getResource(key).isPresent());
    }
}
