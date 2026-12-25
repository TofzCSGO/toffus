package com.github.tofzcsgo.toffus;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.util.ResourceLocation;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import java.util.*;

/** Draws every HUD item at its own position and size. */
public class Hud extends Gui {
    public static final Hud INSTANCE = new Hud();
    private static final ResourceLocation INVENTORY = new ResourceLocation("textures/gui/container/inventory.png");
    public static final Map<String, int[]> size = new HashMap<String, int[]>(); // unscaled w, h
    public static String fps = "FPS: 0", cps = "CPS: 0 | 0";
    private final Minecraft mc = Minecraft.getMinecraft();

    public void drawAll(boolean preview) {
        for (Map.Entry<String, int[]> e : Config.pos.entrySet()) {
            if (!Config.is(e.getKey())) continue;
            int[] p = e.getValue();
            GlStateManager.pushMatrix();
            GlStateManager.translate(p[0], p[1], 0);
            GlStateManager.scale(p[2] / 100F, p[2] / 100F, 1F);
            size.put(e.getKey(), draw(e.getKey(), preview));
            GlStateManager.popMatrix();
        }
        GlStateManager.color(1F, 1F, 1F, 1F);
    }

    private int[] draw(String name, boolean preview) {
        if (name.equals("FPS")) return text(fps);
        if (name.equals("CPS")) return text(cps);
        if (name.equals("Auto Sprint")) return text("[Sprint: Toggled]");
        if (name.equals("Keystrokes")) {
            key("W", mc.gameSettings.keyBindForward, 22, 0, 20);
            key("A", mc.gameSettings.keyBindLeft, 0, 22, 20);
            key("S", mc.gameSettings.keyBindBack, 22, 22, 20);
            key("D", mc.gameSettings.keyBindRight, 44, 22, 20);
            key("LMB", mc.gameSettings.keyBindAttack, 0, 44, 31);
            key("RMB", mc.gameSettings.keyBindUseItem, 33, 44, 31);
            key("SPACE", mc.gameSettings.keyBindJump, 0, 66, 64);
            return new int[]{64, 86};
        }
        return name.equals("Armor") ? armor(preview) : potions(preview);
    }

    private int[] armor(boolean preview) {
        ItemStack[] items = mc.thePlayer.inventory.armorInventory;
        if (preview) items = new ItemStack[]{new ItemStack(Items.diamond_boots), new ItemStack(Items.diamond_leggings),
                new ItemStack(Items.diamond_chestplate), new ItemStack(Items.diamond_helmet)};
        int y = 0;
        GlStateManager.color(1F, 1F, 1F, 1F);
        GlStateManager.enableRescaleNormal();
        RenderHelper.enableGUIStandardItemLighting();
        for (int i = 3; i >= 0; i--) {
            if (items[i] == null) continue;
            mc.getRenderItem().renderItemAndEffectIntoGUI(items[i], 0, y);
            mc.getRenderItem().renderItemOverlays(mc.fontRendererObj, items[i], 0, y);
            y += 17;
        }
        RenderHelper.disableStandardItemLighting();
        GlStateManager.disableRescaleNormal();
        return new int[]{16, y};
    }

    private int[] potions(boolean preview) {
        Collection<PotionEffect> list = preview ? Arrays.asList(
                new PotionEffect(Potion.moveSpeed.id, 1800, 1), new PotionEffect(Potion.damageBoost.id, 600, 0))
                : mc.thePlayer.getActivePotionEffects();
        int y = 0, w = 0;
        for (PotionEffect e : list) {
            Potion potion = Potion.potionTypes[e.getPotionID()];
            GlStateManager.color(1F, 1F, 1F, 1F);
            if (potion.hasStatusIcon()) {
                int i = potion.getStatusIconIndex();
                mc.getTextureManager().bindTexture(INVENTORY);
                drawTexturedModalRect(0, y, i % 8 * 18, 198 + i / 8 * 18, 18, 18);
            }
            String s = I18n.format(e.getEffectName()) + " " + (e.getAmplifier() + 1) + "  " + Potion.getDurationString(e);
            mc.fontRendererObj.drawStringWithShadow(s, 21, y + 5, 0xFFFFFF);
            w = Math.max(w, 21 + mc.fontRendererObj.getStringWidth(s));
            y += 19;
        }
        return new int[]{w, y};
    }

    private int[] text(String s) {
        mc.fontRendererObj.drawStringWithShadow(s, 0, 0, 0xFFFFFF);
        return new int[]{mc.fontRendererObj.getStringWidth(s), 9};
    }

    private void key(String label, KeyBinding bind, int x, int y, int width) {
        boolean down = bind.isKeyDown();
        drawRect(x, y, x + width, y + 20, down ? 0xB0FFFFFF : 0x80000000);
        mc.fontRendererObj.drawString(label, x + (width - mc.fontRendererObj.getStringWidth(label)) / 2,
                y + 6, down ? 0x000000 : 0xFFFFFF);
    }
}