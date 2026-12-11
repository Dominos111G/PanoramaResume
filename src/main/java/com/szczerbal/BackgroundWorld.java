package com.szczerbal;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;

public final class BackgroundWorld {
    private static volatile boolean frozen = false;
    private static volatile boolean bypass = false;

    private BackgroundWorld() {}

    public static boolean isFrozen() { return frozen; }
    public static void freeze() { frozen = true; }
    public static void resume() { frozen = false; }
    public static void reset() { frozen = false; bypass = false; }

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
        try {
            mc.disconnectFromWorld(ClientLevel.DEFAULT_QUIT_MESSAGE);
        } catch (Exception e) {
            bypass = false;
            System.err.println("[PanRes] ReleaseError: " + e.getMessage());
        }
    }
}