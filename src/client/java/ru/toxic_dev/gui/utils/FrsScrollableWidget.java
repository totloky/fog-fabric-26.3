package ru.toxic_dev.gui.utils;

import com.mojang.blaze3d.platform.cursor.CursorTypes;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractScrollArea;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import java.util.ArrayList;
import java.util.List;

/**
 * Abstract scrollable widget that manages a list of buttons with scrolling functionality.
 * Extends Minecraft's ScrollableWidget and adds custom button management and rendering.
 */
public abstract class FrsScrollableWidget extends AbstractScrollArea {
    private boolean scrollbarDragged;
    private static final Identifier ASSETS = Identifier.fromNamespaceAndPath("frs", "gui/textures/common_assets.png");
    private final List<Button> buttons = new ArrayList<>();

    public FrsScrollableWidget(int x, int y, int width, int height, Component text) {
        //super(x, y, width, height, text, null);
        super(x, y, width, height, text, new ScrollbarSettings(null, null, null, 0, 122, 20, false));
    }

    /**
     * Adds a button to the scrollable widget.
     *
     * @param button the button to add
     */
    public void addButton(Button button) {
        buttons.add(button);
    }

    /**
     * Clears all buttons from the scrollable widget.
     */
    public void clearButtons() {
        buttons.clear();
    }

    /**
     * Returns the list of buttons in the scrollable widget.
     *
     * @return the list of buttons
     */
    public List<Button> getButtons() {
        return buttons;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (!this.visible) {
            return false;
        }

        boolean isScrollbarClicked = this.scrollable() &&
                event.x() >= (this.getX() + this.width - 16) &&
                event.x() <= (this.scrollBarX() + 16) &&
                event.y() >= this.getY() &&
                event.y() < (this.getY() + this.height);

        if (isScrollbarClicked && event.button() == 0) {
            this.scrollbarDragged = true;
            return true;
        }

        for (Button btn : buttons) {
            if (btn.isMouseOver(event.x(), event.y() + scrollAmount())) {
                return btn.mouseClicked(new MouseButtonEvent(event.x(), event.y() + (int) scrollAmount(), event.buttonInfo()), doubleClick);
            }
        }

        boolean isMouseOver = this.isMouseOver(event.x(), event.y());
        return isMouseOver || isScrollbarClicked;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (event.button() == 0) {
            this.scrollbarDragged = false;
        }
        return super.mouseReleased(event);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event,  double dx, double dy) {
        if (this.visible && this.isFocused() && this.scrollbarDragged) {
            if (event.x() < this.getY()) {
                this.setScrollAmount(0.0);
            } else if (event.y() > this.getY() + this.height) {
                this.setScrollAmount(this.maxScrollAmount());
            } else {
                int scrollerHeight = this.scrollerHeight();
                double scrollFactor = Math.max(1, this.maxScrollAmount() / (this.height - scrollerHeight));
                this.setScrollAmount(this.scrollAmount() + dy * scrollFactor);
            }
            return true;
        }
        return false;
    }

    @Override
    public boolean updateScrolling(MouseButtonEvent event) {
        double mouseX = event.x();
        double mouseY = event.y();
        this.scrollbarDragged = this.scrollable() && this.isValidClickButton(event.buttonInfo()) && mouseX >= (double)this.getX() && mouseX <= (double)(this.getX() + 12) && mouseY >= (double)this.getY() && mouseY < (double)this.getBottom();
        return this.scrollbarDragged;
    }

    protected abstract int getContentsHeight();

    @Override
    protected void updateWidgetNarration(NarrationElementOutput builder) {
    }

    @Override
    public int scrollBarX() {
        return this.getRight() - 16;
    }

    @Override
    public int scrollBarY() {
        return this.maxScrollAmount() == 0 ? this.getY() : Math.max(this.getY(), (int)scrollAmount() * (this.height - this.scrollerHeight()) / this.maxScrollAmount() + this.getY());
    }

    @Override
    public int maxScrollAmount() {
        return Math.max(0, this.contentHeight() - this.height);
    }

    @Override
    public boolean scrollable() {
        return this.maxScrollAmount() > 0;
    }


    @Override
    public void extractScrollbar(GuiGraphicsExtractor context, final int mouseX, final int mouseY) {
        if (this.scrollable()) {
            context.blit(RenderPipelines.GUI_TEXTURED, ASSETS, scrollBarX()-1, scrollBarY(), 0, 0, 16, scrollerHeight(), 512, 256);
            if (this.isOverScrollbar((double)mouseX, (double)mouseY)) {
                context.requestCursor(this.scrollbarDragged ? CursorTypes.RESIZE_NS : CursorTypes.POINTING_HAND);
            }
        }
    }

    @Override
    public int contentHeight() {
        return this.getContentsHeight() + 4;
    }

    @Override
    public int scrollerHeight() {
        return 15;
    }
}