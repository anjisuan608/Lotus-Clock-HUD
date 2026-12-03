package org.anjisuan608.clockhud.client;

/**
 * Runtime HUD configuration and rendering constants for Lotus Clock HUD.
 */
public final class HudConfig {
    // Runtime toggle for the whole clock HUD (not persisted in config).
    public static volatile boolean guiActive = true;

    // Configurable options (defaults match ClockHUD-Legacy / Twelve-Idea-Clock-HUD).
    public static boolean showDayCount = true;
    public static boolean centeredClock = false;
    public static boolean hideInDebug = true;
    public static int xCoord = 2;
    public static int yCoord = 2;
    public static double scale = 0.7;

    // Texture sheet is authored at 2x scale on a 512x512 PNG, sampled in 256x256 UV space.
    public static final int TEXTURE_SCALE = 2;
    public static final int UV_TEXTURE_WIDTH = 256;
    public static final int UV_TEXTURE_HEIGHT = 256;

    public static final int SUN_WIDTH = 48 / TEXTURE_SCALE;
    public static final int MOON_WIDTH = 32 / TEXTURE_SCALE;
    public static final int ICON_HEIGHT = 50 / TEXTURE_SCALE;
    public static final int BAR_LENGTH = 400 / TEXTURE_SCALE;
    public static final int BAR_HEIGHT = 10 / TEXTURE_SCALE;
    public static final int DOT = 10 / TEXTURE_SCALE;

    // Vector track dot parameters.
    public static final int DOT_COLOR = 0xFFD3D3D3;
    public static final float DOT_LARGE_RADIUS = 2.0F;
    public static final float DOT_SMALL_RADIUS = 1.25F;
    public static final float[] DOT_LARGE_CENTER_X = {2.25F, 99.75F, 197.0F};
    public static final float[] DOT_SMALL_CENTER_X = {25.0F, 50.0F, 75.0F, 125.0F, 150.0F, 175.0F};
    public static final float TRACK_OFFSET = 9.75F;

    public static final float MIN_SCALE = 0.1F;

    private HudConfig() {
    }
}
