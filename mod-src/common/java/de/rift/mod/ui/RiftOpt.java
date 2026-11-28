package de.rift.mod.ui;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.client.Minecraft;
import java.nio.file.Files;
import java.nio.file.Path;

/** Vom Launcher geschriebene Optionen: rift-opt.json {hotwire, cheatAllowed, cheatOn}. Der Cheat-Schalter im Pause-Menue setzt cheatOn (wirkt beim naechsten Start). */
public final class RiftOpt {
    private RiftOpt() {}
    private static Path file() { return Minecraft.getInstance().gameDirectory.toPath().resolve("rift-opt.json"); }
    private static JsonObject read() { try { return JsonParser.parseString(Files.readString(file())).getAsJsonObject(); } catch (Throwable t) { return new JsonObject(); } }
    public static boolean get(String k) { JsonObject o = read(); return o.has(k) && o.get(k).getAsBoolean(); }
    public static void set(String k, boolean v) { try { JsonObject o = read(); o.addProperty(k, v); Files.writeString(file(), o.toString()); } catch (Throwable ignored) {} }
}
