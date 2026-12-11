package com.szczerbal.mixin;

import com.szczerbal.OverlayState;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.Panorama;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({Panorama.class})
public class DefaultOverlayMixin {
   @Unique
   private static final Identifier DIRT_TEXTURE = Identifier.withDefaultNamespace("textures/block/dirt.png");

   @Inject(
      method = {"extractRenderState"},
      at = {@At("HEAD")}
   )
   private void renderControllableDirt(GuiGraphicsExtractor graphics, int width, int height, boolean shouldSpin, CallbackInfo ci) {
      if (OverlayState.isFadingIn) {
         ++OverlayState.currentAlpha;
         if (OverlayState.currentAlpha >= 1.0F) {
            OverlayState.currentAlpha = 1.0F;
            OverlayState.isFadingIn = false;
         }
      } else if (OverlayState.isFadingOut) {
         OverlayState.currentAlpha -= OverlayState.activeFadeSpeed;
         if (OverlayState.currentAlpha <= 0.0F) {
            OverlayState.currentAlpha = 0.0F;
            OverlayState.isFadingOut = false;
         }
      }

      if (!(OverlayState.currentAlpha <= 0.0F)) {
         int alphaByte = (int)(OverlayState.currentAlpha * 255.0F);
         int darkBrightness = 96;
         int tintColor = ARGB.color(alphaByte, darkBrightness, darkBrightness, darkBrightness);
         int tileSize = 64;
         graphics.blit(RenderPipelines.GUI_TEXTURED, DIRT_TEXTURE, 0, 0, 0.0F, 0.0F, width, height, tileSize, tileSize, tintColor);
      }
   }
}
