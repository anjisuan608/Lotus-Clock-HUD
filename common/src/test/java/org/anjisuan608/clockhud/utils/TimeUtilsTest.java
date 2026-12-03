package org.anjisuan608.clockhud.utils;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for {@link TimeUtils}.
 */
class TimeUtilsTest {
    @Test
    void isDayCoversDawnThroughSunset() {
        assertTrue(TimeUtils.isDay(0));
        assertTrue(TimeUtils.isDay(6000));
        assertTrue(TimeUtils.isDay(TimeUtils.NEW_NIGHT_TICK));
        assertFalse(TimeUtils.isDay(TimeUtils.NEW_NIGHT_TICK + 1));
        assertFalse(TimeUtils.isDay(18000));
        assertFalse(TimeUtils.isDay(TimeUtils.DAY_TICKS - 1));
    }

    @Test
    void getScaledTimeMapsDayAndNightEndpoints() {
        int barLength = 200;
        int dot = 5;
        int maxOffset = barLength - dot;

        assertEquals(0, TimeUtils.getScaledTime(0, barLength, dot));
        assertEquals(maxOffset, TimeUtils.getScaledTime(TimeUtils.NEW_NIGHT_TICK, barLength, dot));
        assertEquals(0, TimeUtils.getScaledTime(TimeUtils.NEW_NIGHT_TICK + 1, barLength, dot));

        int endOfNight = TimeUtils.getScaledTime(TimeUtils.DAY_TICKS - 1, barLength, dot);
        assertTrue(endOfNight >= maxOffset - 1 && endOfNight <= maxOffset);
    }
}
