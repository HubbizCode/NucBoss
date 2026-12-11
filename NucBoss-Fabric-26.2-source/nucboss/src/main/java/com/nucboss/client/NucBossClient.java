package com.nucboss.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.KeyMapping;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.world.phys.Vec3;
import org.lwjgl.glfw.GLFW;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public class NucBossClient implements ClientModInitializer {

    private static KeyMapping toggleKey;
    private static boolean openMenu = false;

    public static boolean active = false;
    public static BlockPos[] waypoints = new BlockPos[3];

    public static boolean outlines = true;
    public static boolean highlights = true;
    public static boolean beams = false;
    public static int color = 0xFF00FFFF;

    private static final Path CONFIG =
            FabricLoader.getInstance().getConfigDir()
                    .resolve("nucboss.properties");

    @Override
    public void onInitializeClient() {

        loadSettings();

        toggleKey = KeyMappingHelper.registerKeyMapping(
                new KeyMapping(
                        "Toggle NucBoss",
                        GLFW.GLFW_KEY_H,
                        KeyMapping.Category.MISC
                )
        );

        ClientCommandRegistrationCallback.EVENT.register(
                (dispatcher, registryAccess) -> {

                    dispatcher.register(
                            LiteralArgumentBuilder.<net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource>literal("nucboss")
                                    .executes(context -> {
                                        openMenu = true;
                                        return 1;
                                    })
                    );

                    dispatcher.register(
                            LiteralArgumentBuilder.<net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource>literal("nb")
                                    .executes(context -> {
                                        openMenu = true;
                                        return 1;
                                    })
                    );
                }
        );

        ClientTickEvents.END_CLIENT_TICK.register(client -> {

            if (client.player == null || client.level == null) {
                active = false;
                openMenu = false;
                return;
            }

            if (openMenu) {
                openMenu = false;
                client.gui.setScreen(new NucBossScreen());
                return;
            }

            while (toggleKey.consumeClick()) {

                if (client.gui.screen() != null) {
                    continue;
                }

                active = !active;

                if (active) {
                    BlockPos origin = client.player.blockPosition();

                    waypoints[0] = origin.offset(4, 10, 65);
                    waypoints[1] = origin.offset(29, -32, 65);
                    waypoints[2] = origin.offset(29, -32, 48);

                    client.player.sendSystemMessage(
                            Component.literal("NucBoss activated!")
                    );

                } else {
                    waypoints = new BlockPos[3];

                    client.player.sendSystemMessage(
                            Component.literal("NucBoss deactivated!")
                    );
                }
            }
        });

        LevelRenderEvents.BEFORE_GIZMOS.register(context -> {
            if (active) {
                try (var collector =
                             context.levelRenderer()
                                     .collectPerFrameRenderThreadGizmos()) {
                    renderWaypoints();
                }
            }
        });
    }

    public static String getKeyName() {
        return toggleKey.getTranslatedKeyMessage().getString();
    }

    public static void changeKey(int keyCode) {
        toggleKey.setKey(
                InputConstants.Type.KEYSYM.getOrCreate(keyCode)
        );

        KeyMapping.resetMapping();

        Minecraft.getInstance().options.save();
    }

    public static void saveSettings() {
        Properties settings = new Properties();

        settings.setProperty("color", Integer.toString(color));
        settings.setProperty("beams", Boolean.toString(beams));
        settings.setProperty("outlines", Boolean.toString(outlines));
        settings.setProperty("highlights", Boolean.toString(highlights));

        try {
            Files.createDirectories(CONFIG.getParent());

            try (var output = Files.newOutputStream(CONFIG)) {
                settings.store(output, "NucBoss Settings");
            }

        } catch (Exception e) {
            System.err.println("NucBoss could not save settings.");
            e.printStackTrace();
        }
    }

    private static void loadSettings() {
        if (!Files.exists(CONFIG)) {
            return;
        }

        Properties settings = new Properties();

        try (var input = Files.newInputStream(CONFIG)) {

            settings.load(input);

            color = Integer.parseInt(
                    settings.getProperty(
                            "color",
                            Integer.toString(0xFF00FFFF)
                    )
            );

            beams = Boolean.parseBoolean(
                    settings.getProperty("beams", "false")
            );

            outlines = Boolean.parseBoolean(
                    settings.getProperty("outlines", "true")
            );

            highlights = Boolean.parseBoolean(
                    settings.getProperty("highlights", "true")
            );

        } catch (Exception e) {
            System.err.println("NucBoss could not load settings.");
            e.printStackTrace();
        }
    }

    private static void renderWaypoints() {

        int fillColor = (color & 0x00FFFFFF) | 0x40000000;

        for (BlockPos pos : waypoints) {

            if (pos == null) continue;

            if (outlines && highlights) {

                Gizmos.cuboid(
                        pos,
                        GizmoStyle.strokeAndFill(
                                color, 2.5F, fillColor
                        )
                ).setAlwaysOnTop();

            } else if (outlines) {

                Gizmos.cuboid(
                        pos,
                        GizmoStyle.stroke(color, 2.5F)
                ).setAlwaysOnTop();

            } else if (highlights) {

                Gizmos.cuboid(
                        pos,
                        GizmoStyle.fill(fillColor)
                ).setAlwaysOnTop();
            }

            if (beams) {

                Vec3 start = new Vec3(
                        pos.getX() + 0.5,
                        pos.getY() + 0.5,
                        pos.getZ() + 0.5
                );

                Vec3 end = start.add(0, 256, 0);

                Gizmos.line(
                        start, end, color, 3.0F
                ).setAlwaysOnTop();
            }
        }
    }
}
