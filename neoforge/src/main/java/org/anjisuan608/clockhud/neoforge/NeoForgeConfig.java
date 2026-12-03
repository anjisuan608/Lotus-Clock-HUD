package org.anjisuan608.clockhud.neoforge;

import net.neoforged.neoforge.common.ModConfigSpec;
import org.anjisuan608.clockhud.client.HudConfig;

/**
 * NeoForge TOML client configuration specification.
 */
public final class NeoForgeConfig {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.BooleanValue SHOW_DAY_COUNT = BUILDER
            .comment("Display the day count at the beginning of each day", "Default: true")
            .define("showDayCount", true);

    public static final ModConfigSpec.BooleanValue CENTER_CLOCK = BUILDER
            .comment("If true, ignore xCoord and always lock the clock to the center of the screen", "Default: false")
            .define("centeredClock", false);

    public static final ModConfigSpec.BooleanValue HIDE_IN_DEBUG = BUILDER
            .comment("Hide the clock HUD while the F3 debug screen is open", "Default: true")
            .define("hideInDebug", true);

    public static final ModConfigSpec.IntValue X_COORD = BUILDER
            .comment("Starting x coordinate of the clock")
            .defineInRange("xCoord", 2, 0, Integer.MAX_VALUE);

    public static final ModConfigSpec.IntValue Y_COORD = BUILDER
            .comment("Starting y coordinate of the clock")
            .defineInRange("yCoord", 2, 0, Integer.MAX_VALUE);

    public static final ModConfigSpec.DoubleValue SCALE = BUILDER
            .comment("Scale of the clock")
            .defineInRange("scale", 0.7, 0.0, 3.0);

    static final ModConfigSpec SPEC = BUILDER.build();

    private NeoForgeConfig() {
    }

    /**
     * Synchronizes NeoForge TOML config values to {@link HudConfig}.
     */
    public static void syncToHudConfig() {
        HudConfig.showDayCount = SHOW_DAY_COUNT.getAsBoolean();
        HudConfig.centeredClock = CENTER_CLOCK.getAsBoolean();
        HudConfig.hideInDebug = HIDE_IN_DEBUG.getAsBoolean();
        HudConfig.xCoord = X_COORD.getAsInt();
        HudConfig.yCoord = Y_COORD.getAsInt();
        HudConfig.scale = SCALE.getAsDouble();
    }
}
