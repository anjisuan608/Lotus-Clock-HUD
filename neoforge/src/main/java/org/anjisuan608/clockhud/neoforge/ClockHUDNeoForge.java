package org.anjisuan608.clockhud.neoforge;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.NeoForge;
import org.anjisuan608.clockhud.ClockHUDMod;
import org.anjisuan608.clockhud.client.ClockRenderer;
import org.anjisuan608.clockhud.client.DayCountRenderer;
import org.anjisuan608.clockhud.client.HudConfig;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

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

        registerHudRenderListener();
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

    @SuppressWarnings("unchecked")
    private void registerHudRenderListener() {
        // 26.4.0.9-beta+ replaced RenderGuiEvent$Post with RenderHudEvent$Post; probe both for 26.1-26.4 compatibility.
        String[] candidates = {
                "net.neoforged.neoforge.client.event.RenderHudEvent$Post",
                "net.neoforged.neoforge.client.event.RenderGuiEvent$Post"
        };
        for (String className : candidates) {
            try {
                Class<?> rawClass = Class.forName(className);
                if (!Event.class.isAssignableFrom(rawClass)) {
                    continue;
                }
                Class<? extends Event> eventClass = (Class<? extends Event>) rawClass;
                MethodHandle getGuiGraphics = MethodHandles.publicLookup().findVirtual(
                        eventClass, "getGuiGraphics", MethodType.methodType(GuiGraphicsExtractor.class));
                NeoForge.EVENT_BUS.addListener(eventClass, event -> {
                    GuiGraphicsExtractor guiGraphics;
                    try {
                        guiGraphics = (GuiGraphicsExtractor) getGuiGraphics.invoke(event);
                    } catch (Throwable t) {
                        throw new RuntimeException("Failed to read GuiGraphicsExtractor from " + className, t);
                    }
                    if (clockRenderer != null) {
                        clockRenderer.render(guiGraphics);
                    }
                    if (dayCountRenderer != null) {
                        dayCountRenderer.render(guiGraphics);
                    }
                });
                return;
            } catch (ClassNotFoundException | NoSuchMethodException | IllegalAccessException ignored) {
                // Try next candidate
            }
        }
        throw new IllegalStateException("No compatible NeoForge HUD render event found");
    }

    private void onClientTick(ClientTickEvent.Pre event) {
        while (TOGGLE_KEY.consumeClick()) {
            HudConfig.guiActive = !HudConfig.guiActive;
        }
    }
}
