package com.szczerbal;

import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;

public final class BackgroundWorld {
    private static volatile boolean frozen = false;
    private static volatile boolean bypass = false;
    private static boolean hudChanged = false;
    private static boolean previousHideGui = false;
    private static boolean cameraChanged = false;
    private static CameraType previousCamera = null;

    private BackgroundWorld() {}

    public static boolean isFrozen() { return frozen; }

    public static void freeze() {
        frozen = true;
        FreeLook.begin();
        setHudHidden(true);
        forceFirstPerson(true);
    }

    public static void resume() {
        frozen = false;
        FreeLook.stop();
        setHudHidden(false);
        forceFirstPerson(false);
    }

    public static void reset() {
        frozen = false;
        bypass = false;
        FreeLook.stop();
        setHudHidden(false);
        forceFirstPerson(false);
    }

    public static boolean consumeBypass() {
        boolean b = bypass;
        bypass = false;
        return b;
    }

    public static void release() {
        if (!frozen) return;
        Minecraft mc = Minecraft.getInstance();
        frozen = false;
        bypass = true;
        FreeLook.stop();
        setHudHidden(false);
        forceFirstPerson(false);
        try {
            mc.disconnectFromWorld(ClientLevel.DEFAULT_QUIT_MESSAGE);
        } catch (Exception e) {
            bypass = false;
            System.err.println("[PanRes] ReleaseError: " + e.getMessage());
        }
    }

    private static void setHudHidden(boolean hide) {
        try {
            Minecraft mc = Minecraft.getInstance();
            if (mc == null || mc.options == null) return;
            if (hide) {
                if (!hudChanged) {
                    previousHideGui = mc.options.hideGui;
                    hudChanged = true;
                }
                mc.options.hideGui = true;
            } else if (hudChanged) {
                mc.options.hideGui = previousHideGui;
                hudChanged = false;
            }
        } catch (Throwable t) {
            System.err.println("[PanRes] HudError: " + t.getMessage());
        }
    }

    private static void forceFirstPerson(boolean force) {
        try {
            Minecraft mc = Minecraft.getInstance();
            if (mc == null || mc.options == null) return;
            if (force) {
                CameraType current = mc.options.getCameraType();
                if (!cameraChanged && !current.isFirstPerson()) {
                    previousCamera = current;
                    cameraChanged = true;
                    mc.options.setCameraType(CameraType.FIRST_PERSON);
                }
            } else if (cameraChanged) {
                mc.options.setCameraType(previousCamera);
                cameraChanged = false;
            }
        } catch (Throwable t) {
            System.err.println("[PanRes] CameraError: " + t.getMessage());
        }
    }
}