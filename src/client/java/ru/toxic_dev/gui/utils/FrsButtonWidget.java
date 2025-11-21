package ru.toxic_dev.gui.utils;

import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class FrsButtonWidget extends ButtonWidget {
    private boolean isPressed = false;

    public FrsButtonWidget(int x, int y, int width, int height, Text message, PressAction onPress) {
        super(x, y, width, height, message, onPress, DEFAULT_NARRATION_SUPPLIER);
    }

    @Override
    public void onPress() {
        if (!isPressed) {
            isPressed = true;
            this.setPressed(true);

            super.onPress();

            new java.util.Timer().schedule(new java.util.TimerTask() {
                @Override
                public void run() {
                    isPressed = false;
                    setPressed(false);
                }
            }, 500);
        }
    }

    public void setPressed(boolean isPressed) {
        this.isPressed = isPressed;
    }

    public boolean isPressed() {
        return isPressed;
    }
}
