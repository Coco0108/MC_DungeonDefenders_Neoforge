package com.github.c0c0tier.dungeon_defenders.client;

import com.github.c0c0tier.dungeon_defenders.DungeonDefendersMod;
import com.github.c0c0tier.dungeon_defenders.client.gui.screen.HeroSelectionScreen;
import com.github.c0c0tier.dungeon_defenders.client.gui.screen.HeroStatsScreen;
import com.github.c0c0tier.dungeon_defenders.client.gui.screen.TowerWheelScreen;
import com.github.c0c0tier.dungeon_defenders.init.GamePhase;
import com.github.c0c0tier.dungeon_defenders.init.ModAttachments;
import com.github.c0c0tier.dungeon_defenders.init.ModBlocks;
import com.github.c0c0tier.dungeon_defenders.init.TowerDefinition;
import com.github.c0c0tier.dungeon_defenders.init.TowerStat;
import com.github.c0c0tier.dungeon_defenders.init.TowerStats;
import com.github.c0c0tier.dungeon_defenders.network.PlaceTowerPayload;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ExtractLevelRenderStateEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;
import org.joml.Vector3f;

// Fait vivre le mode pose (voir TowerPlacementState) : ouverture de la roue, mise à jour de la
// cible visée, rotation, confirmation/annulation, et rendu de l'hologramme + du cercle de
// portée. Regroupé ici plutôt qu'éclaté, car toute cette logique partage le même état
// transitoire (TowerPlacementState) — voir doc/02-gameplay.md pour le détail du flux.
@EventBusSubscriber(modid = DungeonDefendersMod.MODID, value = Dist.CLIENT)
public class TowerPlacementClientEvents {

    // Portée du rayon de visée, en blocs — assez pour poser à bonne distance sans viser à
    // travers toute la carte.
    private static final double MAX_REACH = TowerDefinition.REACH;
    private static final int CIRCLE_SEGMENTS = 32;
    // Pas private : réutilisés par TowerInspectClientEvents (portée d'une tour déjà posée).
    static final float LINE_WIDTH = 2.0F;
    private static final int COLOR_VALID = ARGB.color(220, 0, 255, 0);
    private static final int COLOR_INVALID = ARGB.color(220, 255, 0, 0);
    static final int COLOR_RANGE = ARGB.color(180, 255, 255, 0);

    private static final ContextKey<TowerPlacementRenderState> RENDER_KEY =
            new ContextKey<>(Identifier.fromNamespaceAndPath(DungeonDefendersMod.MODID, "tower_placement"));

    private TowerPlacementClientEvents() {
    }

    @SubscribeEvent
    static void onClientTick(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();

        if (ModKeyMappings.HERO_SELECTION.consumeClick() && minecraft.screen == null
                && !TowerPlacementState.isActive() && !TowerRemovalState.isActive()) {
            minecraft.setScreen(new HeroSelectionScreen());
        }

        if (ModKeyMappings.MAP_EDITOR.consumeClick() && minecraft.screen == null && minecraft.getConnection() != null) {
            minecraft.getConnection().send(new com.github.c0c0tier.dungeon_defenders.network.MapEditorActionPayload(
                    com.github.c0c0tier.dungeon_defenders.MapEditor.Action.OPEN, "").toVanillaServerbound());
        }

        if (ModKeyMappings.HERO_STATS.consumeClick() && minecraft.screen == null
                && !TowerPlacementState.isActive() && !TowerRemovalState.isActive()) {
            minecraft.setScreen(new HeroStatsScreen());
        }

        if (ModKeyMappings.TOWER_WHEEL.consumeClick() && minecraft.screen == null
                && !TowerRemovalState.isActive()) {
            // Autant prévenir tout de suite plutôt que de laisser le joueur faire tout le
            // mode pose pour se faire refuser à la toute fin (voir ModEvents.onBlockadePlace,
            // seule autorité réelle côté serveur) : la roue elle-même ne s'ouvre qu'en phase
            // Construction. Le garde !TowerRemovalState.isActive() est le pendant exact de
            // celui de TowerRemovalClientEvents (!TowerPlacementState.isActive()) : sans lui,
            // le mode suppression restait actif pendant tout le mode pose (bug signalé en jeu,
            // 2026-08-26) — un clic gauche déclenchait alors À LA FOIS l'annulation de la pose
            // (TowerPlacementClientEvents) ET une suppression de la tour visée
            // (TowerRemovalClientEvents), les deux handlers traitant le même événement.
            if (minecraft.level != null && minecraft.player != null
                    && GamePhase.of(minecraft.level).allowsTowerBuilding()) {
                minecraft.setScreen(new TowerWheelScreen());
            } else if (minecraft.player != null) {
                minecraft.player.sendSystemMessage(Component.translatable("dungeon_defenders.tower.build_phase_only"));
            }
        }

        if (!TowerPlacementState.isActive()) {
            FORBIDDEN_ZONES.clear();
            return;
        }

        LocalPlayer player = minecraft.player;
        Level level = minecraft.level;
        if (player == null || level == null) {
            TowerPlacementState.cancel();
            return;
        }

        // Position et rotation évoluent en permanence, en parallèle : viser une nouvelle
        // position et tourner l'hologramme (touche ROTATE_TOWER) peuvent se faire dans
        // n'importe quel ordre, jusqu'au clic droit qui pose la tour avec les deux valeurs
        // courantes — une seule étape, pas de position à verrouiller au préalable.
        updateTargetFromRaycast(player, level);
        if (player.tickCount % FORBIDDEN_SCAN_INTERVAL_TICKS == 0) {
            scanForbiddenZones(player, level);
        }
        if (ModKeyMappings.ROTATE_TOWER.consumeClick()) {
            TowerPlacementState.rotate();
        }
    }

    // Surbrillance des zones interdites (2026-12-11) : pendant le mode pose, les cases marquées « interdit de construire »
    // (invisibles) autour du joueur sont dessinées en rouge sur leur face haute, pour les repérer d'un coup d'œil.
    private static final int FORBIDDEN_RADIUS = 20;
    private static final int FORBIDDEN_SCAN_INTERVAL_TICKS = 10;
    private static final int FORBIDDEN_MAX_DISPLAYED = 1500;
    private static final int COLOR_FORBIDDEN = ARGB.color(150, 255, 40, 40);
    private static final java.util.List<BlockPos> FORBIDDEN_ZONES = new java.util.ArrayList<>();

    private static void scanForbiddenZones(LocalPlayer player, Level level) {
        FORBIDDEN_ZONES.clear();
        BlockPos center = player.blockPosition();
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        net.minecraft.world.level.block.Block marker = ModBlocks.NO_BUILD_ZONE.get();
        for (int dx = -FORBIDDEN_RADIUS; dx <= FORBIDDEN_RADIUS; dx++) {
            for (int dz = -FORBIDDEN_RADIUS; dz <= FORBIDDEN_RADIUS; dz++) {
                for (int dy = -FORBIDDEN_RADIUS / 2; dy <= FORBIDDEN_RADIUS / 2; dy++) {
                    cursor.set(center.getX() + dx, center.getY() + dy, center.getZ() + dz);
                    if (level.getBlockState(cursor).is(marker)) {
                        FORBIDDEN_ZONES.add(cursor.immutable());
                        if (FORBIDDEN_ZONES.size() >= FORBIDDEN_MAX_DISPLAYED) {
                            return;
                        }
                    }
                }
            }
        }
    }

    private static void renderForbiddenZones(SubmitCustomGeometryEvent event) {
        if (FORBIDDEN_ZONES.isEmpty() || !TowerPlacementState.isActive()) {
            return;
        }
        Vec3 camPos = event.getLevelRenderState().cameraRenderState.pos;
        PoseStack poseStack = event.getPoseStack();
        java.util.List<BlockPos> zones = java.util.List.copyOf(FORBIDDEN_ZONES);
        poseStack.pushPose();
        poseStack.translate(-camPos.x, -camPos.y, -camPos.z);
        event.getSubmitNodeCollector().submitCustomGeometry(poseStack, RenderTypes.lines(), (pose, buffer) -> {
            Vector3f normal = new Vector3f(0.0F, 1.0F, 0.0F);
            for (BlockPos zone : zones) {
                float x0 = zone.getX();
                float x1 = x0 + 1.0F;
                float z0 = zone.getZ();
                float z1 = z0 + 1.0F;
                float y = zone.getY() + 1.01F;
                float[][] corners = {{x0, z0}, {x1, z0}, {x1, z1}, {x0, z1}};
                for (int i = 0; i < 4; i++) {
                    float[] from = corners[i];
                    float[] to = corners[(i + 1) % 4];
                    buffer.addVertex(pose, from[0], y, from[1]).setColor(COLOR_FORBIDDEN).setNormal(pose, normal).setLineWidth(LINE_WIDTH);
                    buffer.addVertex(pose, to[0], y, to[1]).setColor(COLOR_FORBIDDEN).setNormal(pose, normal).setLineWidth(LINE_WIDTH);
                }
            }
        });
        poseStack.popPose();
    }

    private static void updateTargetFromRaycast(LocalPlayer player, Level level) {
        Vec3 eye = player.getEyePosition(1.0F);
        Vec3 look = player.getViewVector(1.0F);
        Vec3 end = eye.add(look.scale(MAX_REACH));

        BlockHitResult hit = level.clip(new ClipContext(
                eye, end, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, player));

        if (hit.getType() != HitResult.Type.BLOCK) {
            TowerPlacementState.updateTarget(null, false);
            return;
        }

        BlockPos pos = hit.getBlockPos().relative(hit.getDirection());
        boolean valid = level.getBlockState(pos).canBeReplaced();
        TowerPlacementState.updateTarget(pos, valid);
    }

    @SubscribeEvent
    static void onInteractionKeyTriggered(InputEvent.InteractionKeyMappingTriggered event) {
        if (!TowerPlacementState.isActive()) {
            return;
        }

        if (event.isAttack()) {
            event.setCanceled(true);
            TowerPlacementState.cancel();
            return;
        }

        if (!event.isUseItem() || event.getHand() != InteractionHand.MAIN_HAND) {
            return;
        }
        event.setCanceled(true);

        if (TowerPlacementState.isTargetValid() && TowerPlacementState.targetPos() != null) {
            confirmPlacement();
            return;
        }

        // Cible refusée : si c'est à cause d'une zone interdite, le dire. Sans ça le joueur voit
        // un hologramme rouge sans aucune raison apparente — le marqueur est invisible. Message
        // local (le paquet n'est jamais envoyé pour une cible invalide) ; le serveur envoie le
        // même s'il refuse de son côté, voir ModNetworking#handlePlaceTower.
        warnIfNoBuildZone();
    }

    private static void warnIfNoBuildZone() {
        Minecraft minecraft = Minecraft.getInstance();
        BlockPos pos = TowerPlacementState.targetPos();
        if (minecraft.level == null || minecraft.player == null || pos == null) {
            return;
        }
        if (minecraft.level.getBlockState(pos).is(ModBlocks.NO_BUILD_ZONE.get())) {
            minecraft.player.sendSystemMessage(
                    Component.translatable("dungeon_defenders.tower.no_build_zone"));
        }
    }

    private static void confirmPlacement() {
        TowerDefinition tower = TowerPlacementState.selected();
        BlockPos pos = TowerPlacementState.targetPos();
        if (tower == null || pos == null) {
            TowerPlacementState.cancel();
            return;
        }

        ClientPacketListener connection = Minecraft.getInstance().getConnection();
        if (connection != null) {
            connection.send(new PlaceTowerPayload(
                    tower.ordinal(), pos, TowerPlacementState.rotation().ordinal()).toVanillaServerbound());
        }
        TowerPlacementState.cancel();
    }

    @SubscribeEvent
    static void onExtractRenderState(ExtractLevelRenderStateEvent event) {
        TowerDefinition tower = TowerPlacementState.selected();
        BlockPos pos = TowerPlacementState.targetPos();

        if (tower == null || pos == null) {
            event.getRenderState().setRenderData(RENDER_KEY, null);
            return;
        }

        TowerPlacementRenderState state = new TowerPlacementRenderState();
        state.pos = pos;
        state.valid = TowerPlacementState.isTargetValid();
        state.rotation = TowerPlacementState.rotation();
        // Copie CLIENT des stats data-driven (reçue du serveur) : pas de portée pour une
        // Blockade (0 = aucun cercle), cône complet si la tour n'en déclare pas.
        TowerStats stats = tower.stats(true);
        state.range = stats.getOr(TowerStat.RANGE, 0.0D);
        state.coneAngleDegrees = stats.getOr(TowerStat.CONE_ANGLE_DEGREES, TowerDefinition.FULL_CIRCLE_DEGREES);
        event.getRenderState().setRenderData(RENDER_KEY, state);
    }

    @SubscribeEvent
    static void onSubmitCustomGeometry(SubmitCustomGeometryEvent event) {
        renderForbiddenZones(event);
        TowerPlacementRenderState state = event.getLevelRenderState().getRenderData(RENDER_KEY);
        if (state == null) {
            return;
        }

        Vec3 camPos = event.getLevelRenderState().cameraRenderState.pos;
        PoseStack poseStack = event.getPoseStack();
        int color = state.valid ? COLOR_VALID : COLOR_INVALID;

        poseStack.pushPose();
        poseStack.translate(state.pos.getX() - camPos.x, state.pos.getY() - camPos.y, state.pos.getZ() - camPos.z);
        // Toujours appliquée, dès la visée (pas d'étape séparée où la rotation "n'aurait pas
        // encore d'effet") : symbolique pour l'instant pour Spike Blockade, cube symétrique
        // sans effet visuel, mais prête pour une future tour asymétrique (doc/02-gameplay.md).
        poseStack.translate(0.5D, 0.5D, 0.5D);
        poseStack.mulPose(Axis.YP.rotationDegrees(facingYRot(state.rotation)));
        poseStack.translate(-0.5D, -0.5D, -0.5D);
        event.getSubmitNodeCollector().submitCustomGeometry(poseStack, RenderTypes.lines(),
                (pose, buffer) -> LineBoxRenderer.renderBoxOutline(pose, buffer, Shapes.block(), color, LINE_WIDTH));
        poseStack.popPose();

        if (state.range > 0.0D) {
            poseStack.pushPose();
            poseStack.translate(
                    state.pos.getX() - camPos.x + 0.5D,
                    state.pos.getY() - camPos.y,
                    state.pos.getZ() - camPos.z + 0.5D);
            poseStack.mulPose(Axis.YP.rotationDegrees(facingYRot(state.rotation)));
            double coneAngle = state.coneAngleDegrees;
            event.getSubmitNodeCollector().submitCustomGeometry(poseStack, RenderTypes.lines(),
                    (pose, buffer) -> renderRangeArea(pose, buffer, state.range, coneAngle, COLOR_RANGE, LINE_WIDTH));
            poseStack.popPose();
        }
    }

    // Rotation Y (degrés) à appliquer via Axis.YP.rotationDegrees(...) au gabarit du
    // cône/contour pour qu'il pointe dans la direction donnée.
    //
    // Volontairement PAS Direction.toYRot() : cette méthode a une convention différente
    // (SOUTH=0°, WEST=90°, NORTH=180°, EAST=270°, utilisée pour le yaw des entités), qui avait
    // fait pointer le cône à 180° de la vraie direction de tir (premier bug constaté en jeu).
    //
    // Et volontairement PAS non plus les valeurs `y` du blockstate posé telles quelles
    // (facing=north→0°, east→90°, south→180°, west→270°, voir harpoon_turret.json) : ces
    // valeurs sont correctes pour le système de blockstate de Minecraft (rotation "horaire vue
    // du dessus"), mais PAS pour Axis.YP.rotationDegrees(...), qui applique la convention
    // main-droite standard (JOML `Quaternionf.rotationY`) — l'inverse. Vérifié par le calcul :
    // avec les axes de Minecraft (+X est, +Z sud), une rotation POSITIVE de Axis.YP envoie le
    // nord (0,0,-1) vers l'OUEST, pas l'est. Utiliser les valeurs du blockstate telles quelles
    // ici faisait donc apparaître le bloc réellement posé tourné à 180° de la direction visée
    // (deuxième bug constaté en jeu, EST/OUEST inversés — NORD/SUD par symétrie n'étaient pas
    // affectés, d'où un décalage de 180° pile sur les rotations testées). EST et OUEST sont
    // donc inversés ici par rapport au blockstate.
    static float facingYRot(Direction direction) {
        return switch (direction) {
            case EAST -> 270.0F;
            case SOUTH -> 180.0F;
            case WEST -> 90.0F;
            default -> 0.0F; // NORTH (et UP/DOWN, qui n'arrivent jamais ici)
        };
    }

    // Cercle complet si coneAngleDegrees >= 360 (omnidirectionnel, ex. Spike Blockade si un
    // jour range() > 0), sinon un secteur/cône borné : l'arc PLUS deux segments droits vers
    // l'origine, pour lire visuellement un cône et pas un arc flottant dans le vide.
    //
    // Convention du gabarit local (avant rotation par l'appelant) : angle -90° = (0,0,-radius),
    // soit la direction NORTH — cohérent avec facingYRot(NORTH) == 0 (rotation identité),
    // vérifiée pour les 4 directions (voir facingYRot ci-dessus ; ce gabarit utilisait
    // auparavant Direction.toYRot(), qui a une convention différente et faisait pointer le
    // cône à 180° de la vraie direction de tir — corrigé).
    static void renderRangeArea(
            PoseStack.Pose pose, VertexConsumer buffer, double radius, double coneAngleDegrees, int color, float width) {
        Vector3f normal = new Vector3f(0.0F, 1.0F, 0.0F);
        boolean omnidirectional = coneAngleDegrees >= 360.0D;
        double centerDeg = -90.0D;
        double startDeg = omnidirectional ? 0.0D : centerDeg - coneAngleDegrees / 2.0D;
        double endDeg = omnidirectional ? 360.0D : centerDeg + coneAngleDegrees / 2.0D;
        int segments = omnidirectional
                ? CIRCLE_SEGMENTS
                : Math.max(1, (int) Math.round(CIRCLE_SEGMENTS * (coneAngleDegrees / 360.0D)));

        float prevX = (float) (Math.cos(Math.toRadians(startDeg)) * radius);
        float prevZ = (float) (Math.sin(Math.toRadians(startDeg)) * radius);

        if (!omnidirectional) {
            buffer.addVertex(pose, 0.0F, 0.0F, 0.0F).setColor(color).setNormal(pose, normal).setLineWidth(width);
            buffer.addVertex(pose, prevX, 0.0F, prevZ).setColor(color).setNormal(pose, normal).setLineWidth(width);
        }

        for (int i = 1; i <= segments; i++) {
            double deg = startDeg + (endDeg - startDeg) * i / segments;
            float x = (float) (Math.cos(Math.toRadians(deg)) * radius);
            float z = (float) (Math.sin(Math.toRadians(deg)) * radius);
            buffer.addVertex(pose, prevX, 0.0F, prevZ).setColor(color).setNormal(pose, normal).setLineWidth(width);
            buffer.addVertex(pose, x, 0.0F, z).setColor(color).setNormal(pose, normal).setLineWidth(width);
            prevX = x;
            prevZ = z;
        }

        if (!omnidirectional) {
            buffer.addVertex(pose, prevX, 0.0F, prevZ).setColor(color).setNormal(pose, normal).setLineWidth(width);
            buffer.addVertex(pose, 0.0F, 0.0F, 0.0F).setColor(color).setNormal(pose, normal).setLineWidth(width);
        }
    }
}
