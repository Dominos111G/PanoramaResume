package com.szczerbal;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ARGB;

public final class LoadingCoverRenderer {
    private LoadingCoverRenderer() {}

    public static boolean renderIfActive(Screen screen, GuiGraphicsExtractor graphics) {
        float alpha = WorldPreloader.updateCover();
        if (alpha <= 0.0F) return false;

        FreeLook.update();
        int width = screen.width;
        int height = screen.height;
        int centerX = width / 2;
        int centerY = height / 2;
        int textAlpha = Math.round(alpha * 255.0F);

        graphics.fillGradient(
                0,
                0,
                width,
                height,
                ARGB.color(textAlpha, 9, 17, 31),
                ARGB.color(textAlpha, 20, 39, 57)
        );

        int panelWidth = Math.max(0, Math.min(360, width - 32));
        int panelLeft = centerX - panelWidth / 2;
        graphics.fill(
                panelLeft,
                centerY - 62,
                panelLeft + panelWidth,
                centerY + 68,
                ARGB.color(Math.round(alpha * 224.0F), 11, 24, 38)
        );
        graphics.fill(
                panelLeft,
                centerY - 62,
                panelLeft + panelWidth,
                centerY - 61,
                ARGB.color(textAlpha, 74, 197, 190)
        );

        graphics.centeredText(
                screen.getFont(),
                Component.translatable("panorama-resume.loading.title"),
                centerX,
                centerY - 31,
                ARGB.color(textAlpha, 245, 249, 255)
        );
        graphics.centeredText(
                screen.getFont(),
                WorldPreloader.isWarmingUp()
                        ? Component.translatable("panorama-resume.loading.warming")
                        : Component.translatable("panorama-resume.loading.subtitle"),
                centerX,
                centerY - 8,
                ARGB.color(Math.round(textAlpha * 0.78F), 177, 194, 210)
        );

        int barWidth = Math.max(0, Math.min(240, panelWidth - 48));
        int barLeft = centerX - barWidth / 2;
        int barTop = centerY + 25;
        graphics.fill(
                barLeft,
                barTop,
                barLeft + barWidth,
                barTop + 3,
                ARGB.color(Math.round(alpha * 80.0F), 127, 154, 174)
        );

        int highlightWidth = Math.min(barWidth, Math.max(24, barWidth / 4));
        double animation = (System.nanoTime() % 1_600_000_000L) / 1_600_000_000.0;
        int travel = barWidth - highlightWidth;
        int highlightLeft = barLeft + (int) (travel * (animation < 0.5 ? animation * 2.0 : (1.0 - animation) * 2.0));
        graphics.fill(
                highlightLeft,
                barTop,
                highlightLeft + highlightWidth,
                barTop + 3,
                ARGB.color(textAlpha, 74, 197, 190)
        );

        graphics.centeredText(
                screen.getFont(),
                Component.translatable("panorama-resume.loading.footer"),
                centerX,
                centerY + 47,
                ARGB.color(Math.round(textAlpha * 0.58F), 147, 168, 186)
        );
        return true;
    }
}
