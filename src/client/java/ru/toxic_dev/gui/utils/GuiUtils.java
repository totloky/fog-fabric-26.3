package ru.toxic_dev.gui.utils;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import ru.toxic_dev.gui.enums.Icons;
import ru.toxic_dev.gui.enums.ButtonSizes;
import ru.toxic_dev.ttrpg.encounter.EncounterEntityImage;
import ru.toxic_dev.ttrpg.encounter.EncounterEntityTypes;

import java.util.Optional;
import java.util.concurrent.CompletableFuture;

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
    public static void drawButton(GuiGraphicsExtractor context, int x, int y, Icons icon, ButtonSizes size, boolean isHovered, boolean isPressed) {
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
    public static void drawIcon(GuiGraphicsExtractor context, int x, int y, Icons icon, int buttonWidth, int buttonHeight, boolean isHovered, boolean isPressed) {
        int iconU = icon.getU();
        int iconV = icon.getV();
        int iconHeight = icon.getHeight();
        int iconWidth = icon.getWidth();
        int iconX = x + calcMargin(buttonWidth, iconWidth);
        int iconY = y + calcMargin(buttonHeight, iconHeight);

        if (isPressed) {
            if (icon != Icons.START && icon != Icons.REFRESH) {
                iconV += iconHeight;
                if (icon == Icons.CHECK || icon == Icons.PLUS) {
                    iconV += iconHeight;
                }
            }
        } else if (isHovered) {
            if (icon == Icons.CHECK || icon == Icons.PLUS) {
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

    /**
     * Resolves the skin texture identifier for the player's head.
     * <p>
     * The returned future completes with the texture path when the skin is loaded,
     * or with {@link Optional#empty()} if the skin could not be resolved.
     *
     * @param player the player whose head texture to resolve
     * @return a future holding the texture identifier, if available
     */
    public static CompletableFuture<Optional<Identifier>> getHeadTexture(Player player) {
        return Minecraft.getInstance()
                .getSkinManager()
                .get(player.getGameProfile())
                .thenApply(skin -> skin.map(s -> s.body().texturePath()));
    }

    /**
     * Draws a player head at the given position with the given size,
     * using an already-resolved texture identifier.
     * <p>
     * This method performs no skin lookup and is safe to call synchronously
     * from the render thread once the texture is known.
     *
     * @param graphics  the graphics context
     * @param texture   the skin texture identifier
     * @param x         the X position
     * @param y         the Y position
     * @param size      the size of the drawn head in pixels
     */
    public static void drawPlayerHead(GuiGraphicsExtractor graphics, Identifier texture,
                                      int x, int y, int size) {
        graphics.blit(RenderPipelines.GUI_TEXTURED, texture, x, y, size, size, 16, 16, size, size, 64, 64);
    }

    /**
     * Convenience method: requests the texture and draws the head when ready.
     * <p>
     * Equivalent to {@code getHeadTexture(player).thenAccept(opt -> opt.ifPresent(tex -> drawHead(...)))}.
     *
     * @param context the graphics context
     * @param player   the player whose head to draw
     * @param x        the X position
     * @param y        the Y position
     * @param size     the size of the drawn head in pixels
     */
    public static void renderPlayerHead(GuiGraphicsExtractor context, Player player,
                                  int x, int y, int size) {
        getHeadTexture(player).thenAccept(opt ->
                opt.ifPresent(texture -> drawPlayerHead(context, texture, x, y, size))
        );
    }

    public static void renderEntityIcon(GuiGraphicsExtractor context, EncounterEntityImage image, int x, int y, int size) {
        int u;
        int v;
        switch (image.getEntityType()) {
            case PLAYER:
                Player player = Minecraft.getInstance().level.getPlayerByUUID(image.getEntityUuid());
                renderPlayerHead(context, player, x, y, size);
                return;
            case ETC:
                u = 0;
                v = 240;
                break;
            case HUMAN_LIKE_NPC:
                return;
            default:
                u = 0;
                v = 0;
        }
        context.blit(RenderPipelines.GUI_TEXTURED, ASSETS, x, y, u, v, 16, 16, 512, 256);

    }

    public static void drawActionPointsWheel(GuiGraphicsExtractor context, float actions, int wheelX, int wheelY) {
        if (actions >= 1) {
            context.blit(RenderPipelines.GUI_TEXTURED, ASSETS, wheelX+4, wheelY, 208, 191, 13, 9, 512, 256);
            if (actions >= 2) {
                context.blit(RenderPipelines.GUI_TEXTURED, ASSETS, wheelX+15, wheelY+4, 234, 196, 9, 13, 512, 256);
                if (actions >= 3) {
                    context.blit(RenderPipelines.GUI_TEXTURED, ASSETS, wheelX+7, wheelY+15, 221, 207, 13, 9, 512, 256);
                    if (actions >= 4) {
                        context.blit(RenderPipelines.GUI_TEXTURED, ASSETS, wheelX, wheelY+7, 199, 198, 9, 13, 512, 256);
                    }
                }
            }
        }
    }
}