package com.example;

import net.minecraft.client.Minecraft;
import java.io.*;
import java.util.*;

public class Config {
    public static final Map<String, Boolean> on = new LinkedHashMap<String, Boolean>();
    public static final Map<String, int[]> pos = new LinkedHashMap<String, int[]>();
    public static int turbo = 1; // 0 off, 1-3 stronger

    static {
        for (String s : new String[]{"FPS", "CPS", "Keystrokes", "Armor", "Potions", "Auto Sprint",
                "Crosshair", "Block Overlay", "Shadows"}) on.put(s, true);
        for (String s : new String[]{"Hide Ground Arrows", "Hide Stuck Arrows", "Hide Items", "No Glint"})
            on.put(s, false);
        pos.put("FPS", new int[]{5, 5});
        pos.put("CPS", new int[]{5, 16});
        pos.put("Auto Sprint", new int[]{5, 27});
        pos.put("Keystrokes", new int[]{5, 42});
        pos.put("Armor", new int[]{5, 135});
        pos.put("Potions", new int[]{90, 5});
    }

    public static boolean is(String name) { return on.get(name); }

    private static File file() { return new File(Minecraft.getMinecraft().mcDataDir, "turboclient.properties"); }

    public static void load() {
        try (InputStream in = new FileInputStream(file())) {
            Properties p = new Properties();
            p.load(in);
            for (String k : on.keySet()) on.put(k, Boolean.parseBoolean(p.getProperty(k, "" + on.get(k))));
            for (String k : pos.keySet()) {
                String[] v = p.getProperty("pos." + k, pos.get(k)[0] + "," + pos.get(k)[1]).split(",");
                pos.put(k, new int[]{Integer.parseInt(v[0]), Integer.parseInt(v[1])});
            }
            turbo = Integer.parseInt(p.getProperty("turbo", "1"));
        } catch (Exception ignored) { } // first run
    }

    public static void save() {
        Properties p = new Properties();
        for (String k : on.keySet()) p.setProperty(k, "" + on.get(k));
        for (String k : pos.keySet()) p.setProperty("pos." + k, pos.get(k)[0] + "," + pos.get(k)[1]);
        p.setProperty("turbo", "" + turbo);
        try (OutputStream out = new FileOutputStream(file())) {
            p.store(out, "Turbo Client");
        } catch (IOException e) { e.printStackTrace(); }
    }
}
