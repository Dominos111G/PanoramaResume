package com.szczerbal.mixin;

import java.util.function.BooleanSupplier;
import com.szczerbal.BackgroundWorld;
import net.minecraft.server.MinecraftServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MinecraftServer.class)
public abstract class FreezeServerMixin {
    @Inject(method = "tickServer", at = @At("HEAD"), cancellable = true)
    private void freezeWhenInBackground(BooleanSupplier hasTimeLeft, CallbackInfo ci) {
        if (BackgroundWorld.isFrozen()) {
            ci.cancel();
        }
    }
}