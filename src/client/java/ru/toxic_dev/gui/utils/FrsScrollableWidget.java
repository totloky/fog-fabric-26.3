package ru.toxic_dev.gui.utils;

import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.ScrollableWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.List;

public abstract class FrsScrollableWidget extends ScrollableWidget {
    private boolean scrollbarDragged;
    private static final Identifier ASSETS = Identifier.of("frs:gui/textures/common_assets.png");
    private final List<ButtonWidget> buttons = new ArrayList<>();

    public FrsScrollableWidget(int x, int y, int width, int height, Text text) {
        super(x, y, width, height, text);
    }

    public void addButton(ButtonWidget button) {
        buttons.add(button);
    }

    public void clearButtons() {
        buttons.clear();
    }

    public List<ButtonWidget> getButtons() {
        return buttons;
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (!this.visible) {
            return false;
        }

        double mouseX = click.x();
        double mouseY = click.y();
        int button = click.button();

        boolean isScrollbarClicked = this.overflows() &&
                mouseX >= (this.getX() + this.width - 16) &&
                mouseX <= (this.getScrollbarX() + 16) &&
                mouseY >= this.getY() &&
                mouseY < (this.getY() + this.height);

        if (isScrollbarClicked && button == 0) {
            this.scrollbarDragged = true;
            return true;
        }

        for (ButtonWidget btn : buttons) {
            if (btn.isMouseOver(mouseX, mouseY + (int) getScrollY())) {
                return btn.mouseClicked(click, doubled);
            }
        }

        boolean isMouseOver = this.isMouseOver(mouseX, mouseY);
        return isMouseOver || isScrollbarClicked;
    }

    @Override
    public boolean mouseReleased(Click click) {
        if (click.button() == 0) {
            this.scrollbarDragged = false;
        }
        return super.mouseReleased(click);
    }


    @Override
    public boolean mouseDragged(Click click, double offsetX, double offsetY) {
        if (this.visible && this.isFocused() && this.scrollbarDragged) {
            double mouseY = click.y();
            if (mouseY < this.getY()) {
                this.setScrollY(0.0);
            } else if (mouseY > this.getY() + this.height) {
                this.setScrollY(this.getMaxScrollY());
            } else {
                int scrollbarThumbHeight = this.getScrollbarThumbHeight();
                double scrollFactor = Math.max(1, this.getMaxScrollY() / (this.height - scrollbarThumbHeight));
                this.setScrollY(this.getScrollY() + offsetY * scrollFactor);
            }
            return true;
        }
        return false;
    }

    public boolean checkScrollbarDragged(Click click) {
        double mouseX = click.x();
        double mouseY = click.y();
        this.scrollbarDragged = this.overflows() && this.isValidClickButton(click.buttonInfo()) && mouseX >= (double)this.getScrollbarX() && mouseX <= (double)(this.getScrollbarX() + 12) && mouseY >= (double)this.getY() && mouseY < (double)this.getBottom();
        return this.scrollbarDragged;
    }


    protected int getContentsHeight() {
        return 0;
    }


    @Override
    protected double getDeltaYPerScroll() {
        return 20;
    }


    @Override
    protected void appendClickableNarrations(NarrationMessageBuilder builder) {
    }

    @Override
    public int getScrollbarX() {
        return this.getRight() - 16;
    }

    @Override
    public boolean overflows() {
        return this.getMaxScrollY() > 0;
    }


    @Override
    public void drawScrollbar(DrawContext context, int mouseX, int mouseY) {
        if (this.overflows()) {
            int i = this.getScrollbarX()-1;
            int k = this.getScrollbarThumbY();

            context.drawTexture(RenderPipelines.GUI_TEXTURED, ASSETS, i, k, 0, 0, 16, 15, 512, 256);
        }
    }

    public void setScrollbarDragged(boolean scrollbarDragged) {
        this.scrollbarDragged = scrollbarDragged;
    }

    public int getContentsHeightWithPadding() {
        return this.getContentsHeight() + 4;
    }


    public int getScrollbarThumbHeight() {
        return 15;
    }
}