package de.rift.mod;

import java.lang.reflect.Method;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

/** Bruecke zwischen Minecraft-Versionen (1.21.x nutzt GLFW, ab 26.x SDL / andere Namen) – per Reflection, damit ein Quellcode fuer alle Versionen baut. */
public final class Compat {
    public static final int KEY_ESCAPE = 256, KEY_ENTER = 257, KEY_LEFT_CONTROL = 341;
    private static Method glfwKey, glfwMouse, glfwName, icKey, setScreen, setScreenAndShow, dayTime, clockTime;
    private static boolean init;

    private Compat() {}

    private static synchronized void init() {
        if (init) return; init = true;
        try { Class<?> g = Class.forName("org.lwjgl.glfw.GLFW"); glfwKey = g.getMethod("glfwGetKey", long.class, int.class); glfwMouse = g.getMethod("glfwGetMouseButton", long.class, int.class); glfwName = g.getMethod("glfwGetKeyName", int.class, int.class); } catch (Throwable ignored) {}
        try { icKey = Class.forName("com.mojang.blaze3d.platform.InputConstants").getMethod("isKeyDown", int.class); } catch (Throwable ignored) {}
        try { setScreen = Minecraft.class.getMethod("setScreen", Screen.class); } catch (Throwable ignored) {}
        try { setScreenAndShow = Minecraft.class.getMethod("setScreenAndShow", Screen.class); } catch (Throwable ignored) {}
        try { dayTime = net.minecraft.world.level.Level.class.getMethod("getDayTime"); } catch (Throwable ignored) {}
        try { clockTime = net.minecraft.world.level.Level.class.getMethod("getOverworldClockTime"); } catch (Throwable ignored) {}
    }

    private static long handle() { try { return (long) Minecraft.getInstance().getWindow().getClass().getMethod("handle").invoke(Minecraft.getInstance().getWindow()); } catch (Throwable t) { return 0L; } }

    public static boolean keyDown(int key) {
        init(); if (key <= 0) return false;
        try { if (glfwKey != null) return ((int) glfwKey.invoke(null, handle(), key)) == 1; } catch (Throwable ignored) {}
        try { if (icKey != null) return (boolean) icKey.invoke(null, key); } catch (Throwable ignored) {}
        return false;
    }

    public static boolean mouseDown(int btn) {
        init(); if (btn < 0) return false;
        try { if (glfwMouse != null) return ((int) glfwMouse.invoke(null, handle(), btn)) == 1; } catch (Throwable ignored) {}
        try { Object mh = Minecraft.getInstance().mouseHandler; String n = btn == 0 ? "isLeftPressed" : btn == 1 ? "isRightPressed" : btn == 2 ? "isMiddlePressed" : null; if (n != null) return (boolean) mh.getClass().getMethod(n).invoke(mh); } catch (Throwable ignored) {}
        return false;
    }

    public static String keyName(int key) {
        init();
        try { if (glfwName != null) { Object n = glfwName.invoke(null, key, 0); if (n != null) return String.valueOf(n); } } catch (Throwable ignored) {}
        try { Class<?> ic = Class.forName("com.mojang.blaze3d.platform.InputConstants"); Object type = Class.forName("com.mojang.blaze3d.platform.InputConstants$Type").getField("KEYSYM").get(null);
              Object k = type.getClass().getMethod("getOrCreate", int.class).invoke(type, key); Object comp = k.getClass().getMethod("getDisplayName").invoke(k); return String.valueOf(comp.getClass().getMethod("getString").invoke(comp)); } catch (Throwable ignored) {}
        return null;
    }

    public static void setScreen(Minecraft mc, Screen s) {
        init();
        try { if (setScreen != null) { setScreen.invoke(mc, s); return; } } catch (Throwable ignored) {}
        try { if (setScreenAndShow != null) setScreenAndShow.invoke(mc, s); } catch (Throwable ignored) {}
    }

    /** Aktueller Bildschirm (1.21: Minecraft.screen, 26.x: Gui.screen()). */
    public static Screen screen(Minecraft mc) {
        try { return (Screen) Minecraft.class.getField("screen").get(mc); } catch (Throwable ignored) {}
        try { Object gui = Minecraft.class.getField("gui").get(mc); return (Screen) gui.getClass().getMethod("screen").invoke(gui); } catch (Throwable ignored) {}
        return null;
    }

    /** GUI ausgeblendet (F1)? 1.21: options.hideGui, 26.x: gui.hud.isHidden(). */
    public static boolean hideGui(Minecraft mc) {
        try { return (boolean) mc.options.getClass().getField("hideGui").get(mc.options); } catch (Throwable ignored) {}
        try { Object gui = Minecraft.class.getField("gui").get(mc); Object hud = gui.getClass().getField("hud").get(gui); return (boolean) hud.getClass().getMethod("isHidden").invoke(hud); } catch (Throwable ignored) {}
        return false;
    }

    /** Tageszeit in Ticks (0..23999 nach % 24000). */
    public static long dayTime(net.minecraft.world.level.Level l) {
        init(); if (l == null) return 0;
        try { if (dayTime != null) return (long) dayTime.invoke(l); } catch (Throwable ignored) {}
        try { if (clockTime != null) return (long) clockTime.invoke(l); } catch (Throwable ignored) {}
        return 0;
    }
}
