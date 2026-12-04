package com.github.c0c0tier.dungeon_defenders.client.atelier;

import com.geckolib.cache.GeckoLibResources;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.base.GeoRenderState;
import com.geckolib.renderer.specialty.DirectionalProjectileRenderer;

import com.geckolib.renderer.base.GeoRenderer;
import com.geckolib.renderer.layer.GeoRenderLayer;
import com.geckolib.renderer.layer.builtin.AutoGlowingGeoLayer;
import com.github.c0c0tier.dungeon_defenders.atelier.Atelier;
import com.github.c0c0tier.dungeon_defenders.atelier.AtelierProjectile;
import com.github.c0c0tier.dungeon_defenders.atelier.FicheProjectile;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.resources.Identifier;

/**
 * The renderer shared by every projectile that has a model: turned along its flight, like an arrow. A projectile without a
 * model gets no renderer at all (NoopRenderer, see AtelierClient): only its trail shows.
 */
public class ProjectileRenderer extends DirectionalProjectileRenderer<AtelierProjectile, EntityRenderState> {
    public ProjectileRenderer(EntityRendererProvider.Context context, FicheProjectile fiche) {
        super(context, new Model(fiche));
        withScale(fiche.echelle());
        if (Atelier.aUnGlowmask(fiche.texture().orElseThrow())) {
            addGlowmaskLayer();
        }
    }

    // EntityRenderState n'implémente GeoRenderState qu'à l'exécution (mixin de GeckoLib), comme pour les monstres
    // (AtelierMonsterRenderer) : les types génériques du calque ne se rejoignent pas à la compilation.
    @SuppressWarnings({"unchecked", "rawtypes"})
    private void addGlowmaskLayer() {
        withRenderLayer((GeoRenderLayer) new AutoGlowingGeoLayer((GeoRenderer) this));
    }

    private static class Model extends GeoModel<AtelierProjectile> {
        private final Identifier model;
        private final Identifier animation;
        private final Identifier texture;

        Model(FicheProjectile fiche) {
            // Same path handling as MonsterGeoModel. A projectile without animations points to its model path: GeckoLib
            // only reads the animation file when a controller plays something, and it has no controller then.
            this.model = GeckoLibResources.stripPrefixAndSuffix(fiche.modele().orElseThrow());
            this.animation = GeckoLibResources.stripPrefixAndSuffix(fiche.animations().orElse(fiche.modele().orElseThrow()));
            this.texture = fiche.texture().orElseThrow();
        }

        @Override
        public Identifier getModelResource(GeoRenderState renderState) {
            return model;
        }

        @Override
        public Identifier getTextureResource(GeoRenderState renderState) {
            return texture;
        }

        @Override
        public Identifier getAnimationResource(AtelierProjectile animatable) {
            return animation;
        }
    }
}
