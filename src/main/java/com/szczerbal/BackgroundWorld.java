package com.szczerbal;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;

public final class BackgroundWorld {
    private static volatile boolean frozen = false;
    private static volatile boolean bypass = false;
    private static boolean hudChanged = false;
    private static boolean previousHideGui = false;

    private BackgroundWorld() {}

    public static boolean isFrozen() { return frozen; }

    public static void freeze() {
        frozen = true;
        setHudHidden(true);
    }

    public static void resume() {
        frozen = false;
        FreeLook.stop();
        setHudHidden(false);
    }

    public static void reset() {
        frozen = false;
        bypass = false;
        FreeLook.stop();
        setHudHidden(false);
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
        try {
            mc.disconnectFromWorld(ClientLevel.DEFAULT_QUIT_MESSAGE);
        } catch (Exception e) {
            bypass = false;
            System.err.println("[MEOW ] ReleaseError: " + e.getMessage());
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
            System.err.println("[MEOW ] HudError: " + t.getMessage());
        }
    }
}