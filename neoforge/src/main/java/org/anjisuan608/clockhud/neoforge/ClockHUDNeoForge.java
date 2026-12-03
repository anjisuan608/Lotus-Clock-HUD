package org.anjisuan608.clockhud.neoforge;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.NeoForge;
import org.anjisuan608.clockhud.ClockHUDMod;
import org.anjisuan608.clockhud.client.ClockRenderer;
import org.anjisuan608.clockhud.client.DayCountRenderer;
import org.anjisuan608.clockhud.client.HudConfig;

/**
 * NeoForge client entrypoint for Lotus Clock HUD.
 */
@Mod(value = ClockHUDMod.MOD_ID, dist = Dist.CLIENT)
public class ClockHUDNeoForge {
    private static final KeyMapping.Category CATEGORY =
            KeyMapping.Category.register(Identifier.fromNamespaceAndPath(ClockHUDMod.MOD_ID, "category"));

    private static final KeyMapping TOGGLE_KEY = new KeyMapping(
            "keys." + ClockHUDMod.MOD_ID + ".toggle",
            InputConstants.KEY_COMMA,
            CATEGORY
    );

    private ClockRenderer clockRenderer;
    private DayCountRenderer dayCountRenderer;

    public ClockHUDNeoForge(IEventBus modEventBus, ModContainer modContainer) {
        ClockHUDMod.init();
        modContainer.registerConfig(ModConfig.Type.CLIENT, NeoForgeConfig.SPEC);
        modContainer.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        modEventBus.addListener(this::onClientSetup);
        modEventBus.addListener(this::onRegisterKeyMappings);
        modEventBus.addListener(this::onConfigLoad);
        modEventBus.addListener(this::onConfigReload);
    }

    private void onClientSetup(FMLClientSetupEvent event) {
        Minecraft mc = Minecraft.getInstance();
        this.clockRenderer = new ClockRenderer(mc);
        this.dayCountRenderer = new DayCountRenderer(mc);

        NeoForge.EVENT_BUS.addListener(this::onRenderGui);
        NeoForge.EVENT_BUS.addListener(this::onClientTick);
    }

    private void onConfigLoad(ModConfigEvent.Loading event) {
        if (event.getConfig().getSpec() == NeoForgeConfig.SPEC) {
            NeoForgeConfig.syncToHudConfig();
        }
    }

    private void onConfigReload(ModConfigEvent.Reloading event) {
        if (event.getConfig().getSpec() == NeoForgeConfig.SPEC) {
            NeoForgeConfig.syncToHudConfig();
        }
    }

    private void onRegisterKeyMappings(RegisterKeyMappingsEvent event) {
        event.registerCategory(CATEGORY);
        event.register(TOGGLE_KEY);
    }

    private void onRenderGui(RenderGuiEvent.Post event) {
        if (clockRenderer != null) {
            clockRenderer.render(event.getGuiGraphics());
        }
        if (dayCountRenderer != null) {
            dayCountRenderer.render(event.getGuiGraphics());
        }
    }

    private void onClientTick(ClientTickEvent.Pre event) {
        while (TOGGLE_KEY.consumeClick()) {
            HudConfig.guiActive = !HudConfig.guiActive;
        }
    }
}
