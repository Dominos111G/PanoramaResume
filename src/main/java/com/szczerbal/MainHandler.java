package com.szczerbal;

import com.mojang.blaze3d.platform.NativeImage;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.Arrays;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.CubeMapTexture;
import net.minecraft.client.renderer.texture.TextureContents;
import net.minecraft.client.resources.metadata.texture.TextureMetadataSection;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;

public class MainHandler implements ClientModInitializer {
   public static final String MOD_ID = "panorama-resume";
   public static final Identifier PANORAMA_ID = Identifier.withDefaultNamespace("textures/gui/title/background/panorama");
   public static boolean IsPanoramaLoaded = false;
   private static final NativeImage[] FACES = new NativeImage[6];
   private static final int[] ORDER = new int[]{1, 3, 5, 4, 0, 2};
   private static int capturedCount = 0;

   public void onInitializeClient() {
      ModConfig.load();
      BackgroundWorld.reset();
   }

   public static File getPanoramaFolder(String subPath) {
      File folder = new File(Minecraft.getInstance().gameDirectory, "config/panorama-resume/" + subPath);
      if (!folder.exists()) {
         folder.mkdirs();
      }

      return folder;
   }

   public static void reapplyPanorama() {
      Minecraft.getInstance().execute(() -> {
         try {
            System.out.println("[PanRes] Reloading custom panorama after resource reload...");
            firstPanoramaInit();
         } catch (Exception e) {
            System.err.println("[PanRes] Failed to reapply panorama on resource reload:");
            e.printStackTrace();
         }

      });
   }

   public static synchronized void pushFace(int index, NativeImage original) {
      FACES[index] = original;
      ++capturedCount;
      if (capturedCount == 6) {
         Util.ioPool().execute(() -> applyFromRam());
         capturedCount = 0;
      }

   }

   private static void applyFromRam() {
      if (FACES[0] != null) {
         int width = FACES[0].getWidth();
         int height = FACES[0].getHeight();
         NativeImage stackedImage = new NativeImage(width, height * 6, false);

         for(int i = 0; i < 6; ++i) {
            NativeImage part = FACES[ORDER[i]];
            if (part != null) {
               part.copyRect(stackedImage, 0, 0, 0, i * height, width, height, false, true);
               part.close();
            }
         }

         Arrays.fill(FACES, (Object)null);
         Minecraft.getInstance().execute(() -> uploadToGpu(stackedImage, "RAM"));
      }
   }

   public static void firstPanoramaInit() throws IOException {
      File folder = getPanoramaFolder("screenshots");
      File firstFile = new File(folder, "panorama_0.png");

      if (!firstFile.exists()) {
         System.out.println("[PanRes] ConfigZero. VanillaPanorama.");
         IsPanoramaLoaded = true;
         return;
      }

      int width;
      int height;
      try (FileInputStream fis = new FileInputStream(firstFile)) {
         try (NativeImage first = NativeImage.read(fis)) {
            width = first.getWidth();
            height = first.getHeight();
         }
      }

      NativeImage stackedImage = new NativeImage(width, height * 6, false);

      for (int i = 0; i < 6; ++i) {
         int faceIndex = ORDER[i];
         File faceFile = new File(folder, "panorama_" + faceIndex + ".png");

         if (!faceFile.exists()) {
            stackedImage.close();
            throw new IOException("[PanRes] FaceMissing " + faceFile.getName());
         }

         try (FileInputStream fis = new FileInputStream(faceFile);
              NativeImage part = NativeImage.read(fis)) {
            part.copyRect(stackedImage, 0, 0, 0, i * height, width, height, false, true);
         }
      }

      uploadToGpu(stackedImage, "Disk");
   }

   private static void uploadToGpu(NativeImage stackedImage, String source) {
      TextureContents contents = new TextureContents(stackedImage, (TextureMetadataSection)null);

      try {
         CustomPanoramaTexture newTexture = new CustomPanoramaTexture(PANORAMA_ID);
         newTexture.uploadCustomContents(contents);
         Minecraft.getInstance().getTextureManager().register(PANORAMA_ID, newTexture);
      } catch (Exception e) {
         System.err.println("[PanRes] TextureLoadingError " + source + ":");
         e.printStackTrace();
      } finally {
         IsPanoramaLoaded = true;

         try {
            contents.close();
         } catch (Exception var11) {
         }

      }

   }

   private static class CustomPanoramaTexture extends CubeMapTexture {
      public CustomPanoramaTexture(Identifier id) {
         super(id);
      }

      public void uploadCustomContents(TextureContents contents) {
         if (contents != null && contents.image() != null) {
            this.doLoad(contents.image());
         }

      }
   }
}
