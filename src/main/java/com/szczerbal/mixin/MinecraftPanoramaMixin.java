package com.szczerbal.mixin;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.Window;
import java.io.File;
import com.szczerbal.MainHandler;
import com.szczerbal.OverlayState;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.Util;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;

@Mixin({Minecraft.class})
public abstract class MinecraftPanoramaMixin {
   @Shadow
   @Final
   public Window window;
   @Shadow
   @Final
   public GameRenderer gameRenderer;
   @Shadow
   public LocalPlayer player;

   @Shadow
   public abstract RenderTarget getMainRenderTarget();

   @Overwrite
   public Component grabPanoramixScreenshot(File folder) {
      int ow = this.window.getWidth();
      int oh = this.window.getHeight();
      RenderTarget renderScreen = this.getMainRenderTarget();
      float xRot = this.player.getXRot();
      float yRot = this.player.getYRot();
      float xRotO = this.player.xRotO;
      float yRotO = this.player.yRotO;
      this.gameRenderer.setRenderBlockOutline(false);
      Camera camera = this.gameRenderer.getMainCamera();

      MutableComponent index;
      try {
         camera.enablePanoramicMode();
         this.window.setWidth(4096);
         this.window.setHeight(4096);
         renderScreen.resize(4096, 4096);

         for (int i = 0; i < 6; ++i) {
            final int faceIndex = i;

            switch (i) {
               case 0:
                  this.player.setYRot(yRot);
                  this.player.setXRot(0.0F);
                  break;
               case 1:
                  this.player.setYRot((yRot + 90.0F) % 360.0F);
                  this.player.setXRot(0.0F);
                  break;
               case 2:
                  this.player.setYRot((yRot + 180.0F) % 360.0F);
                  this.player.setXRot(0.0F);
                  break;
               case 3:
                  this.player.setYRot((yRot - 90.0F) % 360.0F);
                  this.player.setXRot(0.0F);
                  break;
               case 4:
                  this.player.setYRot(yRot);
                  this.player.setXRot(-90.0F);
                  break;
               case 5:
               default:
                  this.player.setYRot(yRot);
                  this.player.setXRot(90.0F);
            }

            this.player.yRotO = this.player.getYRot();
            this.player.xRotO = this.player.getXRot();
            this.gameRenderer.update(DeltaTracker.ONE, false);
            this.gameRenderer.extract(DeltaTracker.ONE, true);
            this.gameRenderer.renderLevel(DeltaTracker.ONE);

            String fileName = "panorama_" + faceIndex + ".png";
            Screenshot.takeScreenshot(renderScreen,
                    (image) -> Util.ioPool().execute(() -> MainHandler.pushFace(faceIndex, image)));
            Screenshot.grab(folder, fileName, renderScreen, 4, (var0) -> {
            });
         }

         Component name = Component.literal(folder.getName()).withStyle(ChatFormatting.UNDERLINE).withStyle((s) -> s.withClickEvent(new ClickEvent.OpenFile(folder.getAbsoluteFile())));
         index = Component.translatable("screenshot.success", new Object[]{name});
         return index;
      } catch (Exception e) {
         OverlayState.fadeOut();
         index = Component.translatable("screenshot.failure", new Object[]{e.getMessage()});
      } finally {
         this.player.setXRot(xRot);
         this.player.setYRot(yRot);
         this.player.xRotO = xRotO;
         this.player.yRotO = yRotO;
         this.gameRenderer.setRenderBlockOutline(true);
         this.window.setWidth(ow);
         this.window.setHeight(oh);
         renderScreen.resize(ow, oh);
         camera.disablePanoramicMode();
      }

      return index;
   }
}
