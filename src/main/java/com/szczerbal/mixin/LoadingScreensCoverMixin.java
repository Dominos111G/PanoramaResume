package com.szczerbal.mixin;

import com.szczerbal.LoadingCoverRenderer;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.LevelLoadingScreen;
import net.minecraft.client.gui.screens.ProgressScreen;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({LevelLoadingScreen.class, ProgressScreen.class})
public class LoadingScreensCoverMixin {
    @Inject(method = "extractRenderState", at = @At("HEAD"), cancellable = true)
    private void replaceVanillaLoadingScreen(
            GuiGraphicsExtractor graphics,
            int mouseX,
            int mouseY,
            float partialTick,
            CallbackInfo ci
    ) {
        if (LoadingCoverRenderer.renderIfActive((Screen) (Object) this, graphics)) {
            ci.cancel();
        }
    }
}
