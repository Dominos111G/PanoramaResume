package com.szczerbal.mixin;

import com.szczerbal.BackgroundWorld;
import com.szczerbal.FreeLook;
import com.szczerbal.ModConfig;
import com.szczerbal.ModSettingsScreen;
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
    @Unique private static final Identifier GEAR = Identifier.fromNamespaceAndPath("panorama-resume", "gear");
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
        int eyeWidth = showLook ? 20 : 0;
        int gearWidth = 20;
        int gap = 2;
        int quickWidth = width - eyeWidth - gearWidth - gap * (showLook ? 2 : 1);

        Button settings = SpriteIconButton.builder(
                        Component.translatable("panorama-resume.settings"),
                        btn -> openSettings(),
                        true
                )
                .width(20)
                .sprite(GEAR, ICON_SIZE, ICON_SIZE)
                .build();
        this.addRenderableWidget(settings);
        settings.setPosition(x, y);
        settings.setTooltip(Tooltip.create(Component.translatable("panorama-resume.settings.tooltip")));

        int quickPlayX = x + gearWidth + gap;
        Button quickPlay = Button.builder(
                        Component.translatable("panorama-resume.quick-play"),
                        btn -> openLastWorld()
                )
                .bounds(x, y, quickWidth, 20)
                .tooltip(Tooltip.create(Component.translatable("panorama-resume.quick-play.tooltip")))
                .build();
        this.addRenderableWidget(quickPlay);
        quickPlay.setPosition(quickPlayX, y);

        if (showLook) {
            int lookX = quickPlayX + quickWidth + gap;

            lookOff = SpriteIconButton.builder(
                            Component.translatable("panorama-resume.look"),
                            btn -> toggleLook(),
                            true
                    )
                    .width(20)
                    .sprite(EYE_OFF, ICON_SIZE, ICON_SIZE)
                    .build();
            lookOff.setPosition(lookX, y);
            lookOff.setTooltip(Tooltip.create(Component.translatable("panorama-resume.look.off.tooltip")));

            lookOn = SpriteIconButton.builder(
                            Component.translatable("panorama-resume.look"),
                            btn -> toggleLook(),
                            true
                    )
                    .width(20)
                    .sprite(EYE_ON, ICON_SIZE, ICON_SIZE)
                    .build();
            lookOn.setPosition(lookX, y);
            lookOn.setTooltip(Tooltip.create(Component.translatable("panorama-resume.look.on.tooltip")));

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

    @Unique
    private void openSettings() {
        Minecraft.getInstance().setScreen(new ModSettingsScreen(this));
    }

    private static void openLastWorld() {
        Minecraft mc = Minecraft.getInstance();

        if (WorldPreloader.isLoading()) {
            return;
        }

        if (BackgroundWorld.isFrozen() && mc.level != null && mc.player != null) {
            BackgroundWorld.resume();
            mc.setScreen(null);
            return;
        }

        WorldPreloader.openLastWorld(mc, () -> {}, () -> mc.setScreen(new TitleScreen()));
    }
}