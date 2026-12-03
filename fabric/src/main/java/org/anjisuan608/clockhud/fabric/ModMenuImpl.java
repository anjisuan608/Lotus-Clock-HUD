package org.anjisuan608.clockhud.fabric;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import org.anjisuan608.clockhud.client.LotusConfigScreen;
import org.anjisuan608.clockhud.config.ModConfig;

/**
 * Mod Menu integration for Lotus Clock HUD on Fabric/Quilt.
 */
public class ModMenuImpl implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return parent -> new LotusConfigScreen(parent, ModConfig::save);
    }
}
