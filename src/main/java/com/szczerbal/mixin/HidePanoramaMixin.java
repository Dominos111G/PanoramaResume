package com.szczerbal.mixin;

import com.szczerbal.BackgroundWorld;
import com.szczerbal.FreeLook;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.Panorama;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Panorama.class)
public class HidePanoramaMixin {
    @Inject(method = "extractRenderState", at = @At("HEAD"), cancellable = true, require = 0)
    private void hideWhenWorldIsLive(GuiGraphicsExtractor graphics, int width, int height, boolean shouldSpin, CallbackInfo ci) {
        if (BackgroundWorld.isFrozen()) {
            FreeLook.update(); // obrót kamery co klatkę
            ci.cancel();       // nie rysuj panoramy, widać żywy świat
        }
    }
}