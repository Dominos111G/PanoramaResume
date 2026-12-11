package com.szczerbal.mixin;

import com.szczerbal.BackgroundWorld;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SelectWorldScreen.class)
public class SelectWorldGuardMixin {
    @Inject(method = "init", at = @At("HEAD"), cancellable = true)
    private void releaseBeforeWorldList(CallbackInfo ci) {
        if (!BackgroundWorld.isFrozen()) return;
        ci.cancel();
        Minecraft mc = Minecraft.getInstance();
        mc.execute(() -> {
            BackgroundWorld.release();
            mc.setScreen(new SelectWorldScreen(new TitleScreen()));
        });
    }
}