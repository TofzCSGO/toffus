package com.github.tofzcsgo.toffus;

import net.minecraft.client.gui.*;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.Display;
import java.io.IOException;
import java.util.*;

/** Flat menu with no animations or sounds. "Edit HUD": drag to move, scroll to resize. */
public class ClickGui extends GuiScreen {
    private static final int W = 104, H = 14;
    private boolean editing;
    private String dragging;
    private int offX, offY;

    private List<String> items() {
        List<String> l = new ArrayList<String>(Config.on.keySet()); // two columns of 9
        l.addAll(Config.num.keySet());                              // third column
        Collections.addAll(l, "Edit HUD", "FPS Preset", "Resource Packs");
        return l;
    }

    private int left() { return (width - 3 * (W + 2)) / 2; }
    private int top() { return Math.max(18, (height - 12 * (H + 1)) / 2); }

    private int[] cell(int i) {
        int toggles = Config.on.size(), rows = toggles / 2;
        int col = i < toggles ? i / rows : 2, row = i < toggles ? i % rows : i - toggles;
        return new int[]{left() + col * (W + 2), top() + row * (H + 1)};
    }

    @Override
    public void drawScreen(int mx, int my, float pt) {
        if (editing) {
            Hud.INSTANCE.drawAll(true);
            drawCenteredString(fontRendererObj, "Drag to move, scroll to resize", width / 2, height - 30, 0xFFFFFF);
            return;
        }
        drawRect(0, 0, width, height, 0x90000000);
        drawCenteredString(fontRendererObj, "TURBO CLIENT", width / 2, top() - 13, 0x3DA5FF);
        List<String> l = items();
        for (int i = 0; i < l.size(); i++) {
            String s = l.get(i), label = s;
            int[] c = cell(i);
            boolean hover = mx >= c[0] && mx < c[0] + W && my >= c[1] && my < c[1] + H;
            drawRect(c[0], c[1], c[0] + W, c[1] + H, hover ? 0xF0303440 : 0xE0181A20);
            if (Config.on.containsKey(s)) drawRect(c[0], c[1], c[0] + 2, c[1] + H, Config.is(s) ? 0xFF3DA5FF : 0xFF444444);
            if (Config.num.containsKey(s)) label = s + ": " + Config.names.get(s)[Config.n(s)];
            boolean off = Config.on.containsKey(s) && !Config.is(s);
            fontRendererObj.drawString(label, c[0] + 5, c[1] + 3, off ? 0x808080 : 0xFFFFFF);
        }
    }

    @Override
    protected void mouseClicked(int mx, int my, int button) throws IOException {
        if (editing) {
            dragging = hovered(mx, my);
            if (dragging != null) {
                offX = mx - Config.pos.get(dragging)[0];
                offY = my - Config.pos.get(dragging)[1];
            }
            return;
        }
        List<String> l = items();
        for (int i = 0; i < l.size(); i++) {
            int[] c = cell(i);
            if (mx < c[0] || mx >= c[0] + W || my < c[1] || my >= c[1] + H) continue;
            String s = l.get(i);
            if (Config.on.containsKey(s)) Config.on.put(s, !Config.is(s));
            else if (Config.num.containsKey(s)) Config.cycle(s, button == 1 ? -1 : 1);
            else if (s.equals("Edit HUD")) editing = true;
            else if (s.equals("FPS Preset")) preset();
            else mc.displayGuiScreen(new GuiScreenResourcePacks(this));
            return;
        }
    }

    private String hovered(int mx, int my) {
        for (Map.Entry<String, int[]> e : Config.pos.entrySet()) {
            int[] p = e.getValue(), s = Hud.size.get(e.getKey());
            if (Config.is(e.getKey()) && s != null && mx >= p[0] && my >= p[1]
                    && mx < p[0] + s[0] * p[2] / 100 && my < p[1] + s[1] * p[2] / 100) return e.getKey();
        }
        return null;
    }

    @Override
    protected void mouseClickMove(int mx, int my, int button, long time) {
        if (dragging == null) return;
        int[] p = Config.pos.get(dragging);
        p[0] = Math.max(0, Math.min(width - 10, mx - offX));
        p[1] = Math.max(0, Math.min(height - 10, my - offY));
    }

    @Override
    protected void mouseReleased(int mx, int my, int state) { dragging = null; }

    @Override
    public void handleMouseInput() throws IOException {
        super.handleMouseInput();
        int wheel = Mouse.getEventDWheel();
        if (!editing || wheel == 0) return;
        String s = hovered(Mouse.getEventX() * width / mc.displayWidth,
                height - Mouse.getEventY() * height / mc.displayHeight - 1);
        if (s == null) return;
        int[] p = Config.pos.get(s);
        p[2] = Math.max(50, Math.min(300, p[2] + (wheel > 0 ? 10 : -10)));
    }

    private void preset() {
        mc.gameSettings.fancyGraphics = false;
        mc.gameSettings.clouds = 0;
        mc.gameSettings.particleSetting = 2;
        mc.gameSettings.ambientOcclusion = 0;
        mc.gameSettings.useVbo = true;
        mc.gameSettings.viewBobbing = false;
        mc.gameSettings.enableVsync = false;
        mc.gameSettings.limitFramerate = 260;
        Display.setVSyncEnabled(false);
        mc.gameSettings.saveOptions();
        mc.renderGlobal.loadRenderers();
    }

    @Override
    public void onGuiClosed() { Config.save(); }

    @Override
    public boolean doesGuiPauseGame() { return false; }
}
