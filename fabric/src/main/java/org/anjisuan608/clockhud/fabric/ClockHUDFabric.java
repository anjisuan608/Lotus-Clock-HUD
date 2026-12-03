package org.anjisuan608.clockhud.fabric;

import net.fabricmc.api.ClientModInitializer;
import org.anjisuan608.clockhud.ClockHUDMod;
import org.anjisuan608.clockhud.config.ModConfig;

/**
 * Fabric client entrypoint for Lotus Clock HUD.
 */
public class ClockHUDFabric implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClockHUDMod.init();
        ModConfig.load();
        FabricClientInit.init();
    }
}
