package org.anjisuan608.clockhud.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Util;
import org.anjisuan608.clockhud.ClockHUDMod;
import org.anjisuan608.clockhud.utils.TimeUtils;

/**
 * Renders an animated "Day: N" text at the beginning of each new day.
 */
public class DayCountRenderer {
    private static final int ANIMATION_TIME = 3000;
    private static final int NEW_DAY_WINDOW = 1000;

    private final Minecraft mc;
    private long endAnimationTime;
    private boolean isRunning;
    private String dayString;
    private ClientLevel lastLevel;
    private long lastDay = -1;
    private boolean pendingAnnouncement;

    public DayCountRenderer(Minecraft mc) {
        this.mc = mc;
        this.isRunning = false;
    }

    /**
     * Renders the day count animation when a new day starts or when entering a world.
     *
     * @param guiGraphics the GUI graphics context
     */
    public void render(GuiGraphicsExtractor guiGraphics) {
        if (ClientCompat.isHudHidden(mc)) {
            return;
        }

        ClientLevel level = mc.level;
        if (level == null) {
            return;
        }

        if (level != lastLevel) {
            lastLevel = level;
            lastDay = -1;
            dayString = null;
            isRunning = false;
            pendingAnnouncement = true;
        }

        if (HudConfig.showDayCount && (isRunning || isNewDay(level))) {
            long currentTime = Util.getMillis();

            if (isRunning && currentTime >= endAnimationTime) {
                isRunning = false;
                return;
            }

            if (!isRunning) {
                isRunning = true;
                endAnimationTime = currentTime + ANIMATION_TIME;
                dayString = formDayString(level);
            }

            float percentRemaining = (endAnimationTime - currentTime) / (float) ANIMATION_TIME;
            float scaleFactor = getScaleFactor(percentRemaining);

            float textWidth = mc.font.width(dayString);
            float centerX = guiGraphics.guiWidth() / 2.0F;
            float topY = guiGraphics.guiHeight() / 7.0F;

            guiGraphics.pose().pushMatrix();
            guiGraphics.pose().translate(centerX, topY);
            guiGraphics.pose().scale(scaleFactor, scaleFactor);
            guiGraphics.pose().translate(-textWidth / 2.0F, 0.0F);

            int alpha = Math.max(getOpacityFactor(percentRemaining), 5);
            int color = (alpha << 24) | 0xFFFFFF;

            guiGraphics.text(mc.font, dayString, 0, 0, color, false);

            guiGraphics.pose().popMatrix();
        }
    }

    private boolean isNewDay(ClientLevel level) {
        long day = TimeUtils.getDayCount(level);
        long dayTime = TimeUtils.getCurrentTime(level);

        if (pendingAnnouncement) {
            pendingAnnouncement = false;
            lastDay = day;
            return true;
        }
        if (day == lastDay) {
            return false;
        }
        if (dayTime >= 0 && dayTime < NEW_DAY_WINDOW) {
            lastDay = day;
            return true;
        }
        return false;
    }

    private String formDayString(ClientLevel level) {
        return Component.translatable(ClockHUDMod.MOD_ID + ".daycount", TimeUtils.getDayCount(level)).getString();
    }

    private float getScaleFactor(float percentRemaining) {
        return 2.5F - percentRemaining / 2.0F;
    }

    private int getOpacityFactor(float percentRemaining) {
        if (percentRemaining > 0.8F) {
            return (int) (255 * (0.8F - scale(percentRemaining, 0.8F, 1.0F, 0.0F, 0.8F)));
        } else if (percentRemaining < 0.2F) {
            return (int) (255 * scale(percentRemaining, 0.0F, 0.2F, 0.0F, 0.8F));
        } else {
            return (int) (255 * 0.8F);
        }
    }

    private float scale(float valueIn, float baseMin, float baseMax, float limitMin, float limitMax) {
        return ((limitMax - limitMin) * (valueIn - baseMin) / (baseMax - baseMin)) + limitMin;
    }
}
