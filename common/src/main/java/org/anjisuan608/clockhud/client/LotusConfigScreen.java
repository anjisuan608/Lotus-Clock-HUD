package org.anjisuan608.clockhud.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import org.anjisuan608.clockhud.ClockHUDMod;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

/**
 * Native client configuration screen for Lotus Clock HUD (shared across platforms).
 */
public class LotusConfigScreen extends Screen {
    private static final int BUTTON_WIDTH = 220;
    private static final int FIELD_WIDTH = 110;
    private static final int ROW_HEIGHT = 24;
    private static final int WIDGET_HEIGHT = 20;

    // 26.4 changed Screen.extractRenderState from 4 args to 1 arg; keep both for 26.1-26.4 binary compatibility.
    private static final MethodHandle SUPER_EXTRACT_1 = findSuperExtract(
            MethodType.methodType(void.class, GuiGraphicsExtractor.class));
    private static final MethodHandle SUPER_EXTRACT_4 = findSuperExtract(
            MethodType.methodType(void.class, GuiGraphicsExtractor.class, int.class, int.class, float.class));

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
        int leftX = centerX - BUTTON_WIDTH / 2;

        this.addRenderableWidget(
                ClientCompat.createOnOffCycleButton(
                        leftX, startY, BUTTON_WIDTH, WIDGET_HEIGHT,
                        Component.translatable(ClockHUDMod.MOD_ID + ".configuration.showDayCount"),
                        this.showDayCount,
                        val -> this.showDayCount = val)
        );

        this.addRenderableWidget(
                ClientCompat.createOnOffCycleButton(
                        leftX, startY + ROW_HEIGHT, BUTTON_WIDTH, WIDGET_HEIGHT,
                        Component.translatable(ClockHUDMod.MOD_ID + ".configuration.centeredClock"),
                        this.centeredClock,
                        val -> this.centeredClock = val)
        );

        this.addRenderableWidget(
                ClientCompat.createOnOffCycleButton(
                        leftX, startY + ROW_HEIGHT * 2, BUTTON_WIDTH, WIDGET_HEIGHT,
                        Component.translatable(ClockHUDMod.MOD_ID + ".configuration.hideInDebug"),
                        this.hideInDebug,
                        val -> this.hideInDebug = val)
        );

        int fieldX = centerX + BUTTON_WIDTH / 2 - FIELD_WIDTH;
        this.xCoordBox = new EditBox(this.font, fieldX, startY + ROW_HEIGHT * 3, FIELD_WIDTH, WIDGET_HEIGHT,
                Component.translatable(ClockHUDMod.MOD_ID + ".configuration.xCoord"));
        this.xCoordBox.setValue(Integer.toString(HudConfig.xCoord));
        this.addRenderableWidget(this.xCoordBox);

        this.yCoordBox = new EditBox(this.font, fieldX, startY + ROW_HEIGHT * 4, FIELD_WIDTH, WIDGET_HEIGHT,
                Component.translatable(ClockHUDMod.MOD_ID + ".configuration.yCoord"));
        this.yCoordBox.setValue(Integer.toString(HudConfig.yCoord));
        this.addRenderableWidget(this.yCoordBox);

        this.scaleBox = new EditBox(this.font, fieldX, startY + ROW_HEIGHT * 5, FIELD_WIDTH, WIDGET_HEIGHT,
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
        ClientCompat.setScreen(this.minecraft, this.parent);
    }

    // MC 26.4+ entry point
    public void extractRenderState(GuiGraphicsExtractor guiGraphics) {
        if (SUPER_EXTRACT_1 != null) {
            try {
                SUPER_EXTRACT_1.invokeExact(this, guiGraphics);
            } catch (Throwable t) {
                throw new RuntimeException("Failed to invoke Screen.extractRenderState(GuiGraphicsExtractor)", t);
            }
        }
        renderLabels(guiGraphics);
    }

    // MC 26.1 - 26.3 entry point
    public void extractRenderState(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick) {
        if (SUPER_EXTRACT_4 != null) {
            try {
                SUPER_EXTRACT_4.invokeExact(this, guiGraphics, mouseX, mouseY, partialTick);
            } catch (Throwable t) {
                throw new RuntimeException(
                        "Failed to invoke Screen.extractRenderState(GuiGraphicsExtractor, int, int, float)", t);
            }
        }
        renderLabels(guiGraphics);
    }

    private void renderLabels(GuiGraphicsExtractor guiGraphics) {
        guiGraphics.centeredText(this.font, this.title, this.width / 2, 16, 0xFFFFFFFF);

        int labelX = this.width / 2 - BUTTON_WIDTH / 2;
        int labelOffsetY = (WIDGET_HEIGHT - this.font.lineHeight) / 2;
        int startY = 44 + ROW_HEIGHT * 3 + labelOffsetY;
        drawLeftAlignedLabel(guiGraphics, ClockHUDMod.MOD_ID + ".configuration.xCoord", labelX, startY);
        drawLeftAlignedLabel(guiGraphics, ClockHUDMod.MOD_ID + ".configuration.yCoord", labelX, startY + ROW_HEIGHT);
        drawLeftAlignedLabel(guiGraphics, ClockHUDMod.MOD_ID + ".configuration.scale", labelX, startY + ROW_HEIGHT * 2);
    }

    private static MethodHandle findSuperExtract(MethodType type) {
        try {
            return MethodHandles.lookup().findSpecial(
                    Screen.class, "extractRenderState", type, LotusConfigScreen.class);
        } catch (NoSuchMethodException | IllegalAccessException e) {
            return null;
        }
    }

    private void drawLeftAlignedLabel(GuiGraphicsExtractor guiGraphics, String key, int leftX, int y) {
        Component label = Component.translatable(key);
        guiGraphics.text(this.font, label, leftX, y, 0xFFE0E0E0, false);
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
