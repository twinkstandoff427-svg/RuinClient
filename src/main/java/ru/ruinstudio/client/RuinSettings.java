package ru.ruinstudio.client;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** Small, dependency-free settings store for low-end devices. */
public final class RuinSettings {
    private static final Path FILE = FabricLoader.getInstance()
            .getConfigDir().resolve("ruinclient.properties");
    private static final Properties VALUES = new Properties();
    private static boolean loaded;

    private RuinSettings() {}

    public static synchronized void load() {
        if (loaded) return;
        try {
            Files.createDirectories(FILE.getParent());
            if (Files.isRegularFile(FILE)) {
                try (InputStream input = Files.newInputStream(FILE)) {
                    VALUES.load(input);
                }
            }
        } catch (IOException exception) {
            System.err.println("[RuinClient] Could not load settings: " + exception.getMessage());
        } finally {
            loaded = true;
        }
    }

    public static synchronized boolean getBoolean(String key, boolean fallback) {
        load();
        String value = VALUES.getProperty(key);
        return value == null ? fallback : Boolean.parseBoolean(value);
    }

    public static synchronized String getString(String key, String fallback) {
        load();
        return VALUES.getProperty(key, fallback);
    }

    public static synchronized void setBoolean(String key, boolean value) {
        load();
        VALUES.setProperty(key, Boolean.toString(value));
        save();
    }

    public static synchronized void setString(String key, String value) {
        load();
        VALUES.setProperty(key, value);
        save();
    }

    private static void save() {
        try {
            Files.createDirectories(FILE.getParent());
            try (OutputStream output = Files.newOutputStream(FILE)) {
                VALUES.store(output, "RuinClient settings");
            }
        } catch (IOException exception) {
            System.err.println("[RuinClient] Could not save settings: " + exception.getMessage());
        }
    }
}
