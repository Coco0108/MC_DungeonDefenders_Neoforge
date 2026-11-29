package com.github.c0c0tier.dungeon_defenders.atelier;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/**
 * Les angles de l'os de visée d'une tour animée, partagés par le rendu ({@code TowerGeoRenderer}, qui tourne l'os) et
 * le serveur (qui en déduit où est la bouche au moment du tir, voir {@link Pose}).
 */
public final class ViseeTour {
    /** Hauteur du pivot de visée au-dessus du bloc, à peu près celle de la tête des modèles. */
    public static final double PIVOT_HEIGHT = 1.0D;
    /** Distance (en blocs) à laquelle un mortier est le plus incliné. */
    private static final double MORTAR_FULL_RANGE = 16.0D;

    private ViseeTour() {
    }

    /** L'angle (degrés, autour de +Y) dont GeoBlockRenderer tourne le modèle, dessiné devant au nord, vers {@code facing}. */
    public static float facingYaw(Direction facing) {
        return switch (facing) {
            case SOUTH -> 180.0F;
            case WEST -> 90.0F;
            case EAST -> -90.0F;
            default -> 0.0F;
        };
    }

    /**
     * Le lacet et le tangage (radians) qui tournent l'os de visée vers {@code to}, dans le repère du modèle : un angle
     * {@code a} autour de +Y envoie le nord (0, 0, -1) vers (-sin a, 0, -cos a).
     */
    public static float[] angles(FicheTour.Visee visee, BlockPos pos, Direction facing, Vec3 to) {
        Vec3 delta = to.subtract(pos.getX() + 0.5D, pos.getY() + PIVOT_HEIGHT, pos.getZ() + 0.5D);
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
}
