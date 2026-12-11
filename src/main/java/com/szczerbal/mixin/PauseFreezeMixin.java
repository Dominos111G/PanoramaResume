package com.szczerbal.mixin;

import com.szczerbal.BackgroundWorld;
import net.minecraft.client.gui.screens.TitleScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(TitleScreen.class)
public class PauseFreezeMixin {
    @Inject(method = "isPauseScreen", at = @At("HEAD"), cancellable = true, require = 0)
    private void keepWorldPaused(CallbackInfoReturnable<Boolean> cir) {
        if (BackgroundWorld.isFrozen()) {
            cir.setReturnValue(true);
        }
    }
}