package ru.toxic_dev.gui.utils;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import org.jetbrains.annotations.Nullable;
import ru.toxic_dev.gui.enums.Icons;

import java.util.Optional;
import java.util.concurrent.CompletableFuture;

/**
 * Custom scrollable button widget for use within FrsScrollableWidget.
 * Supports different textures for normal, hovered, and pressed states.
 */
public class ScrollableButtonWidget extends Button {
    protected OnPress onPress;
    protected Identifier texture;
    protected int textureWidth, textureHeight;
    protected int u, uHovered, uPushed;
    protected int v, vHovered, vPushed;
    protected int x, y;
    protected int canvasWidth, canvasHeight;
    protected ScrollableWidget motherWidget;
    protected boolean hasHoveredTexture;
    protected boolean hasPushedTexture;
    private boolean isPushed = false;
    private Icons icon = null;

    public static ScrollableButtonWidget.Builder builder(Component message, ScrollableButtonWidget.OnPress onPress) {
        return new ScrollableButtonWidget.Builder(message, onPress);
    }

    protected ScrollableButtonWidget(Builder builder) {
        super(builder.x, builder.y, builder.width, builder.height, builder.message, builder.onPress, DEFAULT_NARRATION);
        this.onPress = builder.onPress;
        this.texture = builder.texture;
        this.textureWidth = builder.textureWidth;
        this.textureHeight = builder.textureHeight;
        this.x = builder.x;
        this.y = builder.y;
        this.u = builder.u;
        this.uHovered = builder.uHovered;
        this.uPushed = builder.uPushed;
        this.v = builder.v;
        this.vHovered = builder.vHovered;
        this.vPushed = builder.vPushed;
        this.hasHoveredTexture = builder.hasHoveredTexture;
        this.hasPushedTexture = builder.hasPushedTexture;
        this.motherWidget = builder.motherWidget;
        this.icon = builder.icon;
        this.canvasWidth = builder.canvasWidth;
        this.canvasHeight = builder.canvasHeight;
    }

    @Override
    public void onPress(InputWithModifiers input) {
        isPushed = !isPushed;
        this.onPress.onPress(this);
    }

    @Override
    public void extractContents(GuiGraphicsExtractor context, int mouseX, int mouseY, float deltaTicks) {
        if (this.hasPushedTexture && this.isPushed) {
            context.blit(RenderPipelines.GUI_TEXTURED, texture, getX(), getY(), uPushed, vPushed, this.width, this.height, this.textureWidth, this.textureHeight, this.canvasWidth, this.canvasHeight);
        } else if (this.hasHoveredTexture && this.isMouseOver(mouseX, mouseY + this.motherWidget.scrollAmount())) {
            context.blit(RenderPipelines.GUI_TEXTURED, texture, getX(), getY(), uHovered, vHovered, this.width, this.height, this.textureWidth, this.textureHeight, this.canvasWidth, this.canvasHeight);
        } else {
            context.blit(RenderPipelines.GUI_TEXTURED, texture, getX(), getY(), u, v, this.width, this.height, this.textureWidth, this.textureHeight, this.canvasWidth, this.canvasHeight);
        }

        if (icon != null) {
            GuiUtils.drawIcon(context, x, y, icon, width, height, this.isMouseOver(mouseX, mouseY + this.motherWidget.scrollAmount()), isPushed);
        }
    }

    /**
     * Draws centered text on the button with automatic truncation if too long.
     *
     * @param context the GuiGraphics context
     * @param font the text renderer
     * @param msg the message to display
     * @param startX the left offset from button X
     * @param endX the right offset from button X
     * @param color the text color in ARGB format
     */
    public void drawText(GuiGraphicsExtractor context, Font font, String msg, int startX, int endX, int color) {
        int left = this.getX() + startX;
        int right = this.getX() + endX;
        int textWidth = font.width(msg);
        int textY = (this.getY() + this.getY() + this.getHeight() - 9) / 2 + 1;
        int textBoxWidth = right - left;
        if (textWidth > textBoxWidth) {
            msg = msg.substring(0, textBoxWidth / 6 - 3) + "...";
        }
        color = ARGB.color(alpha, color);
        context.centeredText(font, msg, (left + right) / 2, textY, color);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (this.active && this.visible) {
            if (this.isValidClickButton(event.buttonInfo())) {
                this.playDownSound(Minecraft.getInstance().getSoundManager());
                this.onClick(event, doubleClick);
                return true;
            }
        }
        return false;
    }

    public boolean isPushed() {
        return isPushed;
    }

    @Environment(EnvType.CLIENT)
    public static class Builder {
        private final Component message;
        private final ScrollableButtonWidget.OnPress onPress;
        @Nullable
        private Tooltip tooltip;
        private int x, y, width, height;
        private int textureWidth, textureHeight, u, v, uPushed, vPushed, uHovered, vHovered;
        private boolean hasHoveredTexture, hasPushedTexture;
        private Identifier texture;
        private ScrollableWidget motherWidget;
        private Icons icon;
        private int canvasWidth, canvasHeight;

        public Builder(Component message, ScrollableButtonWidget.OnPress onPress) {
            this.message = message;
            this.onPress = onPress;
        }

        public ScrollableButtonWidget.Builder texture(Identifier identifier) {
            this.texture = identifier;
            return this;
        }

        public ScrollableButtonWidget.Builder icon(@Nullable Icons icon) {
            this.icon = icon;
            return this;
        }

        public ScrollableButtonWidget.Builder texturePosition(int u, int v, int uPushed, int vPushed, int uHovered, int vHovered) {
            this.u = u;
            this.v = v;
            this.uPushed = uPushed;
            this.vPushed = vPushed;
            this.uHovered = uHovered;
            this.vHovered = vHovered;
            return this;
        }

        public ScrollableButtonWidget.Builder availableStatus(boolean hasHoveredTexture, boolean hasPushedTexture) {
            this.hasHoveredTexture = hasHoveredTexture;
            this.hasPushedTexture = hasPushedTexture;
            return this;
        }

        public ScrollableButtonWidget.Builder position(int x, int y) {
            this.x = x;
            this.y = y;
            return this;
        }

        public ScrollableButtonWidget.Builder size(int width, int height) {
            this.width = width;
            this.height = height;
            return this;
        }

        public ScrollableButtonWidget.Builder motherWidget(ScrollableWidget motherWidget) {
            this.motherWidget = motherWidget;
            return this;
        }

        public ScrollableButtonWidget.Builder textureSize(int textureWidth, int textureHeight) {
            this.textureWidth = textureWidth;
            this.textureHeight = textureHeight;
            return this;
        }

        public ScrollableButtonWidget.Builder canvas(int canvasWidth, int canvasHeight) {
            this.canvasWidth = canvasWidth;
            this.canvasHeight = canvasHeight;
            return this;
        }

        public ScrollableButtonWidget.Builder dimensions(int x, int y, int width, int height) {
            return this.position(x, y).size(width, height);
        }

        public ScrollableButtonWidget.Builder tooltip(@Nullable Tooltip tooltip) {
            this.tooltip = tooltip;
            return this;
        }

        public ScrollableButtonWidget build() {
            ScrollableButtonWidget buttonWidget = new ScrollableButtonWidget(this);
            if (this.tooltip != null) {
                buttonWidget.setTooltip(this.tooltip);
            }
            return buttonWidget;
        }
    }

    @Environment(EnvType.CLIENT)
    public interface OnPress extends Button.OnPress {
        void onPress(ScrollableButtonWidget var1);

        @Override
        default void onPress(Button button) {
            if (button instanceof ScrollableButtonWidget frsButton) {
                onPress(frsButton);
            }
        }
    }
}