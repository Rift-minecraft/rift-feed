package de.rift.mod.ui;

import java.lang.reflect.Method;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

/** PvP-Modus: stellt nur Minecraft-Optionen auf maximale Leistung (FPS hoch, V-Sync aus, Partikel/Wolken aus, moderate Sichtweite). Per Reflection, damit es ueber Versionen hinweg baut. */
public final class RiftPvp {
    private RiftPvp() {}

    private static boolean set(Object options, String name, Object value) {
        try {
            Method m = options.getClass().getMethod(name); Object opt = m.invoke(options);
            Method get = opt.getClass().getMethod("get"), set = null;
            for (Method x : opt.getClass().getMethods()) if (x.getName().equals("set") && x.getParameterCount() == 1) { set = x; break; }
            if (set == null) return false;
            Object v = value;
            if (value instanceof String s) { Object cur = get.invoke(opt); if (cur == null || !cur.getClass().isEnum()) return false; v = Enum.valueOf((Class<Enum>) cur.getClass(), s); }
            set.invoke(opt, v); return true;
        } catch (Throwable t) { return false; }
    }

    private static void chat(Minecraft mc, Component c) {
        try { if (mc.player == null) return; mc.player.getClass().getMethod("displayClientMessage", Component.class, boolean.class).invoke(mc.player, c, false); return; } catch (Throwable ignored) {}
        try { Object gui = Minecraft.class.getField("gui").get(mc); Object hud = gui.getClass().getField("hud").get(gui); Object chat = hud.getClass().getMethod("getChat").invoke(hud); chat.getClass().getMethod("addMessage", Component.class).invoke(chat, c); } catch (Throwable ignored) {}
    }

    public static void apply(Minecraft mc) {
        Object o = mc.options; int ok = 0;
        if (set(o, "framerateLimit", 260)) ok++;
        if (set(o, "enableVsync", Boolean.FALSE)) ok++;
        if (set(o, "particles", "MINIMAL")) ok++;
        if (set(o, "cloudStatus", "OFF")) ok++;
        if (set(o, "renderDistance", 10)) ok++;
        if (set(o, "entityShadows", Boolean.FALSE)) ok++;
        if (set(o, "biomeBlendRadius", 1)) ok++;
        if (set(o, "bobView", Boolean.FALSE)) ok++;
        try { o.getClass().getMethod("save").invoke(o); } catch (Throwable ignored) {}
        chat(mc, Component.literal("§bRift §7PvP-Modus: " + ok + " Einstellungen für maximale Leistung gesetzt."));
    }
}
