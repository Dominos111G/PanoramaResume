package com.szczerbal.mixin;

import com.szczerbal.WorldPreloader;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public class PreloadTickMixin {
    @Inject(method = "tick", at = @At("TAIL"))
    private void preloadTick(CallbackInfo ci) {
        com.szczerbal.FreeLook.update();
        try {
            WorldPreloader.tick();
        } catch (Exception e) {
            WorldPreloader.cancel();
            System.err.println("[MEOW ] PreloadTickError: " + e.getMessage());
        }
    }
}