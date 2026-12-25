package com.github.tofzcsgo.toffus;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.client.event.MouseEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.input.Keyboard;

import net.minecraft.client.renderer.*;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.block.Block;
import net.minecraftforge.client.event.DrawBlockHighlightEvent;
import net.minecraftforge.client.event.FOVUpdateEvent;
import net.minecraftforge.client.event.sound.PlaySoundEvent;
import org.lwjgl.opengl.GL11;

import java.util.ArrayDeque;
import java.util.Deque;

@Mod(modid = "turboclient", name = "Turbo Client", version = "0.1", clientSideOnly = true)
public class TurboClient {
    private final Minecraft mc = Minecraft.getMinecraft();
    private final Deque<Long> leftClicks = new ArrayDeque<Long>();
    private final Deque<Long> rightClicks = new ArrayDeque<Long>();
    private final KeyBinding sprintToggle =
            new KeyBinding("Toggle Auto Sprint", Keyboard.KEY_V, "Turbo Client");
    private final KeyBinding menu =
            new KeyBinding("Open ClickGUI", Keyboard.KEY_RSHIFT, "Turbo Client");
    private boolean forcingSprint;

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        Config.load();
        ClientRegistry.registerKeyBinding(sprintToggle);
        ClientRegistry.registerKeyBinding(menu);
        MinecraftForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    public void onKey(InputEvent.KeyInputEvent event) {
        if (menu.isPressed()) mc.displayGuiScreen(new ClickGui());
        if (sprintToggle.isPressed()) {
            Config.on.put("Auto Sprint", !Config.is("Auto Sprint"));
        }
    }

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.START || mc.thePlayer == null) return;
        // HUD text is built 20 times a second, not every frame
        Hud.fps = "FPS: " + Minecraft.getDebugFPS();
        Hud.cps = "CPS: " + cps(leftClicks) + " | " + cps(rightClicks);
        int key = mc.gameSettings.keyBindSprint.getKeyCode();
        if (Config.is("Auto Sprint") && mc.currentScreen == null) {
            KeyBinding.setKeyBindState(key, true);
            forcingSprint = true;
        } else if (forcingSprint) {
            KeyBinding.setKeyBindState(key, key > 0 && Keyboard.isKeyDown(key));
            forcingSprint = false;
        }
    }

    @SubscribeEvent
    public void onFrame(TickEvent.RenderTickEvent event) {
        if (event.phase == TickEvent.Phase.START && mc.theWorld != null)
            mc.getRenderManager().setRenderShadow(Config.is("Shadows"));
    }

    @SubscribeEvent
    public void onMouse(MouseEvent event) {
        if (!event.buttonstate) return;
        if (event.button == 0) leftClicks.add(System.currentTimeMillis());
        if (event.button == 1) rightClicks.add(System.currentTimeMillis());
    }

    // Clicks in the last second
    private int cps(Deque<Long> clicks) {
        long limit = System.currentTimeMillis() - 1000;
        while (!clicks.isEmpty() && clicks.peekFirst() < limit) clicks.pollFirst();
        return clicks.size();
    }

    @SubscribeEvent
    public void onRender(RenderGameOverlayEvent.Post event) {
        if (event.type != RenderGameOverlayEvent.ElementType.ALL || mc.gameSettings.showDebugInfo
                || mc.currentScreen instanceof ClickGui) return;
        Hud.INSTANCE.drawAll(false);
    }

    // Remove only the sprint part of the FOV change
    @SubscribeEvent
    public void onFov(FOVUpdateEvent event) {
        if (!Config.is("No Sprint FOV") || !event.entity.isSprinting()) return;
        float walk = event.entity.capabilities.getWalkSpeed();
        if (walk <= 0) return;
        double speed = event.entity.getEntityAttribute(SharedMonsterAttributes.movementSpeed).getAttributeValue();
        event.newfov *= (float) ((speed / 1.3 / walk + 1) / (speed / walk + 1));
    }

    @SubscribeEvent
    public void onSound(PlaySoundEvent event) {
        if (Config.is("No Sounds")) event.result = null;
    }

    @SubscribeEvent
    public void onCrosshair(RenderGameOverlayEvent.Pre event) {
        if (event.type != RenderGameOverlayEvent.ElementType.CROSSHAIRS || !Config.is("Crosshair")) return;
        event.setCanceled(true);
        int x = event.resolution.getScaledWidth() / 2, y = event.resolution.getScaledHeight() / 2;
        int shape = Config.n("Cross Shape"), len = Config.n("Cross Size") + 1;
        int gap = Config.n("Cross Gap"), t = Config.n("Cross Thick") + 1;
        int c = 0xFF000000 | Config.COLORS[Config.n("Cross Color")];
        int end = gap + t + len;
        if (shape <= 1) { // Cross, T
            Gui.drawRect(x - gap - len, y, x - gap, y + t, c);
            Gui.drawRect(x + t + gap, y, x + end, y + t, c);
            Gui.drawRect(x, y + t + gap, x + t, y + end, c);
            if (shape == 0) Gui.drawRect(x, y - gap - len, x + t, y - gap, c);
        } else if (shape == 2) { // Dot
            Gui.drawRect(x - t + 1, y - t + 1, x + t, y + t, c);
        } else if (shape == 3) { // Square
            int r = gap + len;
            Gui.drawRect(x - r, y - r, x + r + t, y - r + t, c);
            Gui.drawRect(x - r, y + r, x + r + t, y + r + t, c);
            Gui.drawRect(x - r, y - r + t, x - r + t, y + r, c);
            Gui.drawRect(x + r, y - r + t, x + r + t, y + r, c);
        } else { // Circle
            for (int a = 0; a < 360; a += 15) {
                int px = x + (int) Math.round(Math.cos(Math.toRadians(a)) * (gap + len));
                int py = y + (int) Math.round(Math.sin(Math.toRadians(a)) * (gap + len));
                Gui.drawRect(px, py, px + t, py + t, c);
            }
        }
        // Put the color and texture back, or the hearts get tinted
        GlStateManager.color(1F, 1F, 1F, 1F);
        mc.getTextureManager().bindTexture(Gui.icons);
    }

    @SubscribeEvent
    public void onBlockOverlay(DrawBlockHighlightEvent event) {
        if (!Config.is("Block Overlay") || event.target == null
                || event.target.typeOfHit != MovingObjectPosition.MovingObjectType.BLOCK) return;
        event.setCanceled(true);
        BlockPos p = event.target.getBlockPos();
        Block block = mc.theWorld.getBlockState(p).getBlock();
        block.setBlockBoundsBasedOnState(mc.theWorld, p);
        float t = event.partialTicks;
        double x = event.player.lastTickPosX + (event.player.posX - event.player.lastTickPosX) * t;
        double y = event.player.lastTickPosY + (event.player.posY - event.player.lastTickPosY) * t;
        double z = event.player.lastTickPosZ + (event.player.posZ - event.player.lastTickPosZ) * t;
        AxisAlignedBB b = block.getSelectedBoundingBox(mc.theWorld, p)
                .expand(0.002, 0.002, 0.002).offset(-x, -y, -z);
        int shape = Config.n("Block Shape"), c = Config.COLORS[Config.n("Block Color")];
        float r = (c >> 16 & 255) / 255F, g = (c >> 8 & 255) / 255F, bl = (c & 255) / 255F;
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
        GlStateManager.disableTexture2D();
        GlStateManager.depthMask(false);
        GL11.glLineWidth(Config.n("Block Line") + 1);
        double[] xs = {b.minX, b.maxX}, ys = {b.minY, b.maxY}, zs = {b.minZ, b.maxZ};
        if (shape >= 2) { // filled faces
            GlStateManager.disableCull();
            GlStateManager.color(r, g, bl, 0.3F);
            GL11.glBegin(GL11.GL_QUADS);
            int[][] q = {{0, 0}, {1, 0}, {1, 1}, {0, 1}};
            for (int side = 0; side < 2; side++) {
                for (int[] v : q) GL11.glVertex3d(xs[side], ys[v[0]], zs[v[1]]);
                for (int[] v : q) GL11.glVertex3d(xs[v[0]], ys[side], zs[v[1]]);
                for (int[] v : q) GL11.glVertex3d(xs[v[0]], ys[v[1]], zs[side]);
            }
            GL11.glEnd();
            GlStateManager.enableCull();
        }
        GlStateManager.color(r, g, bl, 1F);
        if (shape == 0 || shape == 3) RenderGlobal.drawSelectionBoundingBox(b);
        if (shape == 1) { // corners
            GL11.glBegin(GL11.GL_LINES);
            for (int i = 0; i < 2; i++) for (int j = 0; j < 2; j++) for (int k = 0; k < 2; k++) {
                double cx = xs[i], cy = ys[j], cz = zs[k];
                GL11.glVertex3d(cx, cy, cz); GL11.glVertex3d(cx + (xs[1 - i] - cx) * 0.25, cy, cz);
                GL11.glVertex3d(cx, cy, cz); GL11.glVertex3d(cx, cy + (ys[1 - j] - cy) * 0.25, cz);
                GL11.glVertex3d(cx, cy, cz); GL11.glVertex3d(cx, cy, cz + (zs[1 - k] - cz) * 0.25);
            }
            GL11.glEnd();
        }
        GL11.glLineWidth(1F);
        GlStateManager.color(1F, 1F, 1F, 1F);
        GlStateManager.depthMask(true);
        GlStateManager.enableTexture2D();
        GlStateManager.disableBlend();
    }
}
