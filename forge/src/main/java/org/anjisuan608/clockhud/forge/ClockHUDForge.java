package org.anjisuan608.clockhud.forge;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.client.event.CustomizeGuiOverlayEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.config.ModConfigEvent;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import org.anjisuan608.clockhud.ClockHUDMod;
import org.anjisuan608.clockhud.client.ClockRenderer;
import org.anjisuan608.clockhud.client.DayCountRenderer;
import org.anjisuan608.clockhud.client.HudConfig;
import org.anjisuan608.clockhud.client.LotusConfigScreen;

/**
 * Forge entrypoint for Lotus Clock HUD (client-only behavior).
 */
@Mod(ClockHUDMod.MOD_ID)
public class ClockHUDForge {
    public ClockHUDForge(FMLJavaModLoadingContext context) {
        if (FMLEnvironment.dist == Dist.CLIENT) {
            ClientHandler.init(context);
        }
    }

    private static final class ClientHandler {
        private static final KeyMapping.Category CATEGORY =
                KeyMapping.Category.register(Identifier.fromNamespaceAndPath(ClockHUDMod.MOD_ID, "category"));

        private static final KeyMapping TOGGLE_KEY = new KeyMapping(
                "keys." + ClockHUDMod.MOD_ID + ".toggle",
                InputConstants.KEY_COMMA,
                CATEGORY
        );

        private static ClockRenderer clockRenderer;
        private static DayCountRenderer dayCountRenderer;

        private static void init(FMLJavaModLoadingContext context) {
            ClockHUDMod.init();
            context.registerConfig(ModConfig.Type.CLIENT, ForgeConfig.SPEC);
            context.registerExtensionPoint(
                    ConfigScreenHandler.ConfigScreenFactory.class,
                    () -> new ConfigScreenHandler.ConfigScreenFactory(
                            (mc, parent) -> new LotusConfigScreen(parent, ForgeConfig::saveFromHudConfig)
                    )
            );
            var modBusGroup = context.getModBusGroup();
            FMLClientSetupEvent.getBus(modBusGroup).addListener(ClientHandler::onClientSetup);
            ModConfigEvent.Loading.getBus(modBusGroup).addListener(ClientHandler::onConfigLoad);
            ModConfigEvent.Reloading.getBus(modBusGroup).addListener(ClientHandler::onConfigReload);
            RegisterKeyMappingsEvent.BUS.addListener(ClientHandler::onRegisterKeyMappings);
            CustomizeGuiOverlayEvent.Chat.BUS.addListener(ClientHandler::onRenderGui);
            TickEvent.ClientTickEvent.Pre.BUS.addListener(ClientHandler::onClientTick);
        }

        private static void onClientSetup(FMLClientSetupEvent event) {
            Minecraft mc = Minecraft.getInstance();
            clockRenderer = new ClockRenderer(mc);
            dayCountRenderer = new DayCountRenderer(mc);
        }

        private static void onConfigLoad(ModConfigEvent.Loading event) {
            if (event.getConfig().getSpec() == ForgeConfig.SPEC) {
                ForgeConfig.syncToHudConfig();
            }
        }

        private static void onConfigReload(ModConfigEvent.Reloading event) {
            if (event.getConfig().getSpec() == ForgeConfig.SPEC) {
                ForgeConfig.syncToHudConfig();
            }
        }

        private static void onRegisterKeyMappings(RegisterKeyMappingsEvent event) {
            event.register(TOGGLE_KEY);
        }

        private static void onRenderGui(CustomizeGuiOverlayEvent.Chat event) {
            if (clockRenderer != null) {
                clockRenderer.render(event.getGuiGraphics());
            }
            if (dayCountRenderer != null) {
                dayCountRenderer.render(event.getGuiGraphics());
            }
        }

        private static void onClientTick(TickEvent.ClientTickEvent.Pre event) {
            while (TOGGLE_KEY.consumeClick()) {
                HudConfig.guiActive = !HudConfig.guiActive;
            }
        }
    }
}
