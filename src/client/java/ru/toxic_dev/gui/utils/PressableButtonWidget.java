package ru.toxic_dev.gui.utils;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.network.chat.Component;

/**
 * Custom button widget with press state debouncing.
 * Prevents rapid repeated presses by locking the button for 500ms after each press.
 */
public class PressableButtonWidget extends Button {
    private boolean isPressed = false;

    /**
     * Creates a new FrsButtonWidget with the specified parameters.
     *
     * @param x the x-coordinate of the button
     * @param y the y-coordinate of the button
     * @param width the width of the button
     * @param height the height of the button
     * @param message the text displayed on the button
     * @param onPress the callback executed when the button is pressed
     */
    public PressableButtonWidget(int x, int y, int width, int height, Component message, OnPress onPress) {
        super(x, y, width, height, message, onPress, DEFAULT_NARRATION);
    }

    @Override
    public void onPress(InputWithModifiers input) {
        if (!isPressed) {
            isPressed = true;
            this.setPressed(true);

            super.onPress(input);

            new java.util.Timer().schedule(new java.util.TimerTask() {
                @Override
                public void run() {
                    isPressed = false;
                    setPressed(false);
                }
            }, 500);
        }
    }


    @Override
    protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {

    }

    /**
     * Sets the pressed state of the button.
     *
     * @param isPressed true if the button should be marked as pressed
     */
    public void setPressed(boolean isPressed) {
        this.isPressed = isPressed;
    }

    /**
     * Returns whether the button is currently in a pressed state.
     *
     * @return true if the button is pressed, false otherwise
     */
    public boolean isPressed() {
        return isPressed;
    }
}