package com.szczerbal.mixin;

import java.lang.reflect.Field;

import com.szczerbal.FreeLook;
import com.szczerbal.PanoramaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.Panorama;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Panorama.class)
public class PanoramaTrackMixin {
    @Unique private static boolean resolved = false;
    @Unique private static Field spinField = null;
    @Unique private static Field bobField = null;

    @Unique
    private static Field find(String name) {
        try {
            Field f = Panorama.class.getDeclaredField(name);
            if (f.getType() != float.class) return null;
            f.setAccessible(true);
            return f;
        } catch (Exception e) {
            return null;
        }
    }

    @Unique
    private static void resolve() {
        resolved = true;
        spinField = find("spin");
        bobField = find("bob");
        StringBuilder sb = new StringBuilder("[MEOW ] Panorama fields:");
        for (Field f : Panorama.class.getDeclaredFields()) {
            sb.append(' ').append(f.getType().getSimpleName()).append(' ').append(f.getName()).append(';');
        }
        System.out.println(sb);
        System.out.println("[MEOW ] spin=" + (spinField != null) + " bob=" + (bobField != null));
    }

    @Inject(method = "extractRenderState", at = @At("TAIL"), require = 0)
    private void trackRotation(GuiGraphicsExtractor graphics, int width, int height, boolean shouldSpin, CallbackInfo ci) {
        try {
            if (!resolved) resolve();
            Object self = this;
            if (spinField != null) {
                PanoramaTracker.spin = spinField.getFloat(self);
                PanoramaTracker.hasData = true;
            }
            if (bobField != null) {
                PanoramaTracker.bob = bobField.getFloat(self);
                PanoramaTracker.hasBob = true;
            }
        } catch (Exception e) {
            System.err.println("[MEOW ] PanoramaTrack error: " + e.getMessage());
        }
    }

    @Inject(method = "extractRenderState", at = @At("HEAD"), cancellable = true, require = 0)
    private void freeLookHead(GuiGraphicsExtractor graphics, int width, int height, boolean shouldSpin, CallbackInfo ci) {
        if (FreeLook.active) {
            FreeLook.update();
            ci.cancel();
        }
    }
}