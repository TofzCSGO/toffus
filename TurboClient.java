package com.example;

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
import net.minecraft.client.resources.I18n;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.block.Block;
import net.minecraftforge.client.event.DrawBlockHighlightEvent;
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
    private String fps = "", cps = "";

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
            KeyBinding.setKeyBindState(mc.gameSettings.keyBindSprint.getKeyCode(), false);
        }
    }

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.START || mc.thePlayer == null) return;
        // HUD text is built 20 times a second, not every frame
        fps = "FPS: " + Minecraft.getDebugFPS();
        cps = "CPS: " + cps(leftClicks) + " | " + cps(rightClicks);
        if (Config.is("Auto Sprint") && mc.currentScreen == null) {
            KeyBinding.setKeyBindState(mc.gameSettings.keyBindSprint.getKeyCode(), true);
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
        if (event.type != RenderGameOverlayEvent.ElementType.ALL
                || mc.gameSettings.showDebugInfo) return;

        if (Config.is("FPS")) text(fps, at("FPS")[0], at("FPS")[1]);
        if (Config.is("CPS")) text(cps, at("CPS")[0], at("CPS")[1]);
        if (Config.is("Auto Sprint")) text("Auto Sprint: ON", at("Auto Sprint")[0], at("Auto Sprint")[1]);

        if (Config.is("Keystrokes")) {
            int x = at("Keystrokes")[0], y = at("Keystrokes")[1];
            key("W", mc.gameSettings.keyBindForward, x + 22, y, 20);
            key("A", mc.gameSettings.keyBindLeft, x, y + 22, 20);
            key("S", mc.gameSettings.keyBindBack, x + 22, y + 22, 20);
            key("D", mc.gameSettings.keyBindRight, x + 44, y + 22, 20);
            key("LMB", mc.gameSettings.keyBindAttack, x, y + 44, 31);
            key("RMB", mc.gameSettings.keyBindUseItem, x + 33, y + 44, 31);
            key("SPACE", mc.gameSettings.keyBindJump, x, y + 66, 64);
        }
        if (Config.is("Armor")) {
            int x = at("Armor")[0], y = at("Armor")[1];
            RenderHelper.enableGUIStandardItemLighting();
            for (int i = 3; i >= 0; i--) {
                ItemStack stack = mc.thePlayer.inventory.armorInventory[i];
                if (stack == null) continue;
                mc.getRenderItem().renderItemAndEffectIntoGUI(stack, x, y);
                mc.getRenderItem().renderItemOverlays(mc.fontRendererObj, stack, x, y);
                y += 17;
            }
            RenderHelper.disableStandardItemLighting();
        }
        if (Config.is("Potions")) {
            int y = at("Potions")[1];
            for (PotionEffect e : mc.thePlayer.getActivePotionEffects()) {
                text(I18n.format(e.getEffectName()) + " " + (e.getAmplifier() + 1) + "  "
                        + Potion.getDurationString(e), at("Potions")[0], y);
                y += 11;
            }
        }
    }

    private int[] at(String name) { return Config.pos.get(name); }

    @SubscribeEvent
    public void onCrosshair(RenderGameOverlayEvent.Pre event) {
        if (event.type != RenderGameOverlayEvent.ElementType.CROSSHAIRS || !Config.is("Crosshair")) return;
        event.setCanceled(true);
        int x = event.resolution.getScaledWidth() / 2, y = event.resolution.getScaledHeight() / 2;
        Gui.drawRect(x - 5, y, x - 1, y + 1, 0xFF00FF00);
        Gui.drawRect(x + 2, y, x + 6, y + 1, 0xFF00FF00);
        Gui.drawRect(x, y - 5, x + 1, y - 1, 0xFF00FF00);
        Gui.drawRect(x, y + 2, x + 1, y + 6, 0xFF00FF00);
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
        AxisAlignedBB box = block.getSelectedBoundingBox(mc.theWorld, p)
                .expand(0.002, 0.002, 0.002).offset(-x, -y, -z);
        GlStateManager.enableBlend();
        GlStateManager.disableTexture2D();
        GlStateManager.color(0F, 1F, 1F, 1F);
        GL11.glLineWidth(2F);
        RenderGlobal.drawSelectionBoundingBox(box);
        GlStateManager.enableTexture2D();
        GlStateManager.disableBlend();
    }

    private void text(String value, int x, int y) {
        mc.fontRendererObj.drawStringWithShadow(value, x, y, 0xFFFFFF);
    }

    private void key(String label, KeyBinding bind, int x, int y, int width) {
        boolean down = bind.isKeyDown();
        Gui.drawRect(x, y, x + width, y + 20, down ? 0xB0FFFFFF : 0x80000000);
        int textX = x + (width - mc.fontRendererObj.getStringWidth(label)) / 2;
        mc.fontRendererObj.drawString(label, textX, y + 6, down ? 0x000000 : 0xFFFFFF);
    }
}
