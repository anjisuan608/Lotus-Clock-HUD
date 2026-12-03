package org.anjisuan608.clockhud;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Core initialization entry point for Lotus Clock HUD (platform-independent).
 */
public final class ClockHUDMod {
    public static final String MOD_ID = "lotusclockhud";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static boolean initialized = false;

    private ClockHUDMod() {
    }

    /**
     * Initializes the common mod state.
     */
    public static void init() {
        if (initialized) {
            return;
        }
        initialized = true;
        LOGGER.info("Lotus Clock HUD initialized.");
    }
}
