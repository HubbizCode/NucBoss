package com.nucboss.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

import java.awt.Color;

public class NucBossScreen extends Screen {

    private static final int PANEL_WIDTH = 260;
    private static final int PANEL_HEIGHT = 248;

    private boolean draggingColor = false;
    private boolean changingKey = false;

    private float hue = Color.RGBtoHSB(
            (NucBossClient.color >> 16) & 255,
            (NucBossClient.color >> 8) & 255,
            NucBossClient.color & 255,
            null
    )[0];

    private final float[] switchPositions = {
            NucBossClient.beams ? 1 : 0,
            NucBossClient.outlines ? 1 : 0,
            NucBossClient.highlights ? 1 : 0
    };

    private long lastFrame = System.nanoTime();

    public NucBossScreen() {
        super(Component.literal("NucBoss"));
    }

    private int left() {
        return (width - PANEL_WIDTH) / 2;
    }

    private int top() {
        return (height - PANEL_HEIGHT) / 2;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void extractBackground(
            GuiGraphicsExtractor g,
            int mouseX, int mouseY, float delta
    ) {
        g.fill(0, 0, width, height, 0x88000000);
    }

    @Override
    public void extractRenderState(
            GuiGraphicsExtractor g,
            int mouseX, int mouseY, float delta
    ) {
        int x = left();
        int y = top();

        long now = System.nanoTime();
        float speed = Math.min(
                1.0F,
                (now - lastFrame) / 1000000000.0F * 16
        );
        lastFrame = now;

        g.fill(x, y, x + PANEL_WIDTH,
                y + PANEL_HEIGHT, 0xFF17191E);

        g.outline(x, y, PANEL_WIDTH,
                PANEL_HEIGHT, 0xFF353840);

        g.centeredText(font, "NucBoss",
                width / 2, y + 10, 0xFFFFFFFF);

        g.fill(x + 12, y + 25,
                x + 248, y + 26, 0xFF353840);

        g.text(font, "Waypoint color",
                x + 14, y + 34, 0xFFFFFFFF);

        g.fill(x + 230, y + 30,
                x + 246, y + 44, NucBossClient.color);

        // Rainbow color slider
        for (int i = 0; i < 232; i++) {
            int color = Color.HSBtoRGB(
                    i / 231.0F, 1.0F, 1.0F
            );

            g.fill(x + 14 + i, y + 50,
                    x + 15 + i, y + 62, color);
        }

        int sliderX = x + 14 + Math.round(hue * 231);

        circle(g, sliderX, y + 56, 7, 0xFFFFFFFF);
        circle(g, sliderX, y + 56, 5,
                NucBossClient.color);

        // Live waypoint preview
        g.fill(x + 14, y + 71,
                x + 246, y + 129, 0xFF101216);

        for (int i = 0; i < 3; i++) {
            drawWaypoint(g, x + 54 + i * 76, y + 98);
        }

        g.centeredText(font, "Live waypoint preview",
                width / 2, y + 118, 0xFF999DA6);

        drawSwitch(g, "Beams", x, y + 137,
                NucBossClient.beams, 0, speed);

        drawSwitch(g, "Outlines", x, y + 157,
                NucBossClient.outlines, 1, speed);

        drawSwitch(g, "Highlights", x, y + 177,
                NucBossClient.highlights, 2, speed);

        g.fill(x + 12, y + 197,
                x + 248, y + 198, 0xFF353840);

        g.text(font, "Activation keybind",
                x + 14, y + 203, 0xFFFFFFFF);

        g.text(font, "Key: " + NucBossClient.getKeyName(),
                x + 14, y + 214, 0xFFAAAAAA);

        drawButton(g,
                changingKey ? "Press any key..." : "Press to change",
                x + 140, y + 201, 106, 22,
                mouseX, mouseY);

        drawButton(g, "Save & Close",
                x + 14, y + 228, 232, 15,
                mouseX, mouseY);
    }

    private void drawSwitch(
            GuiGraphicsExtractor g,
            String name,
            int x, int y,
            boolean enabled,
            int index,
            float speed
    ) {
        g.text(font, name, x + 14, y + 3, 0xFFFFFFFF);

        float target = enabled ? 1.0F : 0.0F;

        switchPositions[index] +=
                (target - switchPositions[index]) * speed;

        int sx = x + 210;
        int sy = y;

        int background = enabled
                ? 0xFF22A65A
                : 0xFF484B53;

        g.fill(sx + 7, sy, sx + 29, sy + 14, background);

        circle(g, sx + 7, sy + 7, 7, background);
        circle(g, sx + 29, sy + 7, 7, background);

        int knobX = sx + 7 +
                Math.round(switchPositions[index] * 22);

        circle(g, knobX, sy + 7, 5, 0xFFFFFFFF);
    }

    private void circle(
            GuiGraphicsExtractor g,
            int cx, int cy, int radius, int color
    ) {
        for (int dy = -radius; dy <= radius; dy++) {
            int dx = (int) Math.sqrt(
                    radius * radius - dy * dy
            );

            g.fill(cx - dx, cy + dy,
                    cx + dx + 1, cy + dy + 1, color);
        }
    }

    private void drawWaypoint(
            GuiGraphicsExtractor g, int x, int y
    ) {
        int color = NucBossClient.color;

        int fill = (color & 0x00FFFFFF) | 0x40000000;

        if (NucBossClient.beams) {
            g.fill(x - 1, y - 23, x + 1, y, color);
        }

        if (NucBossClient.highlights) {
            g.fill(x - 10, y - 10,
                    x + 10, y + 10, fill);
        }

        if (NucBossClient.outlines) {
            g.outline(x - 10, y - 10, 20, 20, color);

            line(g, x - 10, y - 10, x - 4, y - 16, color);
            line(g, x + 10, y - 10, x + 16, y - 16, color);
            line(g, x - 4, y - 16, x + 16, y - 16, color);
            line(g, x + 16, y - 16, x + 16, y + 4, color);
            line(g, x + 10, y + 10, x + 16, y + 4, color);
        }
    }

    private void line(
            GuiGraphicsExtractor g,
            int x1, int y1, int x2, int y2, int color
    ) {
        int steps = Math.max(
                Math.abs(x2 - x1),
                Math.abs(y2 - y1)
        );

        for (int i = 0; i <= steps; i++) {
            float t = steps == 0 ? 0 : (float) i / steps;

            int x = Math.round(x1 + (x2 - x1) * t);
            int y = Math.round(y1 + (y2 - y1) * t);

            g.fill(x, y, x + 1, y + 1, color);
        }
    }

    private void drawButton(
            GuiGraphicsExtractor g,
            String text,
            int x, int y, int w, int h,
            int mouseX, int mouseY
    ) {
        boolean hovered = inside(
                mouseX, mouseY, x, y, w, h
        );

        g.fill(x, y, x + w, y + h,
                hovered ? 0xFF50545E : 0xFF343840);

        g.centeredText(font, text,
                x + w / 2, y + (h - 8) / 2,
                0xFFFFFFFF);
    }

    private boolean inside(
            double mx, double my,
            int x, int y, int w, int h
    ) {
        return mx >= x && mx < x + w
                && my >= y && my < y + h;
    }

    private void updateColor(double mouseX) {
        hue = (float) Math.max(0,
                Math.min(1, (mouseX - left() - 14) / 231.0));

        NucBossClient.color = Color.HSBtoRGB(hue, 1, 1);
    }

    @Override
    public boolean mouseClicked(
            MouseButtonEvent event, boolean doubleClick
    ) {
        if (event.button() != GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            return false;
        }

        double mx = event.x();
        double my = event.y();

        int x = left();
        int y = top();

        if (inside(mx, my, x + 8, y + 44, 244, 24)) {
            draggingColor = true;
            updateColor(mx);
            return true;
        }

        if (inside(mx, my, x + 14, y + 135, 232, 18)) {
            NucBossClient.beams = !NucBossClient.beams;
            return true;
        }

        if (inside(mx, my, x + 14, y + 155, 232, 18)) {
            NucBossClient.outlines = !NucBossClient.outlines;
            return true;
        }

        if (inside(mx, my, x + 14, y + 175, 232, 18)) {
            NucBossClient.highlights = !NucBossClient.highlights;
            return true;
        }

        if (inside(mx, my, x + 140, y + 201, 106, 22)) {
            changingKey = !changingKey;
            return true;
        }

        if (inside(mx, my, x + 14, y + 228, 232, 15)) {
            onClose();
            return true;
        }

        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(
            MouseButtonEvent event, double dx, double dy
    ) {
        if (draggingColor) {
            updateColor(event.x());
            return true;
        }

        return super.mouseDragged(event, dx, dy);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (draggingColor) {
            draggingColor = false;
            return true;
        }

        return super.mouseReleased(event);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (changingKey) {
            if (!event.isEscape()) {
                NucBossClient.changeKey(event.key());
            }

            changingKey = false;
            return true;
        }

        return super.keyPressed(event);
    }

    @Override
    public void removed() {
        NucBossClient.saveSettings();
        super.removed();
    }
}
