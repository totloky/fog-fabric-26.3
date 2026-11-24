package ru.toxic_dev.gui;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import ru.toxic_dev.FrsClient;
import ru.toxic_dev.gui.enums.Icons;
import ru.toxic_dev.gui.enums.ButtonSizes;
import ru.toxic_dev.gui.utils.*;
import ru.toxic_dev.network.PacketsC2S;
import ru.toxic_dev.ttrpg.EncounterClient;
import ru.toxic_dev.ttrpg.encounter.EncounterEntityImage;
import ru.toxic_dev.ttrpg.encounter.EncounterState;

import java.util.*;

/**
 * Screen for managing and displaying encounter information.
 * Shows a scrollable list of encounter participants with GM controls for managing the encounter.
 */
@Environment(EnvType.CLIENT)
public class EncounterScreen extends Screen {

    private final Font font;
    private static final Identifier BACKGROUND = Identifier.fromNamespaceAndPath("frs", "gui/textures/encounter.png");
    private final EncounterClient encounterClient;
    List<EncounterEntityImage> encounterEntityImages;
    private boolean isPlayerGM;
    private Button buttonStart;
    private Button buttonStop;
    private Button buttonClose;
    private Button buttonBack;
    private PressableButtonWidget buttonRoll;
    private PressableButtonWidget buttonRefill;
    private PressableButtonWidget buttonEndTurn;
    private PressableButtonWidget buttonQueueForward;
    private PressableButtonWidget buttonQueueBackward;
    private PressableButtonWidget buttonRemove;
    private PressableButtonWidget buttonSortInitiative;
    private ScrollableWidget scrollableWidget;
    private List<EncounterScrollableButton> scrollableButtons = new ArrayList<>();
    private List<EncounterEntityImage> previousEncounterEntityImages;
    private HashMap<EncounterScrollableButton, EncounterEntityImage> selectedEntityImages = new HashMap<>();
    private HashMap<EncounterEntityImage, EncounterScrollableButton> imageButtonMap = new HashMap<>();
    private HashMap<EncounterScrollableButton, EncounterEntityImage> buttonImageMap = new HashMap<>();

    public EncounterScreen(EncounterClient encounterClient) {
        super(Component.literal("Encounter"));
        this.encounterClient = encounterClient;
        this.isPlayerGM = encounterClient.isPlayerGM();
        this.font = Minecraft.getInstance().font;
    }

    @Override
    protected void init() {
        buttonStart = Button.builder(Component.literal(""), button -> {
                    if (isPlayerGM) {
                        PacketsC2S.startEncounterC2S(encounterClient.getEncounterUUID());
                        removeWidget(buttonStart);
                        removeWidget(buttonRefill);
                        removeWidget(buttonRoll);
                        addWidget(buttonStop);
                        addWidget(buttonEndTurn);
                    }
                })
                .bounds(width / 2 + 54, height / 2 + 51, 64, 32)
                .build();

        buttonStop = Button.builder(Component.literal(""), button -> {
                    if (encounterClient != null && isPlayerGM) {
                        PacketsC2S.endEncounterC2S(this.encounterClient.getEncounterUUID());
                        this.onClose();
                    }
                })
                .bounds(width / 2 + 54, height / 2 + 51, 64, 32)
                .build();

        buttonClose = Button.builder(Component.literal(""), button -> {
                    this.onClose();
                })
                .bounds(width / 2 + 121, height / 2 - 121, 32, 32)
                .build();

        buttonBack = Button.builder(Component.literal(""), button -> {
                    minecraft.setScreenAndShow(new EncountersListScreen());
                })
                .bounds(width / 2 - 153, height / 2 - 121, 32, 32)
                .build();

        buttonRoll = new PressableButtonWidget(
                width / 2 - 32,
                height / 2 + 51,
                64,
                32,
                Component.literal(""),
                button -> {
                    if (!selectedEntityImages.isEmpty()) {
                        List<UUID> selectedUuids = selectedEntityImages.values().stream()
                                .map(EncounterEntityImage::getEntityUuid)
                                .toList();
                        PacketsC2S.requestSelectedInitiativeRollC2S(encounterClient.getEncounterUUID(), selectedUuids);
                    } else {
                        PacketsC2S.requestInitiativeRollC2S(encounterClient.getEncounterUUID());
                    }
                }
        );

        buttonSortInitiative = new PressableButtonWidget(
                width / 2 - 32,
                height / 2 + 51,
                64,
                32,
                Component.literal(""),
                button -> {
                    PacketsC2S.sortEncounterByInitiativeC2S(encounterClient.getEncounterUUID());
                }
        );

        buttonRefill = new PressableButtonWidget(
                width / 2 - 118,
                height / 2 + 51,
                64,
                32,
                Component.literal(""),
                button -> {
                    PacketsC2S.drawUpEncounterListC2S(encounterClient.getEncounterUUID(), 25);
                }
        );

        buttonEndTurn = new PressableButtonWidget(
                width / 2 - 118,
                height / 2 + 51,
                determinateTurnButtonWidth(),
                32,
                Component.literal(""),
                button -> {
                    if (encounterClient.whoseTurnItIs().equals(minecraft.player.getUUID()) || isPlayerGM) {
                        PacketsC2S.nextTurnEncounterC2S(encounterClient.getEncounterUUID());
                    }
                }
        );

        buttonRemove = new PressableButtonWidget(
                width / 2 - 144,
                height / 2 - 88,
                24,
                24,
                Component.literal(""),
                button -> {
                    if (isPlayerGM) {
                        PacketsC2S.removePlayersFromEncounter(encounterClient.getEncounterUUID(), selectedEntityImages.values().stream().toList());
                    }
                }
        );

        buttonQueueForward = new PressableButtonWidget(
                width / 2 - 144,
                height / 2 - 63,
                24,
                24,
                Component.literal(""),
                button -> {
                    if (isPlayerGM) {
                        EncounterEntityImage image = selectedEntityImages.values().stream().toList().getFirst();
                        encounterClient.queueForward(image.getEntityUuid());
                        PacketsC2S.queueForwardEntity(encounterClient.getEncounterUUID(), image.getEntityUuid());
                    }
                }
        );

        buttonQueueBackward = new PressableButtonWidget(
                width / 2 - 144,
                height / 2 - 38,
                24,
                24,
                Component.literal(""),
                button -> {
                    if (isPlayerGM) {
                        EncounterEntityImage image = selectedEntityImages.values().stream().toList().getFirst();
                        encounterClient.queueBackward(image.getEntityUuid());
                        PacketsC2S.queueBackwardEntity(encounterClient.getEncounterUUID(), image.getEntityUuid());
                    }
                }
        );

        this.scrollableWidget = new ScrollableWidget(width / 2 - 117, height / 2 - 88, 236, 130, null) {

            @Override
            protected void extractWidgetRenderState(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
                context.enableScissor(this.getX(), this.getY(), this.getX() + this.width, this.getY() + this.height);
                context.pose().pushMatrix();
                //context.pose().translate(0, (int) -scrollAmount(), 0);
                context.pose().translate(0, (int) -scrollAmount());

                for (int i = 0; i < scrollableButtons.size(); i++) {
                    EncounterScrollableButton button = scrollableButtons.get(i);
                    button.extractContents(context, mouseX, mouseY, delta);
                    if (i != scrollableButtons.size() - 1 || !isPlayerGM) {
                        EncounterEntityImage image = buttonImageMap.get(button);
                        button.drawSkinHeadSprite(context, image, button.getX() + 7, button.getY() + 4, 8);
                        int color;
                        if (button.isPushed()) {
                            color = 0xFFC51C;
                        } else if (button.isMouseOver(mouseX, mouseY + this.scrollAmount())) {
                            color = 0xFF1400;
                        } else {
                            color = 0xE58E37;
                        }

                        button.drawText(context, font, button.getMessage().getString(), 29, 180, color);
                        if (encounterClient.getInitiativeRoll(image.getEntityUuid()) != null) {
                            button.drawText(context, font, encounterClient.getInitiativeRolls().get(image.getEntityUuid()).toString(), 196, 211, color);
                        }
                    }
                }

                context.pose().popMatrix();
                context.disableScissor();
            }

            @Override
            protected int getContentsHeight() {
                if (encounterEntityImages != null && encounterEntityImages.size() >= 5) {
                    if (isPlayerGM) {
                        return (encounterEntityImages.size()) * 26 + 22;
                    } else {
                        return (encounterEntityImages.size()) * 26 - 4;
                    }
                }
                return 122;
            }
        };

        addWidget(buttonClose);

        if (isPlayerGM || FrsClient.PERMISSION_LEVEL > 2) {
            addWidget(buttonBack);
            if (isPlayerGM) {
                if (encounterClient.isInProgress()) {
                    addWidget(buttonEndTurn);
                    addWidget(buttonStop);
                } else {
                    addWidget(buttonRefill);
                    if (encounterClient.getCurrentState() == EncounterState.WAITING_FOR_INITIATIVE || encounterClient.getCurrentState() == EncounterState.WAITING_FOR_START) {
                        if (!selectedEntityImages.isEmpty()) {
                            addWidget(buttonRoll);
                        } else {
                            addWidget(buttonSortInitiative);
                        }
                    } else {
                        addWidget(buttonRoll);
                    }
                    addWidget(buttonStart);
                }
                
                // Add/remove entity selection buttons based on selection state
                if (!selectedEntityImages.isEmpty()) {
                    addWidget(buttonRemove);
                    if (selectedEntityImages.size() == 1) {
                        addWidget(buttonQueueForward);
                        addWidget(buttonQueueBackward);
                    }
                }
            }
        } else {
            if (encounterClient.isInProgress()) {
                addWidget(buttonEndTurn);
            }
        }

        if (encounterEntityImages != null) {
            previousEncounterEntityImages = new ArrayList<>(encounterEntityImages);
        } else {
            previousEncounterEntityImages = new ArrayList<>();
        }

        addButtonsToScrollWidget(true);
        this.addRenderableWidget(this.scrollableWidget);
    }

    public void addButtonsToScrollWidget(boolean forced) {
        encounterEntityImages = encounterClient.getEncounterEntitiesImages();
        if (previousEncounterEntityImages.equals(encounterEntityImages) && !forced) {
            return;
        }

        for (EncounterEntityImage image : imageButtonMap.keySet().stream().toList()) {
            if (!encounterEntityImages.contains(image)) {
                ScrollableButtonWidget button = imageButtonMap.get(image);
                buttonImageMap.remove(button);
                imageButtonMap.remove(image);
            }
        }

        previousEncounterEntityImages = new ArrayList<>(encounterEntityImages);

        scrollableWidget.clearButtons();
        scrollableButtons.clear();

        if (encounterEntityImages != null) {
            for (int entityImageIndex = 0; entityImageIndex < encounterEntityImages.size(); entityImageIndex++) {
                EncounterEntityImage image = encounterEntityImages.get(entityImageIndex);
                if (imageButtonMap.containsKey(image)) {
                    EncounterScrollableButton widget = imageButtonMap.get(image);
                    widget.setX(scrollableWidget.getX() + 1);
                    widget.setY(scrollableWidget.getY() + 1 + entityImageIndex * 26);
                    scrollableButtons.add(widget);
                    scrollableWidget.addButton(widget);
                    buttonImageMap.put(widget, image);
                } else {
                    EncounterScrollableButton entityImageButton = new EncounterScrollableButton(ScrollableButtonWidget.builder(Component.literal(image.getEntityName()), button -> {
                                if (isPlayerGM) {
                                    if (!selectedEntityImages.containsKey((EncounterScrollableButton) button)) {
                                        selectedEntityImages.put((EncounterScrollableButton) button, image);
                                    } else {
                                        selectedEntityImages.remove((EncounterScrollableButton) button);
                                    }
                                    rebuildWidgets();
                                }
                            })
                            .dimensions(scrollableWidget.getX() + 1, scrollableWidget.getY() + 1 + entityImageIndex * 26, 217, 24)
                            .texture(BACKGROUND)
                            .availableStatus(true, true)
                            .canvas(512, 256)
                            .textureSize(217, 24)
                            .texturePosition(273, 42, 273, 120, 273, 94)
                            .motherWidget(this.scrollableWidget));

                    scrollableButtons.add(entityImageButton);
                    scrollableWidget.addButton(entityImageButton);
                    imageButtonMap.put(image, entityImageButton);
                    buttonImageMap.put(entityImageButton, image);
                }
            }
        }

        for (ScrollableButtonWidget widget : selectedEntityImages.keySet().stream().toList()) {
            if (!scrollableButtons.contains(widget)) {
                selectedEntityImages.remove(widget);
            }
        }

        if (isPlayerGM) {
            int addButtonY = scrollableWidget.getY() + (encounterEntityImages != null ? encounterEntityImages.size() * 26 + 1 : 1);
            EncounterScrollableButton addButton = new EncounterScrollableButton(ScrollableButtonWidget.builder(Component.literal(""), button -> {
                        if (isPlayerGM) this.minecraft.setScreenAndShow(new PlayerPickUpScreen(this.encounterClient));
                    })
                    .dimensions(scrollableWidget.getX() + 1, addButtonY, 217, 24)
                    .texture(BACKGROUND)
                    .availableStatus(false, false)
                    .canvas(512, 256)
                    .textureSize(217, 24)
                    .texturePosition(273, 68, 0, 0, 0, 0)
                    .motherWidget(this.scrollableWidget)
                    .icon(Icons.PLUS));

            scrollableButtons.add(addButton);
            scrollableWidget.addButton(addButton);
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
        addButtonsToScrollWidget(false);
        drawBackground(context);
        super.extractRenderState(context, mouseX, mouseY, delta);
        this.scrollableWidget.extractScrollbar(context, mouseX, mouseY);

        drawCloseButton(context, buttonClose, mouseX, mouseY);

        if (!selectedEntityImages.isEmpty()) {
            drawRemoveButton(context, buttonRemove, mouseX, mouseY);
            if (selectedEntityImages.size() == 1) {
                drawQueueForwardButton(context, buttonQueueForward, mouseX, mouseY);
                drawQueueBackwardButton(context, buttonQueueBackward, mouseX, mouseY);
            }
        }

        if (isPlayerGM || FrsClient.PERMISSION_LEVEL > 2) {
            drawBackButton(context, buttonBack, mouseX, mouseY);
            if (isPlayerGM) {
                if (encounterClient.isInProgress()) {
                    drawStopButton(context, buttonStop, mouseX, mouseY);
                    drawEndTurnButton(context, buttonEndTurn, mouseX, mouseY);
                } else {
                    drawRefillButton(context, buttonRefill, mouseX, mouseY);
                    if (encounterClient.getCurrentState() == EncounterState.WAITING_FOR_INITIATIVE || encounterClient.getCurrentState() == EncounterState.WAITING_FOR_START) {
                        if (!selectedEntityImages.isEmpty()) {
                            drawRollButton(context, buttonRoll, mouseX, mouseY);
                        } else {
                            drawInitiativeButton(context, buttonSortInitiative, mouseX, mouseY);
                        }
                    } else {
                        drawRollButton(context, buttonRoll, mouseX, mouseY);
                    }
                    drawStartButton(context, buttonStart, mouseX, mouseY);
                }
            }
        } else {
            drawEndTurnButton(context, buttonEndTurn, mouseX, mouseY);
        }
    }

    public void externalRebuildWidgets() {
        rebuildWidgets();
    }

    private void drawBackground(GuiGraphicsExtractor context) {
        context.blit(RenderPipelines.GUI_TEXTURED, BACKGROUND, width / 2 - 128, height / 2 - 128, 0, 0, 256, 256, 512, 256);
    }

    public void drawStartButton(GuiGraphicsExtractor context, Button widget, int mouseX, int mouseY) {
        GuiUtils.drawButton(context, widget.getX(), widget.getY(), Icons.START, ButtonSizes.SMALL, widget.isMouseOver(mouseX, mouseY), false);
    }

    public void drawStopButton(GuiGraphicsExtractor context, Button widget, int mouseX, int mouseY) {
        GuiUtils.drawButton(context, widget.getX(), widget.getY(), Icons.STOP, ButtonSizes.SMALL, widget.isMouseOver(mouseX, mouseY), false);
    }

    public void drawRollButton(GuiGraphicsExtractor context, PressableButtonWidget widget, int mouseX, int mouseY) {
        GuiUtils.drawButton(context, widget.getX(), widget.getY(), Icons.ROLL, ButtonSizes.SMALL, widget.isMouseOver(mouseX, mouseY), widget.isPressed());
    }

    public void drawInitiativeButton(GuiGraphicsExtractor context, PressableButtonWidget widget, int mouseX, int mouseY) {
        GuiUtils.drawButton(context, widget.getX(), widget.getY(), Icons.SORT, ButtonSizes.SMALL, widget.isMouseOver(mouseX, mouseY), widget.isPressed());
    }

    public void drawRefillButton(GuiGraphicsExtractor context, PressableButtonWidget widget, int mouseX, int mouseY) {
        GuiUtils.drawButton(context, widget.getX(), widget.getY(), Icons.REFRESH, ButtonSizes.SMALL, widget.isMouseOver(mouseX, mouseY), widget.isPressed());
    }

    public void drawEndTurnButton(GuiGraphicsExtractor context, PressableButtonWidget widget, int mouseX, int mouseY) {
        if (isPlayerGM) {
            GuiUtils.drawButton(context, widget.getX(), widget.getY(), ButtonSizes.MEDIUM, widget.isMouseOver(mouseX, mouseY), widget.isPressed());
        } else if (encounterClient.whoseTurnItIs().equals(minecraft.player.getUUID())) {
            GuiUtils.drawButton(context, widget.getX(), widget.getY(), ButtonSizes.LARGE, widget.isMouseOver(mouseX, mouseY), widget.isPressed());
        } else {
            GuiUtils.drawButton(context, widget.getX(), widget.getY(), ButtonSizes.LARGE, false, false);
        }

        try {
            if ((encounterClient.whoseTurnItIs().equals(minecraft.player.getUUID()) || isPlayerGM) && !widget.isPressed()) {
                context.blit(RenderPipelines.GUI_TEXTURED, BACKGROUND,
                        widget.getX() + GuiUtils.calcMargin(widget.getWidth(), 134),
                        widget.getY() + GuiUtils.calcMargin(widget.getHeight(), 22),
                        317, 144, 134, 22, 512, 256);
            } else if ((encounterClient.whoseTurnItIs().equals(minecraft.player.getUUID()) || isPlayerGM) && widget.isPressed()) {
                context.blit(RenderPipelines.GUI_TEXTURED, BACKGROUND,
                        widget.getX() + GuiUtils.calcMargin(widget.getWidth(), 134),
                        widget.getY() + GuiUtils.calcMargin(widget.getHeight(), 22),
                        317, 166, 134, 22, 512, 256);
            } else {
                context.blit(RenderPipelines.GUI_TEXTURED, BACKGROUND,
                        widget.getX() + GuiUtils.calcMargin(widget.getWidth(), 134),
                        widget.getY() + GuiUtils.calcMargin(widget.getHeight(), 22),
                        317, 188, 134, 22, 512, 256);
            }
        } catch (NoSuchElementException e) {
            context.blit(RenderPipelines.GUI_TEXTURED, BACKGROUND,
                    widget.getX() + GuiUtils.calcMargin(widget.getWidth(), 134),
                    widget.getY() + GuiUtils.calcMargin(widget.getHeight(), 22),
                    317, 144, 134, 22, 512, 256);
        }
    }

    private void drawCloseButton(GuiGraphicsExtractor context, Button widget, int mouseX, int mouseY) {
        GuiUtils.drawButton(context, widget.getX(), widget.getY(), Icons.CROSS, ButtonSizes.TINY, widget.isMouseOver(mouseX, mouseY), false);
    }

    private void drawBackButton(GuiGraphicsExtractor context, Button widget, int mouseX, int mouseY) {
        GuiUtils.drawButton(context, widget.getX(), widget.getY(), Icons.BACK_ARROW, ButtonSizes.TINY, widget.isMouseOver(mouseX, mouseY), false);
    }

    private void drawQueueForwardButton(GuiGraphicsExtractor context, Button widget, int mouseX, int mouseY) {
        GuiUtils.drawSimpleButton(context, widget.getX(), widget.getY(), 171, 135, widget.getWidth(), widget.getHeight(), false);
    }

    private void drawQueueBackwardButton(GuiGraphicsExtractor context, Button widget, int mouseX, int mouseY) {
        GuiUtils.drawSimpleButton(context, widget.getX(), widget.getY(), 195, 135, widget.getWidth(), widget.getHeight(), false);
    }

    private void drawRemoveButton(GuiGraphicsExtractor context, Button widget, int mouseX, int mouseY) {
        GuiUtils.drawSimpleButton(context, widget.getX(), widget.getY(), 219, 111, widget.getWidth(), widget.getHeight(), false);
    }

    private int determinateTurnButtonWidth() {
        if (isPlayerGM) return 152;
        else return 236;
    }

    public EncounterClient getEncounterClient() {
        return encounterClient;
    }
}