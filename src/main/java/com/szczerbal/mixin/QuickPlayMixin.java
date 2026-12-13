package com.szczerbal.mixin;

import com.szczerbal.BackgroundWorld;
import com.szczerbal.FreeLook;
import com.szczerbal.PanoramaTracker;
import com.szczerbal.WorldPreloader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.SpriteIconButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TitleScreen.class)
public abstract class QuickPlayMixin extends Screen {
    @Unique private static final Identifier EYE_OFF = Identifier.fromNamespaceAndPath("panorama-resume", "eye_off");
    @Unique private static final Identifier EYE_ON = Identifier.fromNamespaceAndPath("panorama-resume", "eye_on");
    @Unique private static final int ICON_SIZE = 16; // rozmiar Twoich PNG
    @Unique private AbstractWidget lookOff;
    @Unique private AbstractWidget lookOn;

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
        boolean showLook = BackgroundWorld.isFrozen(); // Look tylko gdy świat czeka w tle
        int quickWidth = showLook ? width - 24 : width;

        Button quickPlay = Button.builder(Component.literal("Quick Play"), btn -> openLastWorld())
                .bounds(x, y, quickWidth, 20)
                .tooltip(Tooltip.create(Component.literal("Loads the most recent save (the one containing the panorama)")))
                .build();
        this.addRenderableWidget(quickPlay);

        if (showLook) {
            int lookX = x + width - 20;

            lookOff = SpriteIconButton.builder(Component.literal("Look"), btn -> toggleLook(), true)
                    .width(20)
                    .sprite(EYE_OFF, ICON_SIZE, ICON_SIZE)
                    .build();
            lookOff.setPosition(lookX, y);
            lookOff.setTooltip(Tooltip.create(Component.literal("Free look: move the mouse to the screen edges")));

            lookOn = SpriteIconButton.builder(Component.literal("Look"), btn -> toggleLook(), true)
                    .width(20)
                    .sprite(EYE_ON, ICON_SIZE, ICON_SIZE)
                    .build();
            lookOn.setPosition(lookX, y);
            lookOn.setTooltip(Tooltip.create(Component.literal("Free look: on (click to turn off)")));

            this.addRenderableWidget(lookOff);
            this.addRenderableWidget(lookOn);
            updateLookIcons();
        }
    }

    @Unique
    private void toggleLook() {
        FreeLook.toggle();
        updateLookIcons();
    }

    @Unique
    private void updateLookIcons() {
        if (lookOff != null) lookOff.visible = !FreeLook.active;
        if (lookOn != null) lookOn.visible = FreeLook.active;
    }

    private static void openLastWorld() {
        Minecraft mc = Minecraft.getInstance();

        if (WorldPreloader.isLoading()) {
            return;
        }

        if (BackgroundWorld.isFrozen() && mc.level != null && mc.player != null) {
            boolean keepLook = FreeLook.used;
            BackgroundWorld.resume();
            if (!keepLook) {
                PanoramaTracker.applyTo(mc.player);
            }
            mc.setScreen(null);
            return;
        }

        WorldPreloader.openLastWorld(mc, () -> {}, () -> mc.setScreen(new TitleScreen()));
    }
}