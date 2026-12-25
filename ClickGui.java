package com.example;

import net.minecraft.client.gui.*;
import java.io.IOException;
import java.util.Map;

/** Click a name to toggle it. Drag HUD items to move them. */
public class ClickGui extends GuiScreen {
    private String dragging;

    @Override
    public void drawScreen(int mx, int my, float pt) {
        drawDefaultBackground();
        int x = width - 130, y = 5;
        for (Map.Entry<String, Boolean> e : Config.on.entrySet()) {
            row(x, y, e.getKey(), e.getValue() ? 0xFF2ECC71 : 0xFF555555);
            y += 14;
        }
        row(x, y, "Turbo Entities: " + Config.turbo, 0xFF3498DB);
        row(x, y + 14, "Resource Packs", 0xFF8E44AD);
        for (Map.Entry<String, int[]> e : Config.pos.entrySet())
            fontRendererObj.drawStringWithShadow("[" + e.getKey() + "]", e.getValue()[0], e.getValue()[1], 0xFFFF55);
    }

    private void row(int x, int y, String label, int color) {
        drawRect(x, y, x + 125, y + 13, color);
        fontRendererObj.drawString(label, x + 4, y + 3, 0xFFFFFF);
    }

    @Override
    protected void mouseClicked(int mx, int my, int button) throws IOException {
        if (mx >= width - 130) {
            int index = (my - 5) / 14, i = 0;
            for (String name : Config.on.keySet())
                if (i++ == index) { Config.on.put(name, !Config.is(name)); return; }
            if (index == i) Config.turbo = (Config.turbo + 1) % 4;
            else if (index == i + 1) mc.displayGuiScreen(new GuiScreenResourcePacks(this));
            return;
        }
        for (Map.Entry<String, int[]> e : Config.pos.entrySet()) {
            int[] p = e.getValue();
            if (mx >= p[0] && mx < p[0] + 70 && my >= p[1] && my < p[1] + 10) dragging = e.getKey();
        }
    }

    @Override
    protected void mouseClickMove(int mx, int my, int button, long time) {
        if (dragging != null) Config.pos.put(dragging, new int[]{mx, my});
    }

    @Override
    protected void mouseReleased(int mx, int my, int state) { dragging = null; }

    @Override
    public void onGuiClosed() { Config.save(); }

    @Override
    public boolean doesGuiPauseGame() { return false; }
}
