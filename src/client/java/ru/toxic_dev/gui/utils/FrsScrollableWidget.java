package ru.toxic_dev.gui.utils;

import net.minecraft.client.gl.RenderPipelines;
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

    public FrsScrollableWidget(int i, int j, int k, int l, Text text) {
        super(i, j, k, l, text);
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
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (!this.visible) {
            return false;
        }

        boolean bl2 = this.overflows() && mouseX >= (double) (this.getX() + this.width - 16 ) &&
                mouseX <= (double) (this.getScrollbarX() + 16) &&
                mouseY >= (double) this.getY() &&
                mouseY < (double) this.getY() + this.height;

        if (bl2 && button == 0) {
            this.scrollbarDragged = true;
            return true;
        }

        for (ButtonWidget btn : buttons) {
            int buttonScreenY = btn.getY() + (int)getScrollY();
            boolean isButtonVisible = buttonScreenY + btn.getHeight() >= this.getY() &&
                    buttonScreenY <= this.getY() + this.getHeight();

            if (isButtonVisible && btn.isMouseOver(mouseX, mouseY + (int)getScrollY())) {
                return btn.mouseClicked(mouseX, mouseY + (int)getScrollY(), button);
            }
        }

        for (ButtonWidget btn : buttons) {
            if (btn.isMouseOver(mouseX, mouseY + (int)getScrollY())) {
                return btn.mouseClicked(mouseX, mouseY + (int)getScrollY(), button);
            }
        }

        boolean bl1 = this.isMouseOver(mouseX, mouseY);
        return bl1 || bl2;
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0) {
            this.scrollbarDragged = false;
        }

        return super.mouseReleased(mouseX, mouseY, button);
    }


    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (this.visible && this.isFocused() && this.scrollbarDragged) {
            if (mouseY < (double)this.getY()) {
                this.setScrollY((double)0.0F);
            } else if (mouseY > (double)(this.getY() + this.height)) {
                this.setScrollY((double)this.getMaxScrollY());
            } else {
                int i = this.getScrollbarThumbHeight();
                double d = (double)Math.max(1, this.getMaxScrollY() / (this.height - i));
                this.setScrollY(this.getScrollY() + deltaY * d);
            }
            return true;
        } else {
            return false;
        }
    }

    public boolean checkScrollbarDragged(double mouseX, double mouseY, int button) {
        this.scrollbarDragged = this.overflows() && this.isValidClickButton(button) && mouseX >= (double)this.getScrollbarX() && mouseX <= (double)(this.getScrollbarX() + 12) && mouseY >= (double)this.getY() && mouseY < (double)this.getBottom();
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
    public void drawScrollbar(DrawContext context) {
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