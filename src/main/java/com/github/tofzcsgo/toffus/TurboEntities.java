package com.github.tofzcsgo.toffus;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItemFrame;
import net.minecraft.entity.item.EntityPainting;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import java.util.Map;
import java.util.WeakHashMap;

/** Decides which entities to skip drawing. Vanilla still does the frustum check. */
public class TurboEntities {
    private static final int[] RANGE = {0, 96, 64, 32};
    private static final Map<Entity, long[]> seen = new WeakHashMap<Entity, long[]>();

    public static boolean skip(Entity e) {
        if (e instanceof EntityPlayer) return false; // never hide players
        if (e instanceof EntityItem && Config.is("Hide Items")) return true;
        if (e instanceof EntityArrow && Config.is("Hide Ground Arrows")
                && e.posX == e.prevPosX && e.posY == e.prevPosY && e.posZ == e.prevPosZ) return true;

        Minecraft mc = Minecraft.getMinecraft();
        if (Config.is("Cull Clutter") && mc.thePlayer != null
                && (e instanceof EntityXPOrb || e instanceof EntityPainting || e instanceof EntityItemFrame)
                && e.getDistanceSqToEntity(mc.thePlayer) > 16 * 16) return true;
        int turbo = Config.n("Entity Cull");
        if (turbo == 0 || mc.thePlayer == null) return false;
        int range = RANGE[turbo];
        if (e.getDistanceSqToEntity(mc.thePlayer) > range * range) return true;
        if (turbo < 3) return false;

        // Level 3: skip things behind walls, rechecked every 250 ms
        long now = System.currentTimeMillis();
        long[] c = seen.get(e);
        if (c == null || now - c[0] > 250) {
            c = new long[]{now, mc.thePlayer.canEntityBeSeen(e) ? 1 : 0};
            seen.put(e, c);
        }
        return c[1] == 0;
    }
}
