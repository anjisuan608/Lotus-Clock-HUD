package org.anjisuan608.clockhud.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import org.anjisuan608.clockhud.ClockHUDMod;
import org.anjisuan608.clockhud.client.HudConfig;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Platform-independent JSON configuration manager for Lotus Clock HUD.
 */
public final class ModConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = Path.of("config", ClockHUDMod.MOD_ID + "-client.json");

    private ModConfig() {
    }

    /**
     * Loads configuration from disk, creating the default config file if missing.
     */
    public static void load() {
        if (!Files.exists(CONFIG_PATH)) {
            save();
            return;
        }
        try (Reader reader = Files.newBufferedReader(CONFIG_PATH)) {
            ConfigData data = GSON.fromJson(reader, ConfigData.class);
            if (data != null) {
                HudConfig.showDayCount = data.showDayCount;
                HudConfig.centeredClock = data.centeredClock;
                HudConfig.hideInDebug = data.hideInDebug;
                HudConfig.xCoord = Math.max(0, data.xCoord);
                HudConfig.yCoord = Math.max(0, data.yCoord);
                HudConfig.scale = Math.max(0.0, Math.min(3.0, data.scale));
            }
        } catch (Exception e) {
            ClockHUDMod.LOGGER.warn("Failed to read config from {}, using defaults.", CONFIG_PATH, e);
        }
    }

    /**
     * Saves the current configuration to disk.
     */
    public static void save() {
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            ConfigData data = new ConfigData();
            data.showDayCount = HudConfig.showDayCount;
            data.centeredClock = HudConfig.centeredClock;
            data.hideInDebug = HudConfig.hideInDebug;
            data.xCoord = HudConfig.xCoord;
            data.yCoord = HudConfig.yCoord;
            data.scale = HudConfig.scale;
            try (Writer writer = Files.newBufferedWriter(CONFIG_PATH)) {
                GSON.toJson(data, writer);
            }
        } catch (IOException e) {
            ClockHUDMod.LOGGER.warn("Failed to save config to {}.", CONFIG_PATH, e);
        }
    }

    private static final class ConfigData {
        boolean showDayCount = true;
        boolean centeredClock = false;
        boolean hideInDebug = true;
        int xCoord = 2;
        int yCoord = 2;
        double scale = 0.7;
    }
}
