package com.szczerbal.mixin;

import com.szczerbal.LoadingCoverRenderer;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Screen.class)
public class LoadingCoverMixin {
    @Inject(method = "extractRenderState", at = @At("TAIL"), require = 0)
    private void drawCover(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        LoadingCoverRenderer.renderIfActive((Screen) (Object) this, graphics);
    }
}
