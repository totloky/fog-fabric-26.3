package ru.toxic_dev.gui.utils;

import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;
import ru.toxic_dev.gui.enums.ButtonIcons;
import ru.toxic_dev.gui.enums.ButtonSizes;


public class GuiUtils {
    private static final Identifier ASSETS = Identifier.of("frs:gui/textures/common_assets.png");

    public static void drawButton(DrawContext context, int x, int y, ButtonIcons icon, ButtonSizes size, boolean isHovered, boolean isPressed) {
        drawButton(context, x, y, size, isHovered, isPressed);
        drawIcon(context, x, y, icon, size.getWidth(), size.getHeight(), isHovered, isPressed);
    }


    public static void drawButton(DrawContext context, int x, int y, ButtonSizes size, boolean isHovered, boolean isPressed) {
        int buttonU = size.getU();
        int buttonV = size.getV();
        int buttonWidth = size.getWidth();
        int buttonHeight = size.getHeight();

        if (isPressed) {
            buttonV += 64;
        } else if (isHovered) {
            buttonV += 32;
        }

        context.drawTexture(RenderPipelines.GUI_TEXTURED, ASSETS, x, y, buttonU, buttonV, buttonWidth, buttonHeight, 512, 256);
    }

    public static void drawIcon(DrawContext context, int x, int y, ButtonIcons icon,  int buttonWidth, int buttonHeight, boolean isHovered, boolean isPressed) {
        int iconU = icon.getU();
        int iconV = icon.getV();
        int iconHeight = icon.getHeight();
        int iconWidth = icon.getWidth();
        int iconX = x + calcMargin(buttonWidth, iconWidth);
        int iconY = y + calcMargin(buttonHeight, iconHeight);

        if (isPressed) {
            if (icon != ButtonIcons.START & icon != ButtonIcons.REFRESH) {
                iconV += iconHeight;
                if (icon == ButtonIcons.CHECK || icon == ButtonIcons.PLUS) {
                    iconV += iconHeight;
                }
            }
        } else if (isHovered) {
            if (icon == ButtonIcons.CHECK || icon == ButtonIcons.PLUS) {
                iconV += iconHeight;
            }
        }

        context.drawTexture(RenderPipelines.GUI_TEXTURED, ASSETS, iconX, iconY, iconU, iconV, iconWidth, iconHeight, 512, 256);
    }

    public static int calcMargin(int containerSize, int elementSize) {
        return (containerSize - elementSize)/2;
    }

    public static void drawSimpleButton(DrawContext context, int x, int y, int u, int v, int buttonWidth, int buttonHeight, boolean isPressed) {
        context.drawTexture(RenderPipelines.GUI_TEXTURED, ASSETS, x, y, u, v, buttonWidth, buttonHeight, 512, 256);
    }
}
