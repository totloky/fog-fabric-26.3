package ru.toxic_dev.gui.utils;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import ru.toxic_dev.gui.enums.ButtonIcons;
import ru.toxic_dev.gui.enums.ButtonSizes;

/**
 * Utility class for GUI rendering operations.
 * Provides methods for drawing buttons, icons, and other UI elements with custom textures.
 */
public class GuiUtils {
    private static final Identifier ASSETS = Identifier.fromNamespaceAndPath("frs", "gui/textures/common_assets.png");

    /**
     * Draws a button with an icon.
     *
     * @param context the GuiGraphics context
     * @param x the X coordinate of the button
     * @param y the Y coordinate of the button
     * @param icon the icon to display on the button
     * @param size the size preset for the button
     * @param isHovered whether the mouse is hovering over the button
     * @param isPressed whether the button is currently pressed
     */
    public static void drawButton(GuiGraphicsExtractor context, int x, int y, ButtonIcons icon, ButtonSizes size, boolean isHovered, boolean isPressed) {
        drawButton(context, x, y, size, isHovered, isPressed);
        drawIcon(context, x, y, icon, size.getWidth(), size.getHeight(), isHovered, isPressed);
    }

    /**
     * Draws a button background.
     *
     * @param context the GuiGraphics context
     * @param x the X coordinate of the button
     * @param y the Y coordinate of the button
     * @param size the size preset for the button
     * @param isHovered whether the mouse is hovering over the button
     * @param isPressed whether the button is currently pressed
     */
    public static void drawButton(GuiGraphicsExtractor context, int x, int y, ButtonSizes size, boolean isHovered, boolean isPressed) {
        int buttonU = size.getU();
        int buttonV = size.getV();
        int buttonWidth = size.getWidth();
        int buttonHeight = size.getHeight();

        if (isPressed) {
            buttonV += 64;
        } else if (isHovered) {
            buttonV += 32;
        }

        context.blit(RenderPipelines.GUI_TEXTURED, ASSETS, x, y, buttonU, buttonV, buttonWidth, buttonHeight, 512, 256);
    }

    /**
     * Draws an icon on a button.
     *
     * @param context the GuiGraphics context
     * @param x the X coordinate of the button
     * @param y the Y coordinate of the button
     * @param icon the icon to draw
     * @param buttonWidth the width of the button
     * @param buttonHeight the height of the button
     * @param isHovered whether the mouse is hovering over the button
     * @param isPressed whether the button is currently pressed
     */
    public static void drawIcon(GuiGraphicsExtractor context, int x, int y, ButtonIcons icon, int buttonWidth, int buttonHeight, boolean isHovered, boolean isPressed) {
        int iconU = icon.getU();
        int iconV = icon.getV();
        int iconHeight = icon.getHeight();
        int iconWidth = icon.getWidth();
        int iconX = x + calcMargin(buttonWidth, iconWidth);
        int iconY = y + calcMargin(buttonHeight, iconHeight);

        if (isPressed) {
            if (icon != ButtonIcons.START && icon != ButtonIcons.REFRESH) {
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

        context.blit(RenderPipelines.GUI_TEXTURED, ASSETS, iconX, iconY, iconU, iconV, iconWidth, iconHeight, 512, 256);
    }

    /**
     * Calculates the margin needed to center an element within a container.
     *
     * @param containerSize the size of the container
     * @param elementSize the size of the element to center
     * @return the margin value for centering
     */
    public static int calcMargin(int containerSize, int elementSize) {
        return (containerSize - elementSize) / 2;
    }

    /**
     * Draws a simple button without hover or pressed states.
     *
     * @param context the GuiGraphics context
     * @param x the X coordinate of the button
     * @param y the Y coordinate of the button
     * @param u the U texture coordinate
     * @param v the V texture coordinate
     * @param buttonWidth the width of the button
     * @param buttonHeight the height of the button
     * @param isPressed whether the button is currently pressed (affects texture offset)
     */
    public static void drawSimpleButton(GuiGraphicsExtractor context, int x, int y, int u, int v, int buttonWidth, int buttonHeight, boolean isPressed) {
        context.blit(RenderPipelines.GUI_TEXTURED, ASSETS, x, y, u, v, buttonWidth, buttonHeight, 512, 256);
    }
}