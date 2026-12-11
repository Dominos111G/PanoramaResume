package com.szczerbal.mixin;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import com.szczerbal.BackgroundWorld;
import com.szczerbal.MainHandler;
import com.szczerbal.ModConfig;
import com.szczerbal.OverlayState;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.GenericMessageScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({Minecraft.class})
public class DisconnectFromWorld {

   @Inject(method = {"disconnectFromWorld"}, at = {@At("HEAD")}, cancellable = true)
   private void disconnectFromWorld(CallbackInfo ci) {
      Minecraft client = Minecraft.getInstance();

      // Rozłączenie wywołane przez nas (release) albo zamykanie zamrożonego świata
      if (BackgroundWorld.consumeBypass()) {
         return;
      }
      if (BackgroundWorld.isFrozen()) {
         BackgroundWorld.reset();
         return;
      }
      if (ModConfig.isLocked || client.player == null || client.level == null || !client.isLocalServer()) {
         return; // multiplayer i zablokowany tryb: zachowanie zwykłe
      }

      MainHandler.IsPanoramaLoaded = false;
      OverlayState.fadeIn();
      ci.cancel();
      client.setScreenAndShow(new GenericMessageScreen(Component.translatable("menu.savingLevel")));

      CameraType originalCamera = client.options.getCameraType();
      if (!originalCamera.isFirstPerson()) {
         client.options.setCameraType(CameraType.FIRST_PERSON);
      }
      if (client.player.isPassenger()) {
         client.player.stopRiding();
      }

      CompletableFuture.delayedExecutor(1L, TimeUnit.MILLISECONDS).execute(() -> client.execute(() -> {
         boolean ok = false;
         try {
            client.grabPanoramixScreenshot(MainHandler.getPanoramaFolder(""));
            ok = true;
         } catch (Exception e) {
            System.err.println("[PanRes] CaptureError: " + e.getMessage());
         } finally {
            client.options.setCameraType(originalCamera);
         }

         if (ok && client.level != null && client.player != null) {
            BackgroundWorld.freeze();
            client.setScreen(new TitleScreen());
         } else {
            // Zabezpieczenie: przy błędzie zwykłe rozłączenie z zapisem
            try {
               client.disconnectFromWorld(ClientLevel.DEFAULT_QUIT_MESSAGE);
            } catch (Exception e) {
               System.err.println("[PanRes] DisconnectError: " + e.getMessage());
            }
         }
      }));
   }
}