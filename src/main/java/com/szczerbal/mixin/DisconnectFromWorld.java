package com.szczerbal.mixin;

import com.szczerbal.BackgroundWorld;
import com.szczerbal.ModConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({Minecraft.class})
public class DisconnectFromWorld {

   @Inject(method = {"disconnectFromWorld"}, at = {@At("HEAD")}, cancellable = true)
   private void disconnectFromWorld(CallbackInfo ci) {
      Minecraft client = Minecraft.getInstance();

      if (BackgroundWorld.consumeBypass()) {
         return;
      }
      if (BackgroundWorld.isFrozen()) {
         BackgroundWorld.reset();
         return;
      }
      if (!ModConfig.backgroundWorldEnabled || ModConfig.isLocked || client.player == null || client.level == null || !client.isLocalServer()) {
         return;
      }

      ci.cancel();
      client.execute(() -> {
         if (client.level == null || client.player == null) return;
         if (client.player.isPassenger()) {
            client.player.stopRiding();
         }
         BackgroundWorld.freeze();
         client.setScreen(new TitleScreen());
      });
   }
}