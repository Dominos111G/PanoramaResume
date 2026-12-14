package com.szczerbal;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class WarmupScreen extends Screen {
    public WarmupScreen() {
        super(Component.empty());
    }

    public boolean isPauseScreen() {
        return false;
    }

    public boolean shouldCloseOnEsc() {
        return false;
    }
}