package com.github.c0c0tier.dungeon_defenders.client.gui;

import com.github.c0c0tier.dungeon_defenders.ability.BurstAbility;
import com.github.c0c0tier.dungeon_defenders.ability.ChannelAbility;
import com.github.c0c0tier.dungeon_defenders.ability.HealAbility;
import com.github.c0c0tier.dungeon_defenders.ability.HeroAbility;
import com.github.c0c0tier.dungeon_defenders.ability.RepairAbility;
import com.github.c0c0tier.dungeon_defenders.client.ClientAbilityState;
import com.github.c0c0tier.dungeon_defenders.init.AbilitySlot;
import com.github.c0c0tier.dungeon_defenders.init.HeroDefinition;
import com.github.c0c0tier.dungeon_defenders.init.ModAttachments;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.KeyMapping;
import com.github.c0c0tier.dungeon_defenders.client.ModKeyMappings;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.gui.GuiLayer;

// Quatre emplacements de compétences (cadres de laiton, style v6, voir HudStyle) en bas à gauche de l'écran, juste à droite des losanges
// vie/mana (voir HudLayout), au-dessus de la barre d'expérience — comme dans le jeu de
// référence : soin sur soi, sort 1 du héros, sort 2 du héros, réparation de tour, dans cet
// ordre, de gauche à droite. Même ordre que init.AbilitySlot et ModKeyMappings.ABILITY_KEYS.
//
// Chaque slot affiche l'icône de sa compétence (HealAbility/RepairAbility sont génériques ;
// spell1()/spell2() viennent du héros du joueur), et son état :
//  - en recharge (compétence en salve) : un voile sombre qui descend, et les secondes restantes ;
//  - en cours de canalisation : bordure claire ;
//  - mana insuffisant pour la lancer : emplacement entièrement grisé.
// La recharge et la canalisation viennent de ClientAbilityState ; le serveur reste seul juge.
public class AbilitySlotsOverlay implements GuiLayer {

    private static final int SIZE = 28;
    // 31 px d'un emplacement au suivant (3 px entre les deux).
    private static final int STEP = 31;
    // Espace entre le losange mana, le plus à droite du groupe (HudLayout), et le premier slot.
    private static final int GROUP_GAP = 8;
    // Les icônes d'item vanilla font 16px ; elles sont posées en (6, 6) dans l'emplacement de 28.
    private static final int ICON_OFFSET = 6;
    // Disque intérieur de l'emplacement (x + 4 … x + 24) : voile de recharge.
    private static final int VEIL_RADIUS = 10;
    private static final int COOLDOWN_VEIL_COLOR = 0x8C000000;
    private static final int TICKS_PER_SECOND = 20;

    @Override
    public void render(GuiGraphicsExtractor guiGraphics, DeltaTracker deltaTracker) {
        Minecraft minecraft = Minecraft.getInstance();
        Player player = minecraft.player;
        if (player == null || minecraft.options.hideGui) {
            return;
        }

        // Au-dessus de la barre d'expérience (cadre de 10 px) : le bas des emplacements est à 18 px du bas de l'écran.
        int y = guiGraphics.guiHeight() - 46;
        int manaDiamondRight = HudLayout.MARGIN + HudLayout.DIAMOND_RADIUS * 4 + HudLayout.DIAMOND_GAP;
        int firstX = manaDiamondRight + GROUP_GAP;

        HeroDefinition hero = HeroDefinition.of(player);
        HeroAbility[] abilities = {
                HealAbility.INSTANCE,
                hero.spell1(),
                hero.spell2(),
                RepairAbility.INSTANCE
        };
        AbilitySlot[] slots = AbilitySlot.values();
        int mana = player.getData(ModAttachments.MANA);

        for (int i = 0; i < abilities.length; i++) {
            AbilitySlot slot = slots[i];
            int x = firstX + i * STEP;
            int remaining = ClientAbilityState.remainingTicks(slot);
            boolean noMana = remaining <= 0 && mana < manaNeeded(abilities[i]);
            var frame = ClientAbilityState.isChanneling(slot) ? HudStyle.COMPETENCE_CANALISATION
                    : noMana ? HudStyle.COMPETENCE_GRISE : HudStyle.COMPETENCE_NORMAL;
            TableDeGuerre.dessiner(guiGraphics, frame, x, y, SIZE, SIZE);
            guiGraphics.item(new ItemStack(abilities[i].icon()), x + ICON_OFFSET, y + ICON_OFFSET);

            if (remaining > 0) {
                CircleSlot.renderVeil(guiGraphics, x + SIZE / 2, y + SIZE / 2, VEIL_RADIUS,
                        ClientAbilityState.cooldownFraction(slot), COOLDOWN_VEIL_COLOR);
                // Arrondi au-dessus : "1" tant qu'il reste moins d'une seconde, jamais "0".
                String seconds = Integer.toString((remaining + TICKS_PER_SECOND - 1) / TICKS_PER_SECOND);
                guiGraphics.centeredText(minecraft.font, seconds, x + SIZE / 2,
                        y + SIZE / 2 - minecraft.font.lineHeight / 2, HudStyle.BLANC);
            }
            drawKey(guiGraphics, minecraft, ModKeyMappings.ABILITY_KEYS[i], x - 2, y - 3);
        }
    }

    // La touche de la compétence, sur une petite plaque (commun/touche) à l'encre, au coin haut gauche de l'emplacement.
    private static void drawKey(GuiGraphicsExtractor guiGraphics, Minecraft minecraft, KeyMapping key, int x, int y) {
        var label = key.getTranslatedKeyMessage();
        int width = minecraft.font.width(label) + 7;
        TableDeGuerre.dessiner(guiGraphics, HudStyle.TOUCHE, x, y, width, 12);
        guiGraphics.text(minecraft.font, label, x + 4, y + 2, TableDeGuerre.ENCRE, false);
    }

    // Mana minimal pour que la compétence fasse quelque chose : son coût entier pour une salve,
    // un tick de canalisation pour une compétence maintenue.
    private static int manaNeeded(HeroAbility ability) {
        if (ability instanceof BurstAbility burst) {
            return burst.manaCost();
        }
        if (ability instanceof ChannelAbility channel) {
            return channel.manaCostPerTick();
        }
        return 0;
    }
}
