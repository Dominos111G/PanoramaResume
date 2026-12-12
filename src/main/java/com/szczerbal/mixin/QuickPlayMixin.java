package com.szczerbal.mixin;

import java.util.Comparator;
import java.util.List;

import com.szczerbal.BackgroundWorld;
import com.szczerbal.PanoramaTracker;
import com.szczerbal.WorldPreloader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.storage.LevelSummary;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TitleScreen.class)
public abstract class QuickPlayMixin extends Screen {
    protected QuickPlayMixin(Component title) {
        super(title);
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void addQuickPlayButton(CallbackInfo ci) {
        AbstractWidget singleplayer = null;
        Component spText = Component.translatable("menu.singleplayer");

        for (var listener : this.children()) {
            if (listener instanceof AbstractWidget widget && widget.getMessage().equals(spText)) {
                singleplayer = widget;
                break;
            }
        }

        if (singleplayer == null) {
            return;
        }

        int x = singleplayer.getX();
        int y = singleplayer.getY() - 24;
        int width = singleplayer.getWidth();

        Button quickPlay = Button.builder(Component.literal("Quick Play"), btn -> openLastWorld())
                .bounds(x, y, width, 20)
                .tooltip(Tooltip.create(Component.literal("Loads the most recent save (the one containing the panorama)")))
                .build();

        this.addRenderableWidget(quickPlay);
    }

    private static void openLastWorld() {
        Minecraft mc = Minecraft.getInstance();

        // Świat jeszcze się ładuje w tle: nic nie rób, ekran ładowania i tak jest widoczny
        if (WorldPreloader.isLoading()) {
            return;
        }

        // Świat już żyje w tle: tylko zamknij menu
        if (BackgroundWorld.isFrozen() && mc.level != null && mc.player != null) {
            BackgroundWorld.resume();
            PanoramaTracker.applyTo(mc.player);
            mc.setScreen(null);
            return;
        }

        // Awaryjnie: zwykłe wczytanie ostatniego świata
        WorldPreloader.openLastWorld(mc, () -> {}, () -> mc.setScreen(new TitleScreen()));
    }
}