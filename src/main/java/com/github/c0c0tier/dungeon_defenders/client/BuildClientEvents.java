package com.github.c0c0tier.dungeon_defenders.client;

import com.github.c0c0tier.dungeon_defenders.DungeonDefendersMod;
import com.github.c0c0tier.dungeon_defenders.client.gui.screen.BuildMenuScreen;
import com.github.c0c0tier.dungeon_defenders.client.gui.screen.ManualScreen;
import com.github.c0c0tier.dungeon_defenders.init.ModBlocks;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.client.event.ExtractLevelRenderStateEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;
import org.jspecify.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

// Côté client des outils de construction : le contour de la sélection (tant qu'on tient la baguette ou le pinceau),
// Ctrl+Z / Ctrl+Y, et l'ouverture des menus (touche B, clic droit en l'air avec la baguette, Maj + clic droit avec le
// pinceau) et du manuel. Les menus ne font que lancer les commandes /dd_build : le serveur vérifie tout.
@EventBusSubscriber(modid = DungeonDefendersMod.MODID, value = Dist.CLIENT)
public final class BuildClientEvents {

    private static final ContextKey<AABB> RENDER_KEY =
            new ContextKey<>(Identifier.fromNamespaceAndPath(DungeonDefendersMod.MODID, "build_selection"));

    private static @Nullable AABB selection;

    private BuildClientEvents() {
    }

    public static void select(BlockPos first, BlockPos second) {
        selection = AABB.encapsulatingFullBlocks(first, second);
    }

    /** « 12 × 4 × 8 », ou null sans sélection. */
    public static @Nullable String selectionSize() {
        return selection == null ? null : Math.round(selection.getXsize()) + " × " + Math.round(selection.getYsize())
                + " × " + Math.round(selection.getZsize());
    }

    @SubscribeEvent
    static void onClientTick(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        while (ModKeyMappings.BUILD_MENU.consumeClick()) {
            if (minecraft.screen == null && minecraft.player != null && minecraft.player.isCreative()) {
                minecraft.setScreen(new BuildMenuScreen());
            }
        }
    }

    @SubscribeEvent
    static void onUseItem(PlayerInteractEvent.RightClickItem event) {
        // Cette classe n'existe que chez le client, mais en solo l'événement passe aussi par le serveur intégré.
        if (!event.getLevel().isClientSide() || event.getHand() != InteractionHand.MAIN_HAND) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        ItemStack stack = event.getItemStack();
        if (stack.is(ModBlocks.BUILD_MANUAL.get())) {
            minecraft.setScreen(new ManualScreen());
        } else if (stack.is(ModBlocks.BUILD_WAND.get()) && event.getEntity().isCreative()) {
            minecraft.setScreen(new BuildMenuScreen());
        } else if (stack.is(ModBlocks.BUILD_BRUSH.get()) && event.getEntity().isCreative() && event.getEntity().isShiftKeyDown()) {
            minecraft.setScreen(new BuildMenuScreen(BuildMenuScreen.Tab.BRUSH));
        }
    }

    private static boolean holdingTool() {
        LocalPlayer player = Minecraft.getInstance().player;
        return player != null && player.isCreative() && (player.getMainHandItem().is(ModBlocks.BUILD_WAND.get())
                || player.getMainHandItem().is(ModBlocks.BUILD_BRUSH.get()));
    }

    @SubscribeEvent
    static void onLogin(ClientPlayerNetworkEvent.LoggingIn event) {
        selection = null;
    }

    @SubscribeEvent
    static void onKey(InputEvent.Key event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (event.getAction() == GLFW.GLFW_RELEASE || minecraft.screen != null || !holdingTool()
                || (event.getModifiers() & GLFW.GLFW_MOD_CONTROL) == 0) {
            return;
        }
        // La lettre selon la disposition du clavier (AZERTY compris), pas la position de la touche.
        String name = GLFW.glfwGetKeyName(event.getKey(), event.getKeyEvent().scancode());
        if ("z".equals(name)) {
            minecraft.player.connection.sendCommand("dd_build annuler");
        } else if ("y".equals(name)) {
            minecraft.player.connection.sendCommand("dd_build refaire");
        }
    }

    @SubscribeEvent
    static void onExtractRenderState(ExtractLevelRenderStateEvent event) {
        event.getRenderState().setRenderData(RENDER_KEY, holdingTool() ? selection : null);
    }

    @SubscribeEvent
    static void onSubmitCustomGeometry(SubmitCustomGeometryEvent event) {
        AABB box = event.getLevelRenderState().getRenderData(RENDER_KEY);
        if (box == null) {
            return;
        }
        Vec3 camera = event.getLevelRenderState().cameraRenderState.pos;
        VoxelShape shape = Shapes.create(box.move(-box.minX, -box.minY, -box.minZ));
        PoseStack poseStack = event.getPoseStack();
        poseStack.pushPose();
        poseStack.translate(box.minX - camera.x, box.minY - camera.y, box.minZ - camera.z);
        event.getSubmitNodeCollector().submitCustomGeometry(poseStack, RenderTypes.lines(),
                (pose, buffer) -> LineBoxRenderer.renderBoxOutline(pose, buffer, shape, ARGB.color(255, 0, 255, 180), 3.0F));
        poseStack.popPose();
    }
}
