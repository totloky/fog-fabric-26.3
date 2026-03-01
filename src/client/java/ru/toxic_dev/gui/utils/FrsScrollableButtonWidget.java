package ru.toxic_dev.gui.utils;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.tooltip.Tooltip;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.input.AbstractInput;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.ColorHelper;
import org.jetbrains.annotations.Nullable;
import ru.toxic_dev.gui.enums.ButtonIcons;

public class FrsScrollableButtonWidget extends ButtonWidget {
    protected PressAction onPress;
    protected Identifier texture;
    protected int textureWidth, textureHeight;
    protected int u, uHovered, uPushed;
    protected int v, vHovered, vPushed;
    protected int x, y;
    protected int canvasWidth, canvasHeight;
    //protected int tooltip;
    protected FrsScrollableWidget motherWidget;
    protected boolean hasHoveredTexture;
    protected boolean hasPushedTexture;
    private boolean isPushed = false;
    private ButtonIcons icon = null;
    public static FrsScrollableButtonWidget.Builder builder(net.minecraft.text.Text message, FrsScrollableButtonWidget.PressAction onPress) {
        return new FrsScrollableButtonWidget.Builder(message, onPress);
    }


    protected FrsScrollableButtonWidget(int x, int y, int width, int height,
                                        Identifier texture,
                                        int textureWidth, int textureHeight, int u, int v, int uPushed, int vPushed, int uHovered, int vHovered,
                                        int canvasWidth, int canvasHeight,
                                        boolean hasHoveredTexture, boolean hasPushedTexture,
                                        net.minecraft.text.Text message, PressAction onPress, FrsScrollableWidget motherWidget, ButtonIcons icon) {
        super(x, y, width, height, message, onPress, DEFAULT_NARRATION_SUPPLIER);
        this.onPress = onPress;
        this.texture = texture;
        this.textureWidth = textureWidth;
        this.textureHeight = textureHeight;
        this.x = x;
        this.y = y;
        this.u = u;
        this.uHovered = uHovered;
        this.uPushed = uPushed;
        this.v = v;
        this.vHovered = vHovered;
        this.vPushed = vPushed;
        this.hasHoveredTexture = hasHoveredTexture;
        this.hasPushedTexture = hasPushedTexture;
        this.motherWidget = motherWidget;
        this.icon = icon;
        this.canvasWidth = canvasWidth;
        this.canvasHeight = canvasHeight;
    }


    @Override
    public void onPress(AbstractInput input) {
        isPushed = !isPushed;
        this.onPress.onPress(this);
    }


    @Override
    public void drawIcon(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
        if (this.hasPushedTexture && this.isPushed) {
            context.drawTexture(RenderPipelines.GUI_TEXTURED, texture, getX(), getY(), uPushed, vPushed, this.width, this.height, this.textureWidth, this.textureHeight, this.canvasWidth, canvasHeight);
        } else if (this.hasHoveredTexture && this.isMouseOver(mouseX, mouseY + this.motherWidget.getScrollY())) {
            context.drawTexture(RenderPipelines.GUI_TEXTURED, texture, getX(), getY(), uHovered, vHovered, this.width, this.height, this.textureWidth, this.textureHeight, this.canvasWidth, canvasHeight);
        } else context.drawTexture(RenderPipelines.GUI_TEXTURED, texture, getX(), getY(), u, v, this.width, this.height, this.textureWidth, this.textureHeight, this.canvasWidth, canvasHeight);

        if (icon != null) {
            GuiUtils.drawIcon(context, x, y, icon, width, height, this.isMouseOver(mouseX, mouseY + this.motherWidget.getScrollY()), isPushed);
        }
    }


    public void drawText(DrawContext context, TextRenderer textRenderer, String msg, int startX, int endX, int color) {
        int left = this.getX() + startX;
        int right = this.getX() + endX;
        int textWidth = textRenderer.getWidth(msg);
        int textY = (this.getY() + this.getY() + this.getHeight() - 9) / 2 + 1;
        int textBoxWidth = right - left;
        if (textWidth > textBoxWidth) {
            msg = msg.substring(0, textBoxWidth/6 - 3) + "...";
        }
        color = ColorHelper.withAlpha(this.alpha, color);
        context.drawCenteredTextWithShadow(textRenderer, msg, (left + right) / 2, textY, color);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (!this.isInteractable()) {
            return false;
        } else {
            if (this.isValidClickButton(click.buttonInfo())) {
                this.playDownSound(MinecraftClient.getInstance().getSoundManager());
                this.onClick(click, doubled);
                return true;
            }
            return false;
        }
    }

    public boolean isPushed() {
        return isPushed;
    }

    @Environment(EnvType.CLIENT)
    public static class Builder {
        private final net.minecraft.text.Text message;
        private final FrsScrollableButtonWidget.PressAction onPress;
        @Nullable
        private Tooltip tooltip;
        private int x, y, width, height;
        private int textureWidth, textureHeight, u, v, uPushed, vPushed, uHovered, vHovered;
        private boolean hasHoveredTexture, hasPushedTexture;
        private NarrationSupplier narrationSupplier;
        private Identifier texture;
        private FrsScrollableWidget motherWidget;
        private ButtonIcons icon;
        private int canvasWidth, canvasHeight;

        public Builder(net.minecraft.text.Text message, FrsScrollableButtonWidget.PressAction onPress) {
            this.narrationSupplier = FrsScrollableButtonWidget.DEFAULT_NARRATION_SUPPLIER;
            this.message = message;
            this.onPress = onPress;
        }

        public FrsScrollableButtonWidget.Builder texture(Identifier identifier) {
            this.texture = identifier;
            return this;
        }

        public FrsScrollableButtonWidget.Builder icon(@Nullable ButtonIcons icon) {
            this.icon = icon;
            return this;
        }

        public FrsScrollableButtonWidget.Builder texturePosition(int u, int v, int uPushed, int vPushed, int uHovered, int vHovered) {
            this.u = u;
            this.v = v;
            this.uPushed = uPushed;
            this.vPushed = vPushed;
            this.uHovered = uHovered;
            this.vHovered = vHovered;
            return this;
        }

        public FrsScrollableButtonWidget.Builder availableStatus(boolean hasHoveredTexture, boolean hasPushedTexture) {
            this.hasHoveredTexture = hasHoveredTexture;
            this.hasPushedTexture = hasPushedTexture;
            return this;
        }

        public FrsScrollableButtonWidget.Builder position(int x, int y) {
            this.x = x;
            this.y = y;
            return this;
        }

        public FrsScrollableButtonWidget.Builder size(int width, int height) {
            this.width = width;
            this.height = height;
            return this;
        }

        public FrsScrollableButtonWidget.Builder motherWidget(FrsScrollableWidget motherWidget) {
            this.motherWidget = motherWidget;
            return this;
        }

        public FrsScrollableButtonWidget.Builder textureSize(int textureWidth, int textureHeight) {
            this.textureWidth = textureWidth;
            this.textureHeight = textureHeight;
            return this;
        }

        public FrsScrollableButtonWidget.Builder canvas(int canvasWidth, int canvasHeight) {
            this.canvasWidth = canvasWidth;
            this.canvasHeight = canvasHeight;
            return this;
        }

        public FrsScrollableButtonWidget.Builder dimensions(int x, int y, int width, int height) {
            return this.position(x, y).size(width, height);
        }

        public FrsScrollableButtonWidget.Builder tooltip(@Nullable Tooltip tooltip) {
            this.tooltip = tooltip;
            return this;
        }

        public FrsScrollableButtonWidget build() {
            FrsScrollableButtonWidget buttonWidget = new FrsScrollableButtonWidget(this.x, this.y, this.width, this.height,
                    this.texture, this.textureWidth, this.textureHeight, this.u, this.v, this.uPushed, this.vPushed, this.uHovered, this.vHovered,
                    this.canvasWidth, this.canvasHeight, this.hasHoveredTexture, this.hasPushedTexture, this.message, this.onPress, this.motherWidget, this.icon);
            //FrsPickScrollableButtonWidget.setTooltip(this.tooltip);
            return buttonWidget;
        }
    }


    @Environment(EnvType.CLIENT)
    public interface PressAction extends ButtonWidget.PressAction {
        void onPress(FrsScrollableButtonWidget var1);

        @Override
        default void onPress(ButtonWidget button) {

        }
    }
}

