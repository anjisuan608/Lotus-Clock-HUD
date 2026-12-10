package org.anjisuan608.clockhud.fabric;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import org.anjisuan608.clockhud.ClockHUDMod;
import org.anjisuan608.clockhud.client.ClockRenderer;
import org.anjisuan608.clockhud.client.DayCountRenderer;
import org.anjisuan608.clockhud.client.HudConfig;

/**
 * Registers Fabric client keybindings, tick handlers, and HUD elements.
 */
public final class FabricClientInit {
    private static final KeyMapping.Category CATEGORY =
            KeyMapping.Category.register(Identifier.fromNamespaceAndPath(ClockHUDMod.MOD_ID, "category"));

    private static final KeyMapping TOGGLE_KEY = new KeyMapping(
            "keys." + ClockHUDMod.MOD_ID + ".toggle",
            InputConstants.KEY_COMMA,
            CATEGORY
    );

    private FabricClientInit() {
    }

    /**
     * Registers Fabric client listeners and key mappings.
     */
    public static void init() {
        KeyMappingHelper.registerKeyMapping(TOGGLE_KEY);

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (TOGGLE_KEY.consumeClick()) {
                HudConfig.guiActive = !HudConfig.guiActive;
            }
        });

        Minecraft mc = Minecraft.getInstance();
        ClockRenderer clockRenderer = new ClockRenderer(mc);
        DayCountRenderer dayCountRenderer = new DayCountRenderer(mc);

        HudElementRegistry.addLast(
                Identifier.fromNamespaceAndPath(ClockHUDMod.MOD_ID, "clock_hud"),
                new HudElement() {
                    // MC 26.4+
                    public void extractRenderState(GuiGraphicsExtractor guiGraphics) {
                        clockRenderer.render(guiGraphics);
                        dayCountRenderer.render(guiGraphics);
                    }

                    // MC 26.1 - 26.3 compatibility
                    public void extractRenderState(GuiGraphicsExtractor guiGraphics, DeltaTracker tickCounter) {
                        extractRenderState(guiGraphics);
                    }

                    public void render(GuiGraphicsExtractor guiGraphics, DeltaTracker tickCounter) {
                        extractRenderState(guiGraphics);
                    }
                }
        );
    }
}
