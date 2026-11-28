package de.rift.mod.ui;

import java.lang.reflect.Method;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

/** PvP-Modus: stellt nur Minecraft-Optionen auf maximale Leistung (FPS hoch, V-Sync aus, Partikel/Wolken aus, moderate Sichtweite). Per Reflection, damit es ueber Versionen hinweg baut. */
public final class RiftPvp {
    private RiftPvp() {}

    private static final java.util.Map<String, String> PREV = new java.util.LinkedHashMap<>();
    private static java.nio.file.Path prevFile() { return Minecraft.getInstance().gameDirectory.toPath().resolve("config").resolve("rift-pvp-prev.txt"); }
    public static boolean active() { return java.nio.file.Files.exists(prevFile()); }
    private static boolean set(Object options, String name, Object value) {
        try {
            Method m = options.getClass().getMethod(name); Object opt = m.invoke(options);
            Method get = opt.getClass().getMethod("get"), set = null;
            for (Method x : opt.getClass().getMethods()) if (x.getName().equals("set") && x.getParameterCount() == 1) { set = x; break; }
            if (set == null) return false;
            Object v = value;
            if (value instanceof String s) { Object cur = get.invoke(opt); if (cur == null || !cur.getClass().isEnum()) return false; v = Enum.valueOf((Class<Enum>) cur.getClass(), s); }
            Object cur0 = get.invoke(opt); if (cur0 != null) PREV.putIfAbsent(name, (cur0 instanceof Enum<?> e0 ? "E:" + e0.name() : cur0 instanceof Boolean ? "B:" + cur0 : "I:" + cur0));
            set.invoke(opt, v); return true;
        } catch (Throwable t) { return false; }
    }

    public static void chat(Minecraft mc, Component c) {
        try { if (mc.player == null) return; mc.player.getClass().getMethod("displayClientMessage", Component.class, boolean.class).invoke(mc.player, c, false); return; } catch (Throwable ignored) {}
        try { Object gui = Minecraft.class.getField("gui").get(mc); Object hud = gui.getClass().getField("hud").get(gui); Object chat = hud.getClass().getMethod("getChat").invoke(hud); chat.getClass().getMethod("addMessage", Component.class).invoke(chat, c); } catch (Throwable ignored) {}
    }

    public static void apply(Minecraft mc) {
        Object o = mc.options; int ok = 0; PREV.clear();
        if (set(o, "framerateLimit", 260)) ok++;
        if (set(o, "enableVsync", Boolean.FALSE)) ok++;
        if (set(o, "particles", "MINIMAL")) ok++;
        if (set(o, "cloudStatus", "OFF")) ok++;
        if (set(o, "renderDistance", 10)) ok++;
        if (set(o, "entityShadows", Boolean.FALSE)) ok++;
        if (set(o, "biomeBlendRadius", 1)) ok++;
        if (set(o, "bobView", Boolean.FALSE)) ok++;
        try { StringBuilder sb = new StringBuilder(); for (var e : PREV.entrySet()) sb.append(e.getKey()).append('=').append(e.getValue()).append('\n'); java.nio.file.Files.createDirectories(prevFile().getParent()); java.nio.file.Files.writeString(prevFile(), sb.toString()); } catch (Throwable ignored) {}
        try { o.getClass().getMethod("save").invoke(o); } catch (Throwable ignored) {}
        chat(mc, Component.literal("§bRift §7PvP-Modus an: " + ok + " Einstellungen für maximale Leistung gesetzt."));
    }

    /** PvP-Modus aus: gespeicherte Original-Einstellungen zurücksetzen. */
    public static void revert(Minecraft mc) {
        Object o = mc.options; int ok = 0;
        try {
            for (String l : java.nio.file.Files.readAllLines(prevFile())) {
                int i = l.indexOf('='); if (i < 0 || l.length() < i + 3) continue; String n = l.substring(0, i), t = l.substring(i + 1, i + 2), v = l.substring(i + 3);
                Object val = t.equals("B") ? (Object) Boolean.valueOf(v) : t.equals("E") ? v : (Object) Integer.valueOf(v.trim());
                if (set(o, n, val)) ok++;
            }
            java.nio.file.Files.deleteIfExists(prevFile());
        } catch (Throwable ignored) {}
        PREV.clear();
        try { o.getClass().getMethod("save").invoke(o); } catch (Throwable ignored) {}
        chat(mc, Component.literal("§bRift §7PvP-Modus aus: " + ok + " Einstellungen zurückgesetzt."));
    }
}
