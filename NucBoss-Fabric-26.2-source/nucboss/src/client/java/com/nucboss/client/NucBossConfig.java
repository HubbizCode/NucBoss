package com.nucboss.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.minecraft.client.Minecraft;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

public class NucBossConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = Minecraft.getInstance().gameDirectory.toPath().resolve("config/nucboss.json");
    public static int color = 0x00E5FF;
    public static boolean beams = false;
    public static boolean outlines = true;
    public static boolean highlights = true;
    public static int keyCode = InputDefaults.H;

    private static class Data {
        int color = NucBossConfig.color;
        boolean beams = NucBossConfig.beams;
        boolean outlines = NucBossConfig.outlines;
        boolean highlights = NucBossConfig.highlights;
        int keyCode = NucBossConfig.keyCode;
    }
    public static void load() {
        try {
            Files.createDirectories(FILE.getParent());
            if (Files.exists(FILE)) try (Reader r = Files.newBufferedReader(FILE)) {
                Data d = GSON.fromJson(r, Data.class);
                if (d != null) { color=d.color; beams=d.beams; outlines=d.outlines; highlights=d.highlights; keyCode=d.keyCode; }
            }
        } catch (Exception e) { System.err.println("[NucBoss] Could not load config: " + e.getMessage()); }
    }
    public static void save() {
        try {
            Files.createDirectories(FILE.getParent());
            Data d = new Data(); d.color=color; d.beams=beams; d.outlines=outlines; d.highlights=highlights; d.keyCode=keyCode;
            try (Writer w = Files.newBufferedWriter(FILE)) { GSON.toJson(d, w); }
        } catch (Exception e) { System.err.println("[NucBoss] Could not save config: " + e.getMessage()); }
    }
    public static String colorName() {
        return switch (color) { case 0x00E5FF -> "Cyan"; case 0xFF3333 -> "Red"; case 0x3388FF -> "Blue"; case 0x33DD66 -> "Green"; case 0xAA55FF -> "Purple"; case 0xFFFF33 -> "Yellow"; case 0xFFFFFF -> "White"; case 0xFF9933 -> "Orange"; default -> "Custom"; };
    }
    public static final class InputDefaults { public static final int H = InputConstants.KEY_H; }
}
