package com.szczerbal;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;

public final class PanoramaTracker {
    // Przełączniki: jeśli kierunek wyjdzie odwrotnie, zmień znak
    public static final boolean MATCH_YAW = true;
    public static final boolean MATCH_PITCH = true;
    public static final float YAW_SIGN = 1.0F;
    public static final float PITCH_SIGN = 1.0F;

    public static volatile float spin = 0.0F;
    public static volatile boolean hasBob = false;
    public static volatile float bob = 0.0F;
    public static volatile boolean hasData = false;

    /** Kierunek patrzenia gracza w chwili zrobienia panoramy (twarz panorama_0). */
    public static volatile float capturedYaw = 0.0F;

    private PanoramaTracker() {}

    public static float currentYaw() {
        return Mth.wrapDegrees(capturedYaw + YAW_SIGN * spin);
    }

    public static float currentPitch() {
        float panoramaPitch = Mth.sin(bob) * 5.0F + 25.0F;
        return Mth.clamp(PITCH_SIGN * panoramaPitch, -90.0F, 90.0F);
    }

    public static void applyTo(LocalPlayer player) {
        if (player == null || !hasData) return;
        float yaw = MATCH_YAW ? currentYaw() : player.getYRot();
        float pitch = (MATCH_PITCH && hasBob) ? currentPitch() : player.getXRot();
        player.setYRot(yaw);
        player.setXRot(pitch);
        player.yRotO = yaw;   // bez tego kamera "przeskoczy" interpolacją
        player.xRotO = pitch;
    }
}