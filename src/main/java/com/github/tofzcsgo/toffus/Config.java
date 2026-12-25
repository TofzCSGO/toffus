package com.github.tofzcsgo.toffus;

import net.minecraft.client.Minecraft;
import java.io.*;
import java.util.*;

public class Config {
    public static final Map<String, Boolean> on = new LinkedHashMap<String, Boolean>();
    public static final Map<String, int[]> pos = new LinkedHashMap<String, int[]>(); // x, y, scale %
    public static final Map<String, Integer> num = new LinkedHashMap<String, Integer>();
    public static final Map<String, String[]> names = new HashMap<String, String[]>();
    public static final int[] COLORS = {0xFFFFFF, 0x00FF00, 0x00FFFF, 0xFF3333, 0xFFFF00, 0xFF55FF, 0x000000};

    static {
        for (String s : new String[]{"FPS", "CPS", "Keystrokes", "Armor", "Potions", "Auto Sprint",
                "No Sprint FOV", "Crosshair", "Block Overlay", "No Glint", "No Sounds", "No Weather",
                "No Animations", "Cull Clutter", "Hide Stuck Arrows", "Hide Ground Arrows"}) on.put(s, true);
        on.put("Hide Items", false);
        on.put("Shadows", false);
        int y = 5;
        for (String s : new String[]{"FPS", "CPS", "Auto Sprint"}) { pos.put(s, new int[]{5, y, 100}); y += 11; }
        pos.put("Keystrokes", new int[]{5, 42, 100});
        pos.put("Armor", new int[]{5, 135, 100});
        pos.put("Potions", new int[]{100, 5, 100});
        String[] color = {"White", "Green", "Cyan", "Red", "Yellow", "Pink", "Black"};
        setting("Cross Shape", 0, "Cross", "T", "Dot", "Square", "Circle");
        setting("Cross Color", 1, color);
        setting("Cross Size", 3, "1", "2", "3", "4", "5", "6", "7", "8");
        setting("Cross Gap", 2, "0", "1", "2", "3", "4", "5");
        setting("Cross Thick", 0, "1", "2", "3");
        setting("Block Shape", 0, "Outline", "Corners", "Filled", "Both");
        setting("Block Color", 2, color);
        setting("Block Line", 1, "1", "2", "3", "4");
        setting("Entity Cull", 2, "Off", "Low", "Medium", "Max");
    }

    private static void setting(String key, int def, String... values) { num.put(key, def); names.put(key, values); }

    public static boolean is(String name) { return on.get(name); }
    public static int n(String key) { return num.get(key); }
    public static void cycle(String key, int step) {
        int len = names.get(key).length;
        num.put(key, (n(key) + step + len) % len);
    }

    private static File file() { return new File(Minecraft.getMinecraft().mcDataDir, "turboclient.properties"); }

    public static void load() {
        try (InputStream in = new FileInputStream(file())) {
            Properties p = new Properties();
            p.load(in);
            for (String k : on.keySet()) on.put(k, Boolean.parseBoolean(p.getProperty(k, "" + on.get(k))));
            for (String k : num.keySet()) {
                int v = Integer.parseInt(p.getProperty(k, "" + n(k)));
                if (v >= 0 && v < names.get(k).length) num.put(k, v);
            }
            for (String k : pos.keySet()) {
                String[] v = p.getProperty("pos." + k, "").split(",");
                for (int i = 0; i < v.length && i < 3 && v[i].length() > 0; i++) pos.get(k)[i] = Integer.parseInt(v[i]);
            }
        } catch (Exception ignored) { } // first run
    }

    public static void save() {
        Properties p = new Properties();
        for (String k : on.keySet()) p.setProperty(k, "" + on.get(k));
        for (String k : num.keySet()) p.setProperty(k, "" + n(k));
        for (Map.Entry<String, int[]> e : pos.entrySet()) {
            int[] v = e.getValue();
            p.setProperty("pos." + e.getKey(), v[0] + "," + v[1] + "," + v[2]);
        }
        try (OutputStream out = new FileOutputStream(file())) {
            p.store(out, "Turbo Client");
        } catch (IOException e) { e.printStackTrace(); }
    }
}
