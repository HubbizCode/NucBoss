package com.nucboss.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommands.literal;

public class NucBossClient implements ClientModInitializer {
    public static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(
            net.minecraft.resources.Identifier.fromNamespaceAndPath("nucboss", "main"));
    public static KeyMapping toggleKey;

    @Override
    public void onInitializeClient() {
        NucBossConfig.load();
        toggleKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.nucboss.toggle_waypoints", InputConstants.Type.KEYSYM,
                NucBossConfig.keyCode, CATEGORY));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggleKey.consumeClick()) {
                if (client.player == null || client.level == null) continue;
                if (WaypointRenderer.active) {
                    WaypointRenderer.clear();
                    client.player.displayClientMessage(Component.literal("NucBoss: waypoints OFF"), true);
                } else {
                    WaypointRenderer.activate(client.player.getX(), client.player.getY(), client.player.getZ());
                    client.player.displayClientMessage(Component.literal("NucBoss: 3 waypoints ON"), true);
                }
            }
        });

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            dispatcher.register(literal("nucboss").executes(context -> openMenu()));
            dispatcher.register(literal("nb").executes(context -> openMenu()));
        });

        WaypointRenderer.register();
    }

    private static int openMenu() {
        Minecraft.getInstance().execute(() -> Minecraft.getInstance().gui.setScreen(new NucBossScreen()));
        return 1;
    }
}
