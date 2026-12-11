package com.szczerbal.mixin;

import java.util.concurrent.CompletableFuture;
import com.szczerbal.MainHandler;
import com.szczerbal.OverlayState;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({JoinMultiplayerScreen.class})
public class ServersScreensInit {
   @Inject(
      method = {"init"},
      at = {@At("TAIL")}
   )
   private void onMultiplayerScreenInit(CallbackInfo ci) {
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
