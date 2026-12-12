package com.szczerbal.mixin;

import java.io.IOException;
import java.util.concurrent.CompletableFuture;
import com.szczerbal.MainHandler;
import com.szczerbal.OverlayState;
import com.szczerbal.WorldPreloader;
import net.minecraft.client.gui.screens.TitleScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({TitleScreen.class})
public class FirstTitleScreenInit {
   @Unique
   private static boolean panoramaLoadedOnStart = false;

   @Inject(
      method = {"init"},
      at = {@At("TAIL")}
   )
   private void onTitleScreenInit(CallbackInfo ci) throws IOException {
      if (!panoramaLoadedOnStart) {
         panoramaLoadedOnStart = true;

         try {
            MainHandler.firstPanoramaInit();
         } catch (IOException e) {
            e.printStackTrace();
         }

         WorldPreloader.onFirstTitleScreen();
      }

      if (MainHandler.IsPanoramaLoaded) {
         OverlayState.fadeOut();
      } else {
         OverlayState.currentAlpha = 1.0F;
         OverlayState.isFadingOut = false;
         CompletableFuture.runAsync(() -> {
            while(!MainHandler.IsPanoramaLoaded) {
               try {
                  Thread.sleep(50L);
               } catch (InterruptedException var1) {
               }
            }

            OverlayState.fadeOutSlowly();
         });
      }

   }
}
