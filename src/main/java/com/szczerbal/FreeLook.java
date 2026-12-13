package com.szczerbal;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;

public final class FreeLook {
    private static final float EDGE_X = 0.18F;     // pas przy bocznym brzegu (18% szerokości)
    private static final float EDGE_Y = 0.12F;     // pas przy górze i dole (12% wysokości)
    private static final float MAX_SPEED = 45.0F;  // stopnie na sekundę przy samym brzegu

    public static volatile boolean active = false;
    public static volatile boolean used = false;
    private static long lastNs = 0L;

    private FreeLook() {}

    public static void toggle() {
        Minecraft mc = Minecraft.getInstance();
        if (!BackgroundWorld.isFrozen() || mc.player == null) return;
        active = !active;
        if (active) {
            PanoramaTracker.applyTo(mc.player);
            used = true;
            lastNs = System.nanoTime();
        }
    }

    public static void stop() {
        active = false;
        used = false;
    }

    public static void update() {
        if (!active) return;
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer p = mc.player;
        if (p == null) return;

        long now = System.nanoTime();
        float dt = Math.min((now - lastNs) / 1.0e9F, 0.1F);
        lastNs = now;

        double w = mc.getWindow().getScreenWidth();
        double h = mc.getWindow().getScreenHeight();
        double mx = mc.mouseHandler.xpos();
        double my = mc.mouseHandler.ypos();
        if (mx < 0 || my < 0 || mx > w || my > h) return;

        float yawDir = edge((float) (mx / w), EDGE_X);
        float pitchDir = edge((float) (my / h), EDGE_Y);

        float yaw = p.getYRot() + yawDir * MAX_SPEED * dt;
        float pitch = Mth.clamp(p.getXRot() + pitchDir * MAX_SPEED * dt, -90.0F, 90.0F);
        p.setYRot(yaw);
        p.setXRot(pitch);
        p.yRotO = yaw;
        p.xRotO = pitch;
    }

    /** Zwraca -1..1; kwadrat daje łagodny start i dokładniejszą kontrolę przy krawędzi pasa. */
    private static float edge(float n, float zone) {
        if (n < zone) {
            float t = (zone - n) / zone;
            return -(t * t);
        }
        if (n > 1.0F - zone) {
            float t = (n - (1.0F - zone)) / zone;
            return t * t;
        }
        return 0.0F;
    }
}