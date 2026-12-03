package org.anjisuan608.clockhud.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import org.anjisuan608.clockhud.ClockHUDMod;

/**
 * Native client configuration screen for Lotus Clock HUD (shared across platforms).
 */
public class LotusConfigScreen extends Screen {
    private static final int FIELD_WIDTH = 150;
    private static final int ROW_HEIGHT = 24;
    private static final int WIDGET_HEIGHT = 20;

    private final Screen parent;
    private final Runnable onSave;

    private boolean showDayCount;
    private boolean centeredClock;
    private boolean hideInDebug;

    private EditBox xCoordBox;
    private EditBox yCoordBox;
    private EditBox scaleBox;

    public LotusConfigScreen(Screen parent, Runnable onSave) {
        super(Component.translatable(ClockHUDMod.MOD_ID + ".configuration.title"));
        this.parent = parent;
        this.onSave = onSave;
        this.showDayCount = HudConfig.showDayCount;
        this.centeredClock = HudConfig.centeredClock;
        this.hideInDebug = HudConfig.hideInDebug;
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        int startY = 44;
        int buttonWidth = 220;

        this.addRenderableWidget(
                CycleButton.onOffBuilder(this.showDayCount)
                        .create(centerX - buttonWidth / 2, startY, buttonWidth, WIDGET_HEIGHT,
                                Component.translatable(ClockHUDMod.MOD_ID + ".configuration.showDayCount"),
                                (btn, val) -> this.showDayCount = val)
        );

        this.addRenderableWidget(
                CycleButton.onOffBuilder(this.centeredClock)
                        .create(centerX - buttonWidth / 2, startY + ROW_HEIGHT, buttonWidth, WIDGET_HEIGHT,
                                Component.translatable(ClockHUDMod.MOD_ID + ".configuration.centeredClock"),
                                (btn, val) -> this.centeredClock = val)
        );

        this.addRenderableWidget(
                CycleButton.onOffBuilder(this.hideInDebug)
                        .create(centerX - buttonWidth / 2, startY + ROW_HEIGHT * 2, buttonWidth, WIDGET_HEIGHT,
                                Component.translatable(ClockHUDMod.MOD_ID + ".configuration.hideInDebug"),
                                (btn, val) -> this.hideInDebug = val)
        );

        int fieldX = centerX + 10;
        this.xCoordBox = new EditBox(this.font, fieldX, startY + ROW_HEIGHT * 3 + 4, FIELD_WIDTH, WIDGET_HEIGHT,
                Component.translatable(ClockHUDMod.MOD_ID + ".configuration.xCoord"));
        this.xCoordBox.setValue(Integer.toString(HudConfig.xCoord));
        this.addRenderableWidget(this.xCoordBox);

        this.yCoordBox = new EditBox(this.font, fieldX, startY + ROW_HEIGHT * 4 + 4, FIELD_WIDTH, WIDGET_HEIGHT,
                Component.translatable(ClockHUDMod.MOD_ID + ".configuration.yCoord"));
        this.yCoordBox.setValue(Integer.toString(HudConfig.yCoord));
        this.addRenderableWidget(this.yCoordBox);

        this.scaleBox = new EditBox(this.font, fieldX, startY + ROW_HEIGHT * 5 + 4, FIELD_WIDTH, WIDGET_HEIGHT,
                Component.translatable(ClockHUDMod.MOD_ID + ".configuration.scale"));
        this.scaleBox.setValue(Double.toString(HudConfig.scale));
        this.addRenderableWidget(this.scaleBox);

        int footerY = this.height - 32;
        this.addRenderableWidget(
                Button.builder(CommonComponents.GUI_DONE, btn -> saveAndClose())
                        .bounds(centerX - 155, footerY, 150, WIDGET_HEIGHT)
                        .build()
        );
        this.addRenderableWidget(
                Button.builder(CommonComponents.GUI_CANCEL, btn -> onClose())
                        .bounds(centerX + 5, footerY, 150, WIDGET_HEIGHT)
                        .build()
        );
    }

    private void saveAndClose() {
        HudConfig.showDayCount = this.showDayCount;
        HudConfig.centeredClock = this.centeredClock;
        HudConfig.hideInDebug = this.hideInDebug;
        HudConfig.xCoord = parseNonNegativeInt(this.xCoordBox.getValue(), HudConfig.xCoord);
        HudConfig.yCoord = parseNonNegativeInt(this.yCoordBox.getValue(), HudConfig.yCoord);
        HudConfig.scale = parseClampedDouble(this.scaleBox.getValue(), HudConfig.scale, 0.0, 3.0);

        if (this.onSave != null) {
            this.onSave.run();
        }
        onClose();
    }

    @Override
    public void onClose() {
        if (this.minecraft != null && this.minecraft.gui != null) {
            this.minecraft.gui.setScreen(this.parent);
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(guiGraphics, mouseX, mouseY, partialTick);
        guiGraphics.centeredText(this.font, this.title, this.width / 2, 16, 0xFFFFFFFF);

        int labelRightX = this.width / 2;
        int startY = 44 + ROW_HEIGHT * 3 + 10;
        drawRightAlignedLabel(guiGraphics, ClockHUDMod.MOD_ID + ".configuration.xCoord", labelRightX, startY);
        drawRightAlignedLabel(guiGraphics, ClockHUDMod.MOD_ID + ".configuration.yCoord", labelRightX, startY + ROW_HEIGHT);
        drawRightAlignedLabel(guiGraphics, ClockHUDMod.MOD_ID + ".configuration.scale", labelRightX, startY + ROW_HEIGHT * 2);
    }

    private void drawRightAlignedLabel(GuiGraphicsExtractor guiGraphics, String key, int rightX, int y) {
        Component label = Component.translatable(key);
        int width = this.font.width(label);
        guiGraphics.text(this.font, label, rightX - width, y, 0xFFE0E0E0, false);
    }

    private static int parseNonNegativeInt(String text, int fallback) {
        try {
            return Math.max(0, Integer.parseInt(text.trim()));
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    private static double parseClampedDouble(String text, double fallback, double min, double max) {
        try {
            double parsed = Double.parseDouble(text.trim());
            if (Double.isNaN(parsed) || Double.isInfinite(parsed)) {
                return fallback;
            }
            return Math.max(min, Math.min(max, parsed));
        } catch (NumberFormatException e) {
            return fallback;
        }
    }
}
