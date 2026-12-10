package com.tasfiq.hotbarheads;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** Persistent client-side settings for Hotbar Heads. */
public final class HotbarHeadsConfig {
    private static final Path CONFIG_FILE = FabricLoader.getInstance()
            .getConfigDir().resolve("hotbar-heads.properties");

    public static boolean showHead = true;
    public static boolean showIgn = true;
    public static boolean showHatLayer = true;
    public static boolean showNameBackground = false;
    public static boolean inlineHead = false;
    public static boolean head3d = false;
    public static int headSize = 16;
    public static int gap = 2;
    public static int verticalOffset = 0;

    private HotbarHeadsConfig() {}

    public static void load() {
        if (!Files.exists(CONFIG_FILE)) {
            save();
            return;
        }

        Properties properties = new Properties();
        try (Reader reader = Files.newBufferedReader(CONFIG_FILE)) {
            properties.load(reader);
            showHead = Boolean.parseBoolean(properties.getProperty("showHead", "true"));
            showIgn = Boolean.parseBoolean(properties.getProperty("showIgn", "true"));
            showHatLayer = Boolean.parseBoolean(properties.getProperty("showHatLayer", "true"));
            showNameBackground = Boolean.parseBoolean(properties.getProperty("showNameBackground", "false"));
            inlineHead = Boolean.parseBoolean(properties.getProperty("inlineHead", "false"));
            head3d = Boolean.parseBoolean(properties.getProperty("head3d", "false"));
            headSize = clamp(parseInt(properties, "headSize", 16), 8, 32);
            gap = clamp(parseInt(properties, "gap", 2), 0, 10);
            verticalOffset = clamp(parseInt(properties, "verticalOffset", 0), -32, 0);
        } catch (IOException exception) {
            System.err.println("[Hotbar Heads] Could not read config: " + exception.getMessage());
        }
    }

    public static void save() {
        Properties properties = new Properties();
        properties.setProperty("showHead", Boolean.toString(showHead));
        properties.setProperty("showIgn", Boolean.toString(showIgn));
        properties.setProperty("showHatLayer", Boolean.toString(showHatLayer));
        properties.setProperty("showNameBackground", Boolean.toString(showNameBackground));
        properties.setProperty("inlineHead", Boolean.toString(inlineHead));
        properties.setProperty("head3d", Boolean.toString(head3d));
        properties.setProperty("headSize", Integer.toString(clamp(headSize, 8, 32)));
        properties.setProperty("gap", Integer.toString(clamp(gap, 0, 10)));
        properties.setProperty("verticalOffset", Integer.toString(clamp(verticalOffset, -32, 0)));

        try {
            Files.createDirectories(CONFIG_FILE.getParent());
            try (Writer writer = Files.newBufferedWriter(CONFIG_FILE)) {
                properties.store(writer, "Hotbar Heads client settings - Made by Tasfiq");
            }
        } catch (IOException exception) {
            System.err.println("[Hotbar Heads] Could not save config: " + exception.getMessage());
        }
    }

    public static void reset() {
        showHead = true;
        showIgn = true;
        showHatLayer = true;
        showNameBackground = false;
        inlineHead = false;
        head3d = false;
        headSize = 16;
        gap = 2;
        verticalOffset = 0;
        save();
    }

    private static int parseInt(Properties properties, String key, int fallback) {
        try {
            return Integer.parseInt(properties.getProperty(key, Integer.toString(fallback)).trim());
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }
}
