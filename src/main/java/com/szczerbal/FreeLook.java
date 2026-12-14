package com.szczerbal;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;

public final class FreeLook {
    // Automatyczny obrót, gdy free look jest wyłączony
    private static final float AUTO_YAW_SPEED = 3.0F;        // stopnie/s (ujemna wartość = w drugą stronę)
    private static final float AUTO_PITCH = 5.0F;            // lekko w dół
    private static final float AUTO_PITCH_BOB = 3.0F;        // amplituda kołysania góra-dół
    private static final float AUTO_PITCH_BOB_SPEED = 0.35F; // radiany na sekundę

    // Free look (myszka przy brzegach)
    private static final float EDGE_X = 0.18F;
    private static final float EDGE_Y = 0.12F;
    private static final float MAX_SPEED = 45.0F;

    public static volatile boolean active = false;
    private static long lastNs = 0L;
    private static float autoTime = 0.0F;

    private FreeLook() {}

    public static void begin() {
        active = false;
        lastNs = 0L;
        autoTime = 0.0F;
    }

    public static void stop() {
        active = false;
        lastNs = 0L;
    }

    public static void toggle() {
        if (!BackgroundWorld.isFrozen()) return;
        active = !active;
        lastNs = 0L;
    }

    /** Wołane co klatkę (z ekranu) i co tick; liczy czas rzeczywisty, więc podwójne wywołanie nie przyspiesza obrotu. */
    public static void update() {
        if (!BackgroundWorld.isFrozen()) return;
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer p = mc.player;
        if (p == null || mc.screen == null) return;

        long now = System.nanoTime();
        if (lastNs == 0L) {
            lastNs = now;
            return;
        }
        float dt = Math.min((now - lastNs) / 1.0e9F, 0.1F);
        lastNs = now;

        if (active) {
            freeLook(mc, p, dt);
        } else {
            autoSpin(p, dt);
        }
    }

    private static void autoSpin(LocalPlayer p, float dt) {
        autoTime += dt;
        float yaw = Mth.wrapDegrees(p.getYRot() + AUTO_YAW_SPEED * dt);
        float target = AUTO_PITCH + Mth.sin(autoTime * AUTO_PITCH_BOB_SPEED) * AUTO_PITCH_BOB;
        float pitch = p.getXRot() + (target - p.getXRot()) * Math.min(1.0F, dt * 1.5F);
        apply(p, yaw, pitch);
    }

    private static void freeLook(Minecraft mc, LocalPlayer p, float dt) {
        double w = mc.getWindow().getScreenWidth();
        double h = mc.getWindow().getScreenHeight();
        double mx = mc.mouseHandler.xpos();
        double my = mc.mouseHandler.ypos();
        if (mx < 0 || my < 0 || mx > w || my > h) return;

        float yawDir = edge((float) (mx / w), EDGE_X);
        float pitchDir = edge((float) (my / h), EDGE_Y);

        float yaw = Mth.wrapDegrees(p.getYRot() + yawDir * MAX_SPEED * dt);
        float pitch = p.getXRot() + pitchDir * MAX_SPEED * dt;
        apply(p, yaw, pitch);
    }

    private static void apply(LocalPlayer p, float yaw, float pitch) {
        pitch = Mth.clamp(pitch, -90.0F, 90.0F);
        p.setYRot(yaw);
        p.setXRot(pitch);
        p.yRotO = yaw;   // ta sama wartość = brak interpolacji, więc obrót jest płynny także w pauzie
        p.xRotO = pitch;
    }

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