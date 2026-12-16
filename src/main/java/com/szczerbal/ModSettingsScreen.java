package com.szczerbal;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class ModSettingsScreen extends Screen {
    private final Screen parent;

    public ModSettingsScreen(Screen parent) {
        super(Component.translatable("panorama-resume.settings.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        addRenderableWidget(Button.builder(toggleMessage(), button -> {
            boolean enabled = !ModConfig.backgroundWorldEnabled;
            ModConfig.setBackgroundWorldEnabled(enabled);
            button.setMessage(toggleMessage());

            if (enabled) {
                WorldPreloader.startPreload();
            } else if (BackgroundWorld.isFrozen()) {
                BackgroundWorld.release();
                Minecraft.getInstance().setScreen(parent);
            }
        }).bounds(width / 2 - 100, height / 2 - 5, 200, 20).build());

        addRenderableWidget(Button.builder(Component.translatable("gui.done"), button -> onClose())
                .bounds(width / 2 - 100, height / 2 + 25, 200, 20)
                .build());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        graphics.centeredText(font, title, width / 2, height / 2 - 65, 0xFFFFFF);
        graphics.textWithWordWrap(
                font,
                Component.translatable("panorama-resume.settings.description"),
                width / 2 - 150,
                height / 2 - 40,
                300,
                0xA0A0A0
        );
    }

    @Override
    public void onClose() {
        Minecraft.getInstance().setScreen(parent);
    }

    private static Component toggleMessage() {
        return Component.translatable(
                ModConfig.backgroundWorldEnabled
                        ? "panorama-resume.settings.enabled"
                        : "panorama-resume.settings.disabled"
        );
    }
}
