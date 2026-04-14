package ru.toxic_dev.gui;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * Base dialog screen class for displaying modal dialogs.
 * Can be extended to create custom dialog screens with specific content.
 */
public class DialogScreen extends Screen {

    protected DialogScreen() {
        super(Component.literal(""));
    }
}