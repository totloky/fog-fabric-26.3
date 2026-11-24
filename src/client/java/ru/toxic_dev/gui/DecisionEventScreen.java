package ru.toxic_dev.gui;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.MultiLineTextWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import ru.toxic_dev.gui.enums.ButtonSizes;
import ru.toxic_dev.gui.enums.Icons;
import ru.toxic_dev.gui.utils.GuiUtils;
import ru.toxic_dev.network.PacketsC2S;
import ru.toxic_dev.ttrpg.encounter.EncounterEventType;

import java.util.UUID;

/**
 * Modal screen that appears when a player needs to respond to an encounter event.
 * Displays event information and requires player response before combat continues.
 * Can be used for attacks, initiative rolls, saving throws, skill checks, etc.
 * Future expansion: add defense roll, dodge options, etc.
 */
@Environment(EnvType.CLIENT)
public class DecisionEventScreen extends Screen {
    private static final Identifier BACKGROUND = Identifier.fromNamespaceAndPath("frs", "gui/textures/decision_making_window.png");

    private static final int CONTENT_FRAME_Y = 126;
    private static final int CONTENT_FRAME_WIDTH = 230;
    private static final int CONTENT_FRAME_HEIGHT = 80;

    private Button buttonOk;
    private Button buttonCancel;
    private Button buttonRoll;

    private final Screen previousScreen;
    private final Component sourceName;
    private final EncounterEventType eventType;
    private final UUID encounterUuid;
    private final UUID sourceUuid;
    private final UUID tagretUuid;
    private MultiLineTextWidget textWidget;

    private boolean autoDeclineOnClose = true;

    /**
     * Creates a new encounter event screen.
     *
     * @param previousScreen the screen to return to when the dialog is closed
     * @param sourceName     the name of the entity triggering the event
     * @param eventType      the type of encounter event (ATTACK, INITIATIVE, etc.)
     * @param encounterUuid  the UUID of the encounter
     * @param sourceUuid     the UUID of the entity triggering the event
     */
    public DecisionEventScreen(Screen previousScreen, Component sourceName, EncounterEventType eventType,
                               UUID encounterUuid, UUID sourceUuid, UUID tagretUuid) {
        super(Component.literal("Decision event"));
        this.previousScreen = previousScreen;
        this.sourceName = sourceName;
        this.eventType = eventType;
        this.encounterUuid = encounterUuid;
        this.sourceUuid = sourceUuid;
        this.tagretUuid = tagretUuid;
    }


    @Override
    protected void init() {
        final int frameCenterX = width / 2;
        final int frameCenterY = height / 2 - 128 + CONTENT_FRAME_Y + CONTENT_FRAME_HEIGHT / 2;

        textWidget = new MultiLineTextWidget(getEventTitle(), this.font)
                .setMaxWidth(CONTENT_FRAME_WIDTH - 12)
                .setCentered(true);
        textWidget.setPosition(frameCenterX - textWidget.getWidth() / 2,
                frameCenterY - textWidget.getHeight() / 2);
        textWidget.setHeight(76);

        if (eventType == EncounterEventType.INITIATIVE) {
            buttonRoll = Button.builder(Component.literal(""), button -> {
                        onRollInitiativePressed();
                    })
                    .bounds(width / 2 - 32, height / 2 - 128 + CONTENT_FRAME_Y + CONTENT_FRAME_HEIGHT + 2, 64, 32)
                    .build();
            addWidget(buttonRoll);
        } else if (eventType == EncounterEventType.SKILL_CHECK || eventType == EncounterEventType.SAVING_THROW ||
                    eventType == EncounterEventType.ATTACK) {
            buttonRoll = Button.builder(Component.literal(""), button -> {
                        onRollDefencePressed();
                    })
                    .bounds(width / 2 - 115, height / 2 - 128 + CONTENT_FRAME_Y + CONTENT_FRAME_HEIGHT + 2, 64, 32)
                    .build();
            addWidget(buttonRoll);

            buttonCancel = Button.builder(Component.literal(""), button -> {
                        PacketsC2S.sendEncounterEventResponse(this.encounterUuid, this.sourceUuid, this.tagretUuid, false);
                    })
                    .bounds(width / 2 + 51, height / 2 - 128 + CONTENT_FRAME_Y + CONTENT_FRAME_HEIGHT + 2, 64, 32)
                    .build();

            addWidget(buttonRoll);
            addWidget(buttonCancel);
        } else {
            buttonOk = Button.builder(Component.literal(""), button -> {
                        onOkPressed();
                    })
                    .bounds(width / 2 - 128, height / 2 - 128 + CONTENT_FRAME_Y + CONTENT_FRAME_HEIGHT + 2, 64, 32)
                    .build();
            addWidget(buttonOk);
        }

        addWidget(textWidget);
    }


    @Override
    public void extractRenderState(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
        drawBackground(context);
        textWidget.extractRenderState(context, mouseX, mouseY, delta);
        if (eventType == EncounterEventType.INITIATIVE) {
            drawRollButton(context, buttonRoll, mouseX, mouseY);
        } else if (eventType == EncounterEventType.SKILL_CHECK || eventType == EncounterEventType.SAVING_THROW ||
                    eventType == EncounterEventType.ATTACK) {
            drawRollButton(context, buttonRoll ,mouseX, mouseY);
            drawCancelButton(context, buttonCancel ,mouseX, mouseY);
        } else {
            drawOkButton(context, buttonOk, mouseX, mouseY);
        }
    }


    private Component getEventTitle() {
        return switch (eventType) {
            case ATTACK -> Component.translatable("frs.gui.event.attack", sourceName);
            case INITIATIVE -> Component.translatable("frs.gui.event.initiative");
            case SAVING_THROW -> Component.translatable("frs.gui.event.saving_throw");
            case SKILL_CHECK -> Component.translatable("frs.gui.event.skill_check");
        };
    }

    private void drawBackground(GuiGraphicsExtractor context) {
        context.blit(RenderPipelines.GUI_TEXTURED, BACKGROUND, width / 2 - 128, height / 2 - 128, 0, 0, 256, 256, 256, 256);
    }

    private void drawOkButton(GuiGraphicsExtractor context, Button widget, int mouseX, int mouseY) {
        GuiUtils.drawButton(context, widget.getX(), widget.getY(), Icons.CHECK, ButtonSizes.SMALL, widget.isMouseOver(mouseX, mouseY), false);
    }

    private void drawRollButton(GuiGraphicsExtractor context, Button widget, int mouseX, int mouseY) {
        GuiUtils.drawButton(context, widget.getX(), widget.getY(), Icons.ROLL, ButtonSizes.SMALL, widget.isMouseOver(mouseX, mouseY), false);
    }

    private void drawCancelButton(GuiGraphicsExtractor context, Button widget, int mouseX, int mouseY) {
        GuiUtils.drawButton(context, widget.getX(), widget.getY(), Icons.CROSS, ButtonSizes.SMALL, widget.isMouseOver(mouseX, mouseY), false);
    }

    private void onOkPressed() {
        onClose();
    }

    private void onRollInitiativePressed() {
        onClose();
    }

    private void onRollDefencePressed() {
        autoDeclineOnClose = false;
        PacketsC2S.sendEncounterEventResponse(encounterUuid, sourceUuid, minecraft.player.getUUID(), true);
        onClose();
    }

    @Override
    public void onClose() {
        if (eventType == EncounterEventType.INITIATIVE) {
            PacketsC2S.sendInitiativeRollResponse(encounterUuid, minecraft.player.getUUID());
            super.onClose();
            return;
        }

        if ((eventType == EncounterEventType.ATTACK ||
            eventType == EncounterEventType.SKILL_CHECK ||
            eventType == EncounterEventType.SAVING_THROW) && autoDeclineOnClose) {
            PacketsC2S.sendEncounterEventResponse(encounterUuid, sourceUuid, minecraft.player.getUUID(), false);
        }

        if (previousScreen != null) {
            Minecraft.getInstance().setScreenAndShow(previousScreen);
        } else {
            super.onClose();
        }
    }
}
