package com.szczerbal.mixin;

import java.util.Comparator;
import java.util.List;

import com.szczerbal.BackgroundWorld;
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

        if (BackgroundWorld.isFrozen() && mc.level != null && mc.player != null) {
            BackgroundWorld.resume();
            mc.setScreen(null);
            return;
        }

        try {
            mc.getLevelSource()
                    .loadLevelSummaries(mc.getLevelSource().findLevelCandidates())
                    .thenAccept(levels -> mc.execute(() -> {
                        levels.stream()
                                .filter(s -> !s.isDisabled())
                                .max(Comparator.comparingLong(LevelSummary::getLastPlayed))
                                .ifPresent(s -> mc.createWorldOpenFlows()
                                        .openWorld(s.getLevelId(), () -> mc.setScreen(new TitleScreen())));
                    }))
                    .exceptionally(e -> {
                        System.err.println("[PanRes] QuickPlayError: " + e.getMessage());
                        e.printStackTrace();
                        return null;
                    });
        } catch (Exception e) {
            System.err.println("[PanRes] QuickPlayError: " + e.getMessage());
            e.printStackTrace();
        }
    }

}