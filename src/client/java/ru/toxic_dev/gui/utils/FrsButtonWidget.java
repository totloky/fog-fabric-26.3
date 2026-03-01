package ru.toxic_dev.gui.utils;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.input.AbstractInput;

public class FrsButtonWidget extends ButtonWidget {
    private boolean isPressed = false;

    public FrsButtonWidget(int x, int y, int width, int height, net.minecraft.text.Text message, PressAction onPress) {
        super(x, y, width, height, message, onPress, DEFAULT_NARRATION_SUPPLIER);
    }

    @Override
    public void onPress(AbstractInput input) {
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
    protected void drawIcon(DrawContext context, int mouseX, int mouseY, float deltaTicks) {

    }

    public void setPressed(boolean isPressed) {
        this.isPressed = isPressed;
    }

    public boolean isPressed() {
        return isPressed;
    }
}
