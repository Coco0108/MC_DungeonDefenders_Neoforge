package com.github.c0c0tier.dungeon_defenders.block;

import com.github.c0c0tier.dungeon_defenders.atelier.Atelier;
import com.github.c0c0tier.dungeon_defenders.init.TowerDefinition;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;

/**
 * La forme de rendu d'un bloc de tour : invisible quand l'Atelier a déployé le modèle animé de la tour (il est alors
 * dessiné par GeckoLib, voir {@code client/atelier/TowerGeoRenderer}), sinon le modèle de bloc provisoire.
 */
public final class TowerRender {
    private TowerRender() {
    }

    public static RenderShape shape(Block block) {
        for (TowerDefinition tower : TowerDefinition.values()) {
            if (tower.block() == block) {
                return Atelier.tour(tower.id()).isPresent() ? RenderShape.INVISIBLE : RenderShape.MODEL;
            }
        }
        return RenderShape.MODEL;
    }
}
