package com.szczerbal.mixin;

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
   private static boolean started = false;

   @Inject(method = {"init"}, at = {@At("TAIL")})
   private void onTitleScreenInit(CallbackInfo ci) {
      if (!started) {
         started = true;
         WorldPreloader.onFirstTitleScreen();
      }
   }
}