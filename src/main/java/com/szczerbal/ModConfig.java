package com.szczerbal;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import net.fabricmc.loader.api.FabricLoader;

public class ModConfig {
   private static final Gson GSON = (new GsonBuilder()).setPrettyPrinting().create();
   private static final File CONFIG_FILE = FabricLoader.getInstance().getConfigDir().resolve("last-world-panorama.json").toFile();
   public static boolean isLocked = false;

   public static void load() {
      if (!CONFIG_FILE.exists()) {
         save();
      } else {
         try {
            FileReader reader = new FileReader(CONFIG_FILE);

            try {
               ConfigData data = (ConfigData)GSON.fromJson(reader, ConfigData.class);
               if (data != null) {
                  isLocked = data.isLocked;
               }
            } catch (Throwable var4) {
               try {
                  reader.close();
               } catch (Throwable var3) {
                  var4.addSuppressed(var3);
               }

               throw var4;
            }

            reader.close();
         } catch (IOException e) {
            System.err.println("[PanRes] ConfigLoaderError: " + e.getMessage());
         }

      }
   }

   public static void save() {
      try {
         FileWriter writer = new FileWriter(CONFIG_FILE);

         try {
            ConfigData data = new ConfigData();
            data.isLocked = isLocked;
            GSON.toJson(data, writer);
         } catch (Throwable var4) {
            try {
               writer.close();
            } catch (Throwable var3) {
               var4.addSuppressed(var3);
            }

            throw var4;
         }

         writer.close();
      } catch (IOException e) {
         System.err.println("[PanRes] ConfigLoaderError: " + e.getMessage());
      }

   }

   private static class ConfigData {
      public boolean isLocked = false;
   }
}
