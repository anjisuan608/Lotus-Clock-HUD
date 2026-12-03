package org.anjisuan608.clockhud.utils;

import net.minecraft.client.multiplayer.ClientLevel;

/**
 * Utility methods for Minecraft world time calculations.
 */
public final class TimeUtils {
    public static final int DAY_TICKS = 24000;
    public static final int NEW_NIGHT_TICK = 13000;

    private TimeUtils() {
    }

    /**
     * Returns the current time of day within [0, 24000).
     *
     * @param level the client level
     * @return ticks elapsed in the current day
     */
    public static int getCurrentTime(ClientLevel level) {
        return (int) Math.floorMod(level.getOverworldClockTime(), (long) DAY_TICKS);
    }

    /**
     * Returns the current day number (0-indexed).
     *
     * @param level the client level
     * @return current day count
     */
    public static long getDayCount(ClientLevel level) {
        return Math.floorDiv(level.getOverworldClockTime(), DAY_TICKS);
    }

    /**
     * Checks whether the given time of day is considered daytime.
     *
     * @param currentTime ticks within [0, 24000)
     * @return true if daytime, false if nighttime
     */
    public static boolean isDay(int currentTime) {
        return currentTime >= 0 && currentTime <= NEW_NIGHT_TICK;
    }

    /**
     * Scales the current time of day to a horizontal pixel offset along the clock bar.
     *
     * @param currentTime ticks within [0, 24000)
     * @param barLength   total bar length in GUI pixels
     * @param dotWidth    width of the endpoint dot in GUI pixels
     * @return horizontal offset along the track
     */
    public static int getScaledTime(int currentTime, int barLength, int dotWidth) {
        int maxOffset = barLength - dotWidth;
        if (isDay(currentTime)) {
            return currentTime * maxOffset / NEW_NIGHT_TICK;
        }
        return (currentTime - NEW_NIGHT_TICK) * maxOffset / (DAY_TICKS - NEW_NIGHT_TICK);
    }
}
