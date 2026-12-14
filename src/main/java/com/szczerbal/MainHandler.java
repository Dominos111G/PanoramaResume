package com.szczerbal;

import net.fabricmc.api.ClientModInitializer;

public class MainHandler implements ClientModInitializer {
   public static final String MOD_ID = "panorama-resume";

   public void onInitializeClient() {
      ModConfig.load();
      BackgroundWorld.reset();
   }
}