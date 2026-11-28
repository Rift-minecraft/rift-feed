package de.rift.mod.ui;

import com.mojang.blaze3d.platform.InputConstants;
import de.rift.mod.RiftLog;
import net.minecraft.client.Minecraft;
import de.rift.mod.Compat;

/** Tasten-Abfrage ohne Fabric-API: Menü (Rechts-Shift) und Marker (Mausrad-Klick). */
public final class RiftInput {
    private static boolean menuDown, markDown, emoteDown, coordDown, wasDead, momDown, lmb, rmb;
    private static final java.util.ArrayDeque<Long> CL = new java.util.ArrayDeque<>(), CR = new java.util.ArrayDeque<>();
    public static int cpsL() { return cps(CL); } public static int cpsR() { return cps(CR); }
    private static synchronized int cps(java.util.ArrayDeque<Long> q) { long n = System.currentTimeMillis(); while (!q.isEmpty() && n - q.peekFirst() > 1000) q.pollFirst(); return q.size(); }
    private static long lastSave;
    private RiftInput() {}

    public static void tick(Minecraft mc) {
        if (mc.level == null || mc.player == null) return;
        RiftConfig c = RiftConfig.get();
        boolean m = Compat.keyDown(c.menuKey);
        if (m && !menuDown && mc.screen == null) Compat.setScreen(mc, new RiftMenuScreen());
        menuDown = m;
        boolean k = false;
        if (c.markerMouse >= 0) k = Compat.mouseDown(c.markerMouse);
        if (c.markerKey > 0) k |= Compat.keyDown(c.markerKey);
        if (k && !markDown && mc.screen == null && RiftMarkers.nearestOwn(mc, 10) != null && !Compat.keyDown(Compat.KEY_LEFT_CONTROL)) Compat.setScreen(mc, new RiftMarkerEdit(RiftMarkers.nearestOwn(mc, 10)));
        else if (k && !markDown && mc.screen == null) RiftMarkers.place(mc, Compat.keyDown(Compat.KEY_LEFT_CONTROL));
        markDown = k;
        boolean l = Compat.mouseDown(0), rr = Compat.mouseDown(1);
        if (l && !lmb) CL.addLast(System.currentTimeMillis()); if (rr && !rmb) CR.addLast(System.currentTimeMillis()); lmb = l; rmb = rr;
        boolean mo = c.momentKey > 0 && Compat.keyDown(c.momentKey);
        if (mo && !momDown && mc.screen == null) {
            try {
                String d = String.valueOf(mc.level.dimension()); int s = d.lastIndexOf(':'), q = d.indexOf(']'); d = s >= 0 && q > s ? d.substring(s + 1, q) : "?";
                String line = "{\"t\":" + System.currentTimeMillis() + ",\"x\":" + mc.player.getBlockX() + ",\"y\":" + mc.player.getBlockY() + ",\"z\":" + mc.player.getBlockZ() + ",\"dim\":\"" + d + "\"}\n";
                java.nio.file.Files.writeString(mc.gameDirectory.toPath().resolve("rift-moments"), line, java.nio.file.StandardOpenOption.CREATE, java.nio.file.StandardOpenOption.APPEND);
                RiftPvp.chat(mc, net.minecraft.network.chat.Component.literal("\u00a7bRift: \u00a7fMoment markiert (im Launcher unter Momente)"));
            } catch (Throwable t) { RiftLog.err("Moment: " + t); }
        }
        momDown = mo;
        boolean e = Compat.keyDown(c.emoteKey);
        if (e && !emoteDown && mc.screen == null) Compat.setScreen(mc, new RiftEmoteWheel());
        emoteDown = e;
        boolean co = c.coordKey > 0 && Compat.keyDown(c.coordKey);
        if (co && !coordDown && mc.screen == null) {   // H: Position in den Chat (Dimension + Koordinaten)
            String d = String.valueOf(mc.level.dimension()); int s = d.lastIndexOf(':'), q = d.indexOf(']'); d = s >= 0 && q > s ? d.substring(s + 1, q) : "?";
            String msg = "Meine Position: " + mc.player.getBlockX() + " " + mc.player.getBlockY() + " " + mc.player.getBlockZ() + " (" + d + ")";
            try { mc.player.connection.sendChat(msg); } catch (Throwable t) { RiftLog.err("Koordinaten: " + t); }
        }
        coordDown = co;
        boolean dead = mc.player.getHealth() <= 0f;   // Statistik: Tode zaehlen (steigende Flanke)
        if (dead && !wasDead) RiftStats.deaths++;
        wasDead = dead;
        if (System.currentTimeMillis() - lastSave > 60000) { lastSave = System.currentTimeMillis(); RiftStats.save(); }
    }
}
