package ru.toxic_dev.gui;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import ru.toxic_dev.gui.utils.PressableButtonWidget;

/**
 * Dialog screen that displays an informational or confirmation message to the player.
 * <p>
 * In info mode ({@code isInfoDialog == true}) shows a single «OK» button that dismisses
 * the dialog and returns to the previous screen.
 * In confirmation mode ({@code isInfoDialog == false}) shows «Yes» and «No» buttons;
 * both close the dialog and navigate back to the previous screen.
 * <p>
 * The rendering follows the mod's visual style — the primary action button
 * ({@code FrsButtonWidget}) uses the custom widget, and secondary buttons use
 * the standard {@link Button}.
 */
@Environment(EnvType.CLIENT)
public class DialogScreen extends Screen {
    private static final Identifier BACKGROUND = Identifier.fromNamespaceAndPath("frs", "gui/textures/dialog.png");

    private static final int BUTTON_WIDTH = 101;
    private static final int BUTTON_HEIGHT = 32;
    private static final int BUTTON_GAP = 10;

    private final boolean isInfoDialog;
    private final Screen previousScreen;

    private PressableButtonWidget buttonOkYes;
    private Button buttonNo;

    /**
     * Creates a new message dialog screen.
     *
     * @param isInfoDialog   {@code true} — info dialog with «OK» only;
     *                       {@code false} — confirmation dialog with «Да» / «Нет»
     * @param previousScreen the screen to return to when the dialog is closed
     * @param message        the message text displayed as the screen title
     */
    public DialogScreen(boolean isInfoDialog, Screen previousScreen, Component message) {
        super(message);
        this.isInfoDialog = isInfoDialog;
        this.previousScreen = previousScreen;
    }

    @Override
    protected void init() {
        int buttonsY = height / 2 + 20;

        if (isInfoDialog) {
            buttonOkYes = new PressableButtonWidget(
                    width / 2 - BUTTON_WIDTH / 2,
                    buttonsY,
                    BUTTON_WIDTH,
                    BUTTON_HEIGHT,
                    Component.literal("ОК"),
                    button -> onClose()
            );
            addWidget(buttonOkYes);
        } else {
            int totalWidth = BUTTON_WIDTH * 2 + BUTTON_GAP;
            int startX = width / 2 - totalWidth / 2;

            buttonOkYes = new PressableButtonWidget(
                    startX,
                    buttonsY,
                    BUTTON_WIDTH,
                    BUTTON_HEIGHT,
                    Component.literal("yes"),
                    button -> onClose()
            );

            buttonNo = Button.builder(Component.literal("no"), button -> onClose())
                    .bounds(startX + BUTTON_WIDTH + BUTTON_GAP, buttonsY, BUTTON_WIDTH, BUTTON_HEIGHT)
                    .build();

            addWidget(buttonOkYes);
            addWidget(buttonNo);
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
        context.fill(RenderPipelines.GUI_TEXTURED, 0, 0, width, height, 0x80000000);

        int textX = width / 2;
        int textY = height / 2 - 20;
        //context.drawText(Minecraft.getInstance().font, getTitle(), textX, textY, 0xFFFFFF, true);
    }

    @Override
    public void onClose() {
        Minecraft.getInstance().setScreenAndShow(previousScreen);
    }
}
