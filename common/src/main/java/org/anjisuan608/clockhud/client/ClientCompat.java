package org.anjisuan608.clockhud.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.function.Consumer;

/**
 * Cross-version compatibility helpers for Minecraft 26.1 - 26.4 client APIs.
 */
public final class ClientCompat {
    private static final MethodHandle GUI_HUD_GETTER;
    private static final MethodHandle HUD_IS_HIDDEN;
    private static final Field OPTIONS_HIDE_GUI;

    private static final MethodHandle GUI_SET_SCREEN;
    private static final MethodHandle MC_SET_SCREEN;

    private static final Method CYCLE_ON_OFF_BUILDER;
    private static final Method CYCLE_BUILDER_CREATE;
    private static final Class<?> CYCLE_ON_VALUE_CHANGE_TYPE;

    static {
        MethodHandles.Lookup lookup = MethodHandles.publicLookup();

        // 26.2+ uses mc.gui.hud.isHidden(); 26.1.x uses mc.options.hideGui.
        MethodHandle hudGetter = null;
        MethodHandle isHidden = null;
        Field hideGui = null;
        try {
            Field hudField = Gui.class.getField("hud");
            hudGetter = lookup.unreflectGetter(hudField);
            isHidden = lookup.findVirtual(
                    hudField.getType(), "isHidden", MethodType.methodType(boolean.class));
        } catch (ReflectiveOperationException e) {
            try {
                hideGui = Options.class.getField("hideGui");
            } catch (NoSuchFieldException ignored) {
            }
        }
        GUI_HUD_GETTER = hudGetter;
        HUD_IS_HIDDEN = isHidden;
        OPTIONS_HIDE_GUI = hideGui;

        // 26.2+ uses mc.gui.setScreen(Screen); 26.1.x uses mc.setScreen(Screen).
        MethodHandle guiSetScreen = null;
        MethodHandle mcSetScreen = null;
        try {
            guiSetScreen = lookup.findVirtual(
                    Gui.class, "setScreen", MethodType.methodType(void.class, Screen.class));
        } catch (ReflectiveOperationException e) {
            try {
                mcSetScreen = lookup.findVirtual(
                        Minecraft.class, "setScreen", MethodType.methodType(void.class, Screen.class));
            } catch (ReflectiveOperationException ignored) {
            }
        }
        GUI_SET_SCREEN = guiSetScreen;
        MC_SET_SCREEN = mcSetScreen;

        // 26.4 moved CycleButton.Builder / OnValueChange to AbstractCycleButton.
        Method onOffBuilder = null;
        Method builderCreate = null;
        Class<?> onValueChangeType = null;
        try {
            onOffBuilder = CycleButton.class.getMethod("onOffBuilder", boolean.class);
            Class<?> builderClass = onOffBuilder.getReturnType();
            for (Method m : builderClass.getMethods()) {
                if ("create".equals(m.getName()) && m.getParameterCount() == 6) {
                    Class<?>[] params = m.getParameterTypes();
                    if (params[0] == int.class && params[1] == int.class
                            && params[2] == int.class && params[3] == int.class
                            && params[4] == Component.class && params[5].isInterface()) {
                        builderCreate = m;
                        onValueChangeType = params[5];
                        break;
                    }
                }
            }
        } catch (ReflectiveOperationException ignored) {
        }
        CYCLE_ON_OFF_BUILDER = onOffBuilder;
        CYCLE_BUILDER_CREATE = builderCreate;
        CYCLE_ON_VALUE_CHANGE_TYPE = onValueChangeType;
    }

    private ClientCompat() {
    }

    /**
     * Checks whether the HUD is currently hidden (e.g. via F1).
     */
    public static boolean isHudHidden(Minecraft mc) {
        if (GUI_HUD_GETTER != null && HUD_IS_HIDDEN != null && mc.gui != null) {
            try {
                Object hud = GUI_HUD_GETTER.invoke(mc.gui);
                return hud != null && (boolean) HUD_IS_HIDDEN.invoke(hud);
            } catch (Throwable t) {
                throw new RuntimeException("Failed to check Gui.hud.isHidden()", t);
            }
        }
        if (OPTIONS_HIDE_GUI != null && mc.options != null) {
            try {
                return OPTIONS_HIDE_GUI.getBoolean(mc.options);
            } catch (IllegalAccessException t) {
                throw new RuntimeException("Failed to read Options.hideGui", t);
            }
        }
        return false;
    }

    /**
     * Sets the active client screen across MC 26.1 - 26.4.
     */
    public static void setScreen(Minecraft mc, Screen screen) {
        if (mc == null) {
            return;
        }
        if (GUI_SET_SCREEN != null && mc.gui != null) {
            try {
                GUI_SET_SCREEN.invoke(mc.gui, screen);
                return;
            } catch (Throwable t) {
                throw new RuntimeException("Failed to invoke Gui.setScreen(Screen)", t);
            }
        }
        if (MC_SET_SCREEN != null) {
            try {
                MC_SET_SCREEN.invoke(mc, screen);
            } catch (Throwable t) {
                throw new RuntimeException("Failed to invoke Minecraft.setScreen(Screen)", t);
            }
        }
    }

    /**
     * Creates an on/off CycleButton without binding bytecode to 26.4-only AbstractCycleButton types.
     */
    public static CycleButton<?> createOnOffCycleButton(
            int x, int y, int width, int height,
            Component message, boolean initialValue, Consumer<Boolean> onChange) {
        if (CYCLE_ON_OFF_BUILDER == null || CYCLE_BUILDER_CREATE == null || CYCLE_ON_VALUE_CHANGE_TYPE == null) {
            throw new IllegalStateException("CycleButton.onOffBuilder/create not found");
        }
        try {
            Object builder = CYCLE_ON_OFF_BUILDER.invoke(null, initialValue);
            Object callback = Proxy.newProxyInstance(
                    CYCLE_ON_VALUE_CHANGE_TYPE.getClassLoader(),
                    new Class<?>[]{CYCLE_ON_VALUE_CHANGE_TYPE},
                    (proxy, method, args) -> {
                        if (method.getDeclaringClass() != Object.class
                                && args != null && args.length >= 2 && args[1] instanceof Boolean val) {
                            onChange.accept(val);
                        }
                        return null;
                    }
            );
            return (CycleButton<?>) CYCLE_BUILDER_CREATE.invoke(
                    builder, x, y, width, height, message, callback);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException("Failed to create CycleButton", e);
        }
    }
}
