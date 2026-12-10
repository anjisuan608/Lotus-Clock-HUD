package org.anjisuan608.clockhud.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.resources.Identifier;
import org.anjisuan608.clockhud.ClockHUDMod;
import org.anjisuan608.clockhud.utils.TimeUtils;

/**
 * Renders the clock HUD: a dot track plus a sun/moon position indicator.
 */
public class ClockRenderer {
    private static final Identifier HUD_TEXTURE =
            Identifier.fromNamespaceAndPath(ClockHUDMod.MOD_ID, "textures/gui/gui_clock.png");
    private static final Identifier DOT_LARGE_TEXTURE =
            Identifier.fromNamespaceAndPath(ClockHUDMod.MOD_ID, "textures/gui/dot_large.png");
    private static final Identifier DOT_SMALL_TEXTURE =
            Identifier.fromNamespaceAndPath(ClockHUDMod.MOD_ID, "textures/gui/dot_small.png");

    private final Minecraft mc;

    public ClockRenderer(Minecraft mc) {
        this.mc = mc;
    }

    /**
     * Renders the clock HUD if active and not hidden.
     *
     * @param guiGraphics the GUI graphics context
     */
    public void render(GuiGraphicsExtractor guiGraphics) {
        if (!HudConfig.guiActive || ClientCompat.isHudHidden(mc)) {
            return;
        }
        if (HudConfig.hideInDebug && mc.getDebugOverlay().showDebugScreen()) {
            return;
        }

        ClientLevel level = mc.level;
        if (level == null) {
            return;
        }

        float scale = Math.max((float) HudConfig.scale, HudConfig.MIN_SCALE);

        int xCoord;
        if (HudConfig.centeredClock) {
            float totalWidth = 2 * HudConfig.TRACK_OFFSET + HudConfig.BAR_LENGTH;
            xCoord = (int) ((guiGraphics.guiWidth() - totalWidth * scale) / (2 * scale));
        } else {
            xCoord = HudConfig.xCoord;
        }

        int yCoord = HudConfig.yCoord;
        float trackCenterY = yCoord + HudConfig.ICON_HEIGHT / 2.0F;

        guiGraphics.pose().pushMatrix();
        guiGraphics.pose().scale(scale, scale);

        drawTrackDots(guiGraphics, xCoord + HudConfig.TRACK_OFFSET, trackCenterY);

        int currentTime = TimeUtils.getCurrentTime(level);
        int scaledTime = TimeUtils.getScaledTime(currentTime, HudConfig.BAR_LENGTH, HudConfig.DOT);
        if (TimeUtils.isDay(currentTime)) {
            int sunX = xCoord + scaledTime;
            blitRegion(guiGraphics, HUD_TEXTURE,
                    sunX, yCoord,
                    0, HudConfig.BAR_HEIGHT,
                    HudConfig.SUN_WIDTH, HudConfig.ICON_HEIGHT,
                    HudConfig.UV_TEXTURE_WIDTH, HudConfig.UV_TEXTURE_HEIGHT);
        } else {
            int moonX = xCoord + (HudConfig.SUN_WIDTH - HudConfig.MOON_WIDTH) / 2 + scaledTime;
            blitRegion(guiGraphics, HUD_TEXTURE,
                    moonX, yCoord,
                    HudConfig.SUN_WIDTH, HudConfig.BAR_HEIGHT,
                    HudConfig.MOON_WIDTH, HudConfig.ICON_HEIGHT,
                    HudConfig.UV_TEXTURE_WIDTH, HudConfig.UV_TEXTURE_HEIGHT);
        }

        guiGraphics.pose().popMatrix();
    }

    private static void drawTrackDots(GuiGraphicsExtractor guiGraphics, float trackStartX, float trackCenterY) {
        int largeSize = Math.round(HudConfig.DOT_LARGE_RADIUS * 2.0F);
        int largeHalf = largeSize / 2;
        for (float cx : HudConfig.DOT_LARGE_CENTER_X) {
            int x = Math.round(trackStartX + cx) - largeHalf;
            int y = Math.round(trackCenterY) - largeHalf;
            blitRegion(guiGraphics, DOT_LARGE_TEXTURE,
                    x, y, 0, 0, largeSize, largeSize, largeSize, largeSize);
        }

        int smallSize = Math.round(HudConfig.DOT_SMALL_RADIUS * 2.0F);
        int smallHalf = smallSize / 2;
        for (float cx : HudConfig.DOT_SMALL_CENTER_X) {
            int x = Math.round(trackStartX + cx) - smallHalf;
            int y = Math.round(trackCenterY) - smallHalf;
            blitRegion(guiGraphics, DOT_SMALL_TEXTURE,
                    x, y, 0, 0, smallSize, smallSize, smallSize, smallSize);
        }
    }

    private static void blitRegion(GuiGraphicsExtractor guiGraphics, Identifier texture,
            int x, int y, float u, float v, int width, int height, int textureWidth, int textureHeight) {
        float u0 = u / textureWidth;
        float u1 = (u + width) / textureWidth;
        float v0 = v / textureHeight;
        float v1 = (v + height) / textureHeight;
        guiGraphics.blit(texture, x, y, x + width, y + height, u0, u1, v0, v1);
    }
}
