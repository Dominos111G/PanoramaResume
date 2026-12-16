package com.szczerbal;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import net.fabricmc.loader.api.FabricLoader;

public final class ModConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final File CONFIG_FILE = FabricLoader.getInstance()
            .getConfigDir()
            .resolve("last-world-panorama.json")
            .toFile();

    public static boolean hasAnsweredConsent;
    public static boolean backgroundWorldEnabled;
    public static boolean isLocked;

    private ModConfig() {}

    public static void load() {
        if (!CONFIG_FILE.exists()) {
            save();
            return;
        }

        try (FileReader reader = new FileReader(CONFIG_FILE)) {
            ConfigData data = GSON.fromJson(reader, ConfigData.class);
            if (data != null) {
                hasAnsweredConsent = data.hasAnsweredConsent;
                backgroundWorldEnabled = data.backgroundWorldEnabled;
                isLocked = data.isLocked;
            }
        } catch (IOException | RuntimeException e) {
            System.err.println("[PanRes] ConfigLoaderError: " + e.getMessage());
        }
    }

    public static void setBackgroundWorldEnabled(boolean enabled) {
        hasAnsweredConsent = true;
        backgroundWorldEnabled = enabled;
        save();
    }

    public static void save() {
        try (FileWriter writer = new FileWriter(CONFIG_FILE)) {
            ConfigData data = new ConfigData();
            data.hasAnsweredConsent = hasAnsweredConsent;
            data.backgroundWorldEnabled = backgroundWorldEnabled;
            data.isLocked = isLocked;
            GSON.toJson(data, writer);
        } catch (IOException e) {
            System.err.println("[PanRes] ConfigSaverError: " + e.getMessage());
        }
    }

    private static final class ConfigData {
        private boolean hasAnsweredConsent;
        private boolean backgroundWorldEnabled;
        private boolean isLocked;
    }
}
