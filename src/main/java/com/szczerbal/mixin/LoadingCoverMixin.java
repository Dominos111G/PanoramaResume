package com.szczerbal.mixin;

import com.szczerbal.WorldPreloader;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Screen.class)
public class LoadingCoverMixin {
    @Unique
    private static final Identifier COVER_DIRT = Identifier.withDefaultNamespace("textures/block/dirt.png");

    @Inject(method = "extractRenderState", at = @At("TAIL"), require = 0)
    private void drawCover(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        com.szczerbal.FreeLook.update();
        float a = WorldPreloader.updateCover();
        if (a <= 0.0F) return;
        Screen self = (Screen) (Object) this;
        int tint = ARGB.color((int) (a * 255.0F), 96, 96, 96);
        graphics.blit(RenderPipelines.GUI_TEXTURED, COVER_DIRT, 0, 0, 0.0F, 0.0F, self.width, self.height, 64, 64, tint);
    }
}