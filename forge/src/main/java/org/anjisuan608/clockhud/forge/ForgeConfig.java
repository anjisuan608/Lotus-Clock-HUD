package org.anjisuan608.clockhud.forge;

import net.minecraftforge.common.ForgeConfigSpec;
import org.anjisuan608.clockhud.client.HudConfig;

/**
 * Forge TOML client configuration specification.
 */
public final class ForgeConfig {
    private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();

    public static final ForgeConfigSpec.BooleanValue SHOW_DAY_COUNT = BUILDER
            .comment("Display the day count at the beginning of each day", "Default: true")
            .define("showDayCount", true);

    public static final ForgeConfigSpec.BooleanValue CENTER_CLOCK = BUILDER
            .comment("If true, ignore xCoord and always lock the clock to the center of the screen", "Default: false")
            .define("centeredClock", false);

    public static final ForgeConfigSpec.BooleanValue HIDE_IN_DEBUG = BUILDER
            .comment("Hide the clock HUD while the F3 debug screen is open", "Default: true")
            .define("hideInDebug", true);

    public static final ForgeConfigSpec.IntValue X_COORD = BUILDER
            .comment("Starting x coordinate of the clock")
            .defineInRange("xCoord", 2, 0, Integer.MAX_VALUE);

    public static final ForgeConfigSpec.IntValue Y_COORD = BUILDER
            .comment("Starting y coordinate of the clock")
            .defineInRange("yCoord", 2, 0, Integer.MAX_VALUE);

    public static final ForgeConfigSpec.DoubleValue SCALE = BUILDER
            .comment("Scale of the clock")
            .defineInRange("scale", 0.7, 0.0, 3.0);

    static final ForgeConfigSpec SPEC = BUILDER.build();

    private ForgeConfig() {
    }

    /**
     * Synchronizes Forge TOML config values to {@link HudConfig}.
     */
    public static void syncToHudConfig() {
        HudConfig.showDayCount = SHOW_DAY_COUNT.get();
        HudConfig.centeredClock = CENTER_CLOCK.get();
        HudConfig.hideInDebug = HIDE_IN_DEBUG.get();
        HudConfig.xCoord = X_COORD.get();
        HudConfig.yCoord = Y_COORD.get();
        HudConfig.scale = SCALE.get();
    }

    /**
     * Writes {@link HudConfig} values back into Forge TOML config and saves to disk.
     */
    public static void saveFromHudConfig() {
        SHOW_DAY_COUNT.set(HudConfig.showDayCount);
        CENTER_CLOCK.set(HudConfig.centeredClock);
        HIDE_IN_DEBUG.set(HudConfig.hideInDebug);
        X_COORD.set(HudConfig.xCoord);
        Y_COORD.set(HudConfig.yCoord);
        SCALE.set(HudConfig.scale);
        SPEC.save();
    }
}
