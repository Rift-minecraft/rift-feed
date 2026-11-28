package de.rift.mod.mixin;

import de.rift.mod.Compat;
import de.rift.mod.ui.RiftOpt;
import de.rift.mod.ui.RiftPvp;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Pause-Menue: Schwert-Knopf "PvP" unten links. */
@Mixin(PauseScreen.class)
public abstract class PauseScreenMixin extends Screen {
    protected PauseScreenMixin(Component t) { super(t); }

    @Inject(method = "init", at = @At("TAIL"))
    private void rift$pvp(CallbackInfo ci) {
        try {
            final Minecraft mc = Minecraft.getInstance(); int y = this.height - 28;
            this.addRenderableWidget(Button.builder(Component.literal("\u2694 PvP " + (RiftPvp.active() ? "an" : "aus")), (b) -> {
                if (RiftPvp.active()) RiftPvp.revert(mc); else RiftPvp.apply(mc);
                b.setMessage(Component.literal("\u2694 PvP " + (RiftPvp.active() ? "an" : "aus")));
            }).bounds(8, y, 90, 20).build());
            if (RiftOpt.get("cheatAllowed")) {
                y -= 24;
                this.addRenderableWidget(Button.builder(Component.literal("Cheat: " + (RiftOpt.get("cheatOn") ? "an" : "aus")), (b) -> {
                    boolean on = !RiftOpt.get("cheatOn"); RiftOpt.set("cheatOn", on);
                    b.setMessage(Component.literal("Cheat: " + (on ? "an" : "aus")));
                    RiftPvp.chat(mc, Component.literal("\u00a7bRift: \u00a7fCheat-Modus " + (on ? "an" : "aus") + " \u2013 gilt nach dem n\u00e4chsten Start des Spiels."));
                }).bounds(8, y, 90, 20).build());
            }
            if (RiftOpt.get("hotwire")) {
                y -= 24;
                this.addRenderableWidget(Button.builder(Component.literal("Hotwire"), (b) -> {
                    try { Compat.setScreen(mc, null); mc.player.connection.sendCommand("hotwire"); } catch (Throwable t) { RiftPvp.chat(mc, Component.literal("\u00a7bRift: \u00a7fHotwire mit Taste H \u00f6ffnen.")); }
                }).bounds(8, y, 90, 20).build());
            }
        } catch (Throwable ignored) {}
    }
}
