package dev.voidutils;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class WaypointStore {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("voidutils.properties");

    private WaypointStore() {}

    public static Waypoint load() {
        if (!Files.isRegularFile(FILE)) return null;
        Properties properties = new Properties();
        try (InputStream input = Files.newInputStream(FILE)) {
            properties.load(input);
            String dimension = properties.getProperty("waypoint.dimension");
            if (dimension == null || dimension.isBlank()) return null;
            int x = Integer.parseInt(properties.getProperty("waypoint.x", "0"));
            int y = Integer.parseInt(properties.getProperty("waypoint.y", "0"));
            int z = Integer.parseInt(properties.getProperty("waypoint.z", "0"));
            return new Waypoint(dimension, x, y, z);
        } catch (IOException | NumberFormatException exception) {
            System.err.println("[VoidUtils] Could not load waypoint: " + exception.getMessage());
            return null;
        }
    }

    public static void save(Waypoint waypoint) {
        Properties properties = new Properties();
        properties.setProperty("waypoint.dimension", waypoint.dimension());
        properties.setProperty("waypoint.x", Integer.toString(waypoint.x()));
        properties.setProperty("waypoint.y", Integer.toString(waypoint.y()));
        properties.setProperty("waypoint.z", Integer.toString(waypoint.z()));
        try {
            Files.createDirectories(FILE.getParent());
            try (OutputStream output = Files.newOutputStream(FILE)) {
                properties.store(output, "VoidUtils waypoint");
            }
        } catch (IOException exception) {
            System.err.println("[VoidUtils] Could not save waypoint: " + exception.getMessage());
        }
    }

    public static void clear() {
        try {
            Files.deleteIfExists(FILE);
        } catch (IOException exception) {
            System.err.println("[VoidUtils] Could not clear waypoint: " + exception.getMessage());
        }
    }
}
