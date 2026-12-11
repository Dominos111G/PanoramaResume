package com.szczerbal;

public class OverlayState {
   public static float currentAlpha = 0.0F;
   public static boolean isFadingIn = false;
   public static boolean isFadingOut = false;
   public static final float INSTANT_SPEED = 1.0F;
   public static final float SLOW_SPEED = 0.02F;
   public static float activeFadeSpeed = 1.0F;

   public static void fadeIn() {
      isFadingIn = true;
      isFadingOut = false;
   }

   public static void fadeOut() {
      activeFadeSpeed = 1.0F;
      isFadingOut = true;
      isFadingIn = false;
   }

   public static void fadeOutSlowly() {
      activeFadeSpeed = 0.02F;
      isFadingOut = true;
      isFadingIn = false;
   }
}
