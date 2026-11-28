package com.github.c0c0tier.dungeon_defenders.client.atelier;

import com.geckolib.cache.GeckoLibResources;
import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.GeoBlockRenderer;
import com.geckolib.renderer.base.BoneSnapshots;
import com.geckolib.renderer.base.GeoRenderState;
import com.geckolib.renderer.base.RenderPassInfo;
import com.geckolib.renderer.layer.builtin.AutoGlowingGeoLayer;
import com.github.c0c0tier.dungeon_defenders.atelier.Atelier;
import com.github.c0c0tier.dungeon_defenders.atelier.FicheTour;
import com.github.c0c0tier.dungeon_defenders.block.entity.AbstractTowerBlockEntity;
import com.github.c0c0tier.dungeon_defenders.block.entity.HealthLerp;
import com.github.c0c0tier.dungeon_defenders.block.entity.TowerHealthBarRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Une tour dont l'Atelier a déployé le modèle animé ({@link FicheTour}) : ce modèle, tourné selon {@code facing} (dessiné
 * devant au nord), son calque lumineux s'il existe, son os de visée tourné vers la cible que le serveur lui donne
 * ({@link AbstractTowerBlockEntity#aimTarget}), et la même barre de vie que {@link TowerHealthBarRenderer} : un bloc n'a
 * qu'un renderer, celui-ci fait tout. Client seulement : nommé uniquement par {@code DungeonDefendersModClient}.
 */
public class TowerGeoRenderer<T extends AbstractTowerBlockEntity, R extends BlockEntityRenderState & GeoRenderState>
        extends GeoBlockRenderer<T, R> {
    private static final DataTicket<Float> HEALTH = DataTicket.create("dungeon_defenders_tower_health", Float.class);
    private static final DataTicket<Float> YAW = DataTicket.create("dungeon_defenders_tower_yaw", Float.class);
    private static final DataTicket<Float> PITCH = DataTicket.create("dungeon_defenders_tower_pitch", Float.class);
    /** Hauteur du pivot de visée au-dessus du bloc, à peu près celle de la tête des modèles. */
    private static final double PIVOT_HEIGHT = 1.0D;
    /** Part du chemin vers l'angle voulu parcourue à chaque image : la tête tourne vite, sans à-coup. */
    private static final float TURN_SPEED = 0.25F;
    /** Distance (en blocs) à laquelle un mortier est le plus incliné. */
    private static final double MORTAR_FULL_RANGE = 16.0D;

    private final FicheTour fiche;
    private final Map<BlockPos, HealthLerp> lerpByPosition = new HashMap<>();
    /** Les angles actuels de chaque tour (lacet, tangage, en radians), animés vers la cible. */
    private final Map<BlockPos, float[]> aimByPosition = new HashMap<>();

    public TowerGeoRenderer(BlockEntityRendererProvider.Context context, FicheTour fiche) {
        super(context, new Model<>(fiche));
        this.fiche = fiche;
        if (Atelier.aUnGlowmask(fiche.texture())) {
            withRenderLayer(new AutoGlowingGeoLayer<>(this));
        }
    }

    @Override
    public void extractRenderState(T tower, R state, float partialTick, Vec3 cameraPosition,
            ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        super.extractRenderState(tower, state, partialTick, cameraPosition, breakProgress);
        state.addGeckolibData(HEALTH, TowerHealthBarRenderer.barPercent(tower, cameraPosition, this.lerpByPosition));
        if (this.fiche.visee().isPresent()) {
            float[] aim = this.aimByPosition.computeIfAbsent(tower.getBlockPos().immutable(), p -> new float[2]);
            Entity target = tower.getLevel() == null || tower.aimTarget() < 0 ? null : tower.getLevel().getEntity(tower.aimTarget());
            if (target != null && target.isAlive()) {
                float[] wanted = wantedAim(tower, target.getPosition(partialTick).add(0, target.getBbHeight() * 0.5D, 0));
                aim[0] += Mth.wrapDegrees((wanted[0] - aim[0]) * Mth.RAD_TO_DEG) * Mth.DEG_TO_RAD * TURN_SPEED;
                aim[1] += (wanted[1] - aim[1]) * TURN_SPEED;
            }
            state.addGeckolibData(YAW, aim[0]);
            state.addGeckolibData(PITCH, aim[1]);
        }
    }

    /**
     * Le lacet et le tangage (radians) qui tournent l'os de visée vers {@code to}, dans le repère du modèle : le modèle est
     * dessiné devant au nord, puis GeoBlockRenderer le tourne vers {@code facing} autour de +Y ; un angle {@code a} autour
     * de +Y envoie le nord (0, 0, -1) vers (-sin a, 0, -cos a).
     */
    private float[] wantedAim(T tower, Vec3 to) {
        BlockPos pos = tower.getBlockPos();
        Vec3 delta = to.subtract(pos.getX() + 0.5D, pos.getY() + PIVOT_HEIGHT, pos.getZ() + 0.5D);
        BlockState blockState = tower.getBlockState();
        Direction facing = blockState.hasProperty(BlockStateProperties.HORIZONTAL_FACING)
                ? blockState.getValue(BlockStateProperties.HORIZONTAL_FACING) : Direction.NORTH;
        FicheTour.Visee visee = this.fiche.visee().orElseThrow();
        float yaw = 0.0F;
        if (visee.lacet()) {
            double world = Math.atan2(-delta.x, -delta.z);
            double base = Math.atan2(-facing.getStepX(), -facing.getStepZ());
            yaw = (float) Mth.wrapDegrees((world - base) * Mth.RAD_TO_DEG) * Mth.DEG_TO_RAD;
        }
        float pitch = 0.0F;
        if (visee.tangage().isPresent()) {
            List<Float> range = visee.tangage().get();
            double horizontal = delta.horizontalDistance();
            double degrees;
            if (range.get(1) <= 0.0F) {
                // Un mortier (tangage [-45, 0]) : vertical au repos, il penche vers l'avant avec la distance.
                degrees = range.get(1) + (range.get(0) - range.get(1)) * Math.min(1.0D, horizontal / MORTAR_FULL_RANGE);
            } else {
                degrees = Mth.clamp(Math.toDegrees(Math.atan2(delta.y, horizontal)), range.get(0), range.get(1));
            }
            pitch = (float) degrees * Mth.DEG_TO_RAD;
        }
        return new float[] {yaw, pitch};
    }

    @Override
    public void adjustModelBonesForRender(RenderPassInfo<R> renderPassInfo, BoneSnapshots snapshots) {
        super.adjustModelBonesForRender(renderPassInfo, snapshots);
        this.fiche.visee().ifPresent(visee -> snapshots.ifPresent(visee.os(), bone -> {
            float yaw = renderPassInfo.getOrDefaultGeckolibData(YAW, 0.0F);
            float pitch = renderPassInfo.getOrDefaultGeckolibData(PITCH, 0.0F);
            bone.setRotY(bone.getRotY() + yaw);
            bone.setRotX(bone.getRotX() + pitch);
        }));
    }

    @Override
    public void submit(R state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        super.submit(state, poseStack, collector, camera);
        float health = state.getOrDefaultGeckolibData(HEALTH, -1.0F);
        if (health >= 0.0F) {
            TowerHealthBarRenderer.submitBar(health, poseStack, collector, camera);
        }
    }

    private static class Model<T extends AbstractTowerBlockEntity> extends GeoModel<T> {
        private final Identifier model;
        private final Identifier animation;
        private final Identifier texture;

        Model(FicheTour fiche) {
            // Même traitement que les monstres et les blocs animés : GeckoLib range ses caches sans dossier ni extension.
            this.model = GeckoLibResources.stripPrefixAndSuffix(fiche.modele());
            this.animation = GeckoLibResources.stripPrefixAndSuffix(fiche.animations());
            this.texture = fiche.texture();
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
        public Identifier getAnimationResource(T animatable) {
            return animation;
        }
    }
}
