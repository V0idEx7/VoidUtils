package dev.voidutils;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingContext;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public final class VoidUtilsClient implements ClientModInitializer {
    private static final KeyMapping TOGGLE_HUD = new KeyMapping(
            "key.voidutils.toggle_hud", InputConstants.Type.KEYBOARD,
            InputConstants.KEY_H, KeyMapping.Category.MISC);
    private static final KeyMapping SET_WAYPOINT = new KeyMapping(
            "key.voidutils.set_waypoint", InputConstants.Type.KEYBOARD,
            InputConstants.KEY_J, KeyMapping.Category.MISC);
    private static final KeyMapping CLEAR_WAYPOINT = new KeyMapping(
            "key.voidutils.clear_waypoint", InputConstants.Type.KEYBOARD,
            InputConstants.KEY_K, KeyMapping.Category.MISC);
    private static final KeyMapping TOGGLE_FLIGHT = new KeyMapping(
            "key.voidutils.toggle_flight", InputConstants.Type.KEYBOARD,
            InputConstants.KEY_F, KeyMapping.Category.MISC);
    private static final KeyMapping TOGGLE_PLAYER_ESP = new KeyMapping(
            "key.voidutils.toggle_player_esp", InputConstants.Type.KEYBOARD,
            InputConstants.KEY_G, KeyMapping.Category.MISC);

    private static boolean hudEnabled = true;
    private static boolean playerEspEnabled = false;
    private static boolean flightEnabledByMod = false;
    private static boolean originalMayfly = false;
    private static Waypoint waypoint;

    @Override
    public void onInitializeClient() {
        KeyMappingHelper.registerKeyMapping(TOGGLE_HUD, KeyMappingContext.IN_GAME);
        KeyMappingHelper.registerKeyMapping(SET_WAYPOINT, KeyMappingContext.IN_GAME);
        KeyMappingHelper.registerKeyMapping(CLEAR_WAYPOINT, KeyMappingContext.IN_GAME);
        KeyMappingHelper.registerKeyMapping(TOGGLE_FLIGHT, KeyMappingContext.IN_GAME);
        KeyMappingHelper.registerKeyMapping(TOGGLE_PLAYER_ESP, KeyMappingContext.IN_GAME);

        waypoint = WaypointStore.load();

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (TOGGLE_HUD.consumeClick()) {
                hudEnabled = !hudEnabled;
                message(client, "HUD " + (hudEnabled ? "enabled" : "disabled"));
            }

            while (SET_WAYPOINT.consumeClick()) {
                if (client.player != null && client.level != null) {
                    waypoint = new Waypoint(
                            client.level.dimension().identifier().toString(),
                            client.player.blockPosition().getX(),
                            client.player.blockPosition().getY(),
                            client.player.blockPosition().getZ());
                    WaypointStore.save(waypoint);
                    message(client, "Waypoint saved at " + waypoint.x() + " " + waypoint.y() + " " + waypoint.z());
                }
            }

            while (CLEAR_WAYPOINT.consumeClick()) {
                waypoint = null;
                WaypointStore.clear();
                message(client, "Waypoint cleared");
            }

            while (TOGGLE_PLAYER_ESP.consumeClick()) {
                if (client.player == null || client.level == null) continue;
                if (client.getSingleplayerServer() == null) {
                    message(client, "Player ESP is single-player only");
                    continue;
                }
                playerEspEnabled = !playerEspEnabled;
                updatePlayerEsp(client);
                message(client, "Player ESP " + (playerEspEnabled ? "enabled" : "disabled"));
            }

            updatePlayerEsp(client);

            while (TOGGLE_FLIGHT.consumeClick()) {
                if (client.player == null) continue;
                if (client.getSingleplayerServer() == null) {
                    message(client, "Flight toggle is single-player only");
                    continue;
                }
                var abilities = client.player.getAbilities();
                if (!flightEnabledByMod && !abilities.mayfly) {
                    originalMayfly = abilities.mayfly;
                    abilities.mayfly = true;
                    abilities.flying = true;
                    flightEnabledByMod = true;
                } else if (flightEnabledByMod) {
                    abilities.flying = false;
                    abilities.mayfly = originalMayfly;
                    flightEnabledByMod = false;
                } else {
                    abilities.flying = !abilities.flying;
                }
                client.player.onUpdateAbilities();
                message(client, "Single-player flight " + (abilities.flying ? "enabled" : "disabled"));
            }
        });

        HudElementRegistry.addLast(
                Identifier.fromNamespaceAndPath("voidutils", "hud"),
                graphics -> renderHud(graphics));
    }

    private static void updatePlayerEsp(Minecraft client) {
        if (client.level == null) return;
        boolean allowGlow = playerEspEnabled && client.getSingleplayerServer() != null;
        for (var other : client.level.players()) {
            if (client.player != null && other == client.player) continue;
            other.setGlowingTag(allowGlow);
        }
    }

    private static void renderHud(GuiGraphicsExtractor graphics) {
        if (!hudEnabled) return;
        Minecraft client = Minecraft.getInstance();
        if (client.player == null || client.level == null) return;

        var player = client.player;
        var pos = player.position();
        String facing = player.getDirection().getName().toUpperCase(java.util.Locale.ROOT);
        String dimension = client.level.dimension().identifier().toString();
        int fps = client.getFps();

        graphics.text(client.font, "§aVOIDUTILS §7| §f" + fps + " FPS", 8, 8, 0xFFFFFFFF, true);
        if (playerEspEnabled && client.getSingleplayerServer() != null) {
            graphics.text(client.font, "§dPlayer ESP §7( G )", 8, 68, 0xFFFFFFFF, true);
        }
        graphics.text(client.font,
                String.format(java.util.Locale.ROOT, "§7XYZ §f%.1f §7/ §f%.1f §7/ §f%.1f", pos.x, pos.y, pos.z),
                8, 20, 0xFFFFFFFF, true);
        graphics.text(client.font, "§7Facing §f" + facing, 8, 32, 0xFFFFFFFF, true);
        graphics.text(client.font, "§7Dimension §f" + dimension, 8, 44, 0xFFFFFFFF, true);

        if (waypoint != null) {
            if (waypoint.dimension().equals(dimension)) {
                double dx = pos.x - (waypoint.x() + 0.5);
                double dy = pos.y - (waypoint.y() + 0.5);
                double dz = pos.z - (waypoint.z() + 0.5);
                double distance = Math.sqrt(dx * dx + dy * dy + dz * dz);
                graphics.text(client.font,
                        String.format(java.util.Locale.ROOT, "§bWaypoint §f%d %d %d §7(%.1fm)",
                                waypoint.x(), waypoint.y(), waypoint.z(), distance),
                        8, 56, 0xFFFFFFFF, true);
            } else {
                graphics.text(client.font, "§bWaypoint §7(in another dimension)", 8, 56, 0xFFFFFFFF, true);
            }
        }
    }

    private static void message(Minecraft client, String text) {
        if (client.player != null) {
            client.player.sendOverlayMessage(Component.literal("[VoidUtils] " + text));
        }
    }
}
