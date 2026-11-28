package de.rift.mod.mixin;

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
            this.addRenderableWidget(Button.builder(Component.literal("⚔ PvP"), (b) -> { RiftPvp.apply(Minecraft.getInstance()); b.setMessage(Component.literal("⚔ PvP ✓")); }).bounds(8, this.height - 28, 64, 20).build());
        } catch (Throwable ignored) {}
    }
}
