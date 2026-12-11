package com.nucboss.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class NucBossScreen extends Screen {
    private static final int[] COLORS = {0x00E5FF, 0xFF3333, 0x3388FF, 0x33DD66, 0xAA55FF, 0xFFFF33, 0xFFFFFF, 0xFF9933};
    private static final String[] KEYS = {"H", "J", "K", "L", "B", "N", "M", "V", "G", "F"};
    private int colorIndex;

    public NucBossScreen() { super(Component.literal("NucBoss Settings")); }

    @Override
    protected void init() {
        colorIndex = 0;
        while (colorIndex < COLORS.length - 1 && COLORS[colorIndex] != NucBossConfig.color) colorIndex++;
        int center = this.width / 2;
        int y = this.height / 2 - 72;
        addRenderableWidget(Button.builder(colorButtonText(), b -> {
            colorIndex = (colorIndex + 1) % COLORS.length;
            NucBossConfig.color = COLORS[colorIndex]; NucBossConfig.save(); b.setMessage(colorButtonText());
        }).bounds(center - 100, y, 200, 20).build());
        addRenderableWidget(Button.builder(toggleText("Beams", NucBossConfig.beams), b -> {
            NucBossConfig.beams = !NucBossConfig.beams; NucBossConfig.save(); b.setMessage(toggleText("Beams", NucBossConfig.beams));
        }).bounds(center - 100, y + 26, 200, 20).build());
        addRenderableWidget(Button.builder(toggleText("Outlines", NucBossConfig.outlines), b -> {
            NucBossConfig.outlines = !NucBossConfig.outlines; NucBossConfig.save(); b.setMessage(toggleText("Outlines", NucBossConfig.outlines));
        }).bounds(center - 100, y + 52, 200, 20).build());
        addRenderableWidget(Button.builder(toggleText("Highlights", NucBossConfig.highlights), b -> {
            NucBossConfig.highlights = !NucBossConfig.highlights; NucBossConfig.save(); b.setMessage(toggleText("Highlights", NucBossConfig.highlights));
        }).bounds(center - 100, y + 78, 200, 20).build());
        addRenderableWidget(Button.builder(keyButtonText(), b -> {
            int current = NucBossConfig.keyCode;
            int idx = 0;
            for (int i = 0; i < KEYS.length; i++) if (keyCode(KEYS[i]) == current) idx = i;
            idx = (idx + 1) % KEYS.length;
            NucBossConfig.keyCode = keyCode(KEYS[idx]);
            NucBossClient.toggleKey.setKey(InputConstants.Type.KEYSYM.getOrCreate(NucBossConfig.keyCode));
            KeyMapping.resetMapping();
            NucBossConfig.save(); b.setMessage(keyButtonText());
        }).bounds(center - 100, y + 104, 200, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Done"), b -> onClose())
                .bounds(center - 100, y + 136, 200, 20).build());
    }

    private Component colorButtonText() { return Component.literal("Waypoint color: " + NucBossConfig.colorName()); }
    private Component keyButtonText() { return Component.literal("Activation key: " + keyName(NucBossConfig.keyCode)); }
    private static Component toggleText(String name, boolean enabled) { return Component.literal(name + ": " + (enabled ? "ON" : "OFF")); }
    private static String keyName(int code) {
        for (String key : KEYS) if (keyCode(key) == code) return key;
        return "Other (set in Controls)";
    }
    private static int keyCode(String key) {
        return switch (key) {
            case "H" -> InputConstants.KEY_H; case "J" -> InputConstants.KEY_J; case "K" -> InputConstants.KEY_K;
            case "L" -> InputConstants.KEY_L; case "B" -> InputConstants.KEY_B; case "N" -> InputConstants.KEY_N;
            case "M" -> InputConstants.KEY_M; case "V" -> InputConstants.KEY_V; case "G" -> InputConstants.KEY_G;
            default -> InputConstants.KEY_F;
        };
    }
    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(graphics, mouseX, mouseY, delta);
        graphics.centeredText(this.font, "NucBoss Settings", this.width / 2, this.height / 2 - 100, 0xFFFFFFFF);
        graphics.centeredText(this.font, "All three waypoints share this color", this.width / 2, this.height / 2 - 87, 0xFFBBBBBB);
    }
}
