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
import ru.toxic_dev.FRSClient;
import ru.toxic_dev.gui.enums.ButtonIcons;
import ru.toxic_dev.gui.enums.ButtonSizes;
import ru.toxic_dev.gui.utils.FrsButtonWidget;
import ru.toxic_dev.gui.utils.FrsScrollableButtonWidget;
import ru.toxic_dev.gui.utils.FrsScrollableWidget;
import ru.toxic_dev.gui.utils.GuiUtils;
import ru.toxic_dev.network.PacketsC2S;
import ru.toxic_dev.ttrpg.EncounterClient;
import ru.toxic_dev.ttrpg.encounter.EncounterEntityImage;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.NoSuchElementException;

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
    private FrsButtonWidget buttonRoll;
    private FrsButtonWidget buttonRefill;
    private FrsButtonWidget buttonEndTurn;
    private FrsButtonWidget buttonQueueForward;
    private FrsButtonWidget buttonQueueBackward;
    private FrsButtonWidget buttonRemove;
    private FrsScrollableWidget scrollableWidget;
    private List<FrsScrollableButtonWidget> scrollableButtons = new ArrayList<>();
    private List<EncounterEntityImage> previousEncounterEntityImages;
    private HashMap<FrsScrollableButtonWidget, EncounterEntityImage> selectedEntityImages = new HashMap<>();
    private HashMap<EncounterEntityImage, FrsScrollableButtonWidget> imageButtonMap = new HashMap<>();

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
                    minecraft.setScreen(new EncountersListScreen());
                })
                .bounds(width / 2 - 153, height / 2 - 121, 32, 32)
                .build();

        buttonRoll = new FrsButtonWidget(
                width / 2 - 32,
                height / 2 + 51,
                64,
                32,
                Component.literal(""),
                button -> {
                    System.out.println("ROLL");
                }
        );

        buttonRefill = new FrsButtonWidget(
                width / 2 - 118,
                height / 2 + 51,
                64,
                32,
                Component.literal(""),
                button -> {
                    PacketsC2S.drawUpEncounterListC2S(encounterClient.getEncounterUUID(), 25);
                }
        );

        buttonEndTurn = new FrsButtonWidget(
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

        buttonRemove = new FrsButtonWidget(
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

        buttonQueueForward = new FrsButtonWidget(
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

        buttonQueueBackward = new FrsButtonWidget(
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

        this.scrollableWidget = new FrsScrollableWidget(width / 2 - 117, height / 2 - 88, 236, 130, null) {

            @Override
            protected void extractWidgetRenderState(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
                context.enableScissor(this.getX(), this.getY(), this.getX() + this.width, this.getY() + this.height);
                context.pose().pushMatrix();
                //context.pose().translate(0, (int) -scrollAmount(), 0);
                context.pose().translate(0, (int) -scrollAmount());

                for (int i = 0; i < scrollableButtons.size(); i++) {
                    FrsScrollableButtonWidget button = scrollableButtons.get(i);
                    button.extractContents(context, mouseX, mouseY, delta);
                    if (i != scrollableButtons.size() - 1 || !isPlayerGM) {
                        if (button.isPushed()) {
                            button.drawText(context, font, button.getMessage().getString(), 29, 180, 0xFFC51C);
                        } else if (button.isMouseOver(mouseX, mouseY + this.scrollAmount())) {
                            button.drawText(context, font, button.getMessage().getString(), 29, 180, 0xFF1400);
                        } else {
                            button.drawText(context, font, button.getMessage().getString(), 29, 180, 0xE58E37);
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

        if (isPlayerGM || FRSClient.PERMISSION_LEVEL > 2) {
            addWidget(buttonBack);
            if (isPlayerGM) {
                if (encounterClient.isInProgress()) {
                    addWidget(buttonEndTurn);
                    addWidget(buttonStop);
                } else {
                    addWidget(buttonRefill);
                    addWidget(buttonRoll);
                    addWidget(buttonStart);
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
                    FrsScrollableButtonWidget widget = imageButtonMap.get(image);
                    widget.setX(scrollableWidget.getX() + 1);
                    widget.setY(scrollableWidget.getY() + 1 + entityImageIndex * 26);
                    scrollableButtons.add(widget);
                    scrollableWidget.addButton(widget);
                } else {
                    FrsScrollableButtonWidget entityImageButton = FrsScrollableButtonWidget.builder(Component.literal(image.getEntityName()), button -> {
                                if (isPlayerGM) {
                                    if (!selectedEntityImages.containsKey(button)) {
                                        selectedEntityImages.put(button, image);
                                    } else {
                                        selectedEntityImages.remove(button);
                                    }

                                    removeWidget(buttonRemove);
                                    removeWidget(buttonQueueForward);
                                    removeWidget(buttonQueueBackward);
                                    if (!selectedEntityImages.isEmpty()) {
                                        addWidget(buttonRemove);
                                        if (selectedEntityImages.size() == 1) {
                                            addWidget(buttonQueueForward);
                                            addWidget(buttonQueueBackward);
                                        }
                                    }
                                }
                            })
                            .dimensions(scrollableWidget.getX() + 1, scrollableWidget.getY() + 1 + entityImageIndex * 26, 217, 24)
                            .texture(BACKGROUND)
                            .availableStatus(true, true)
                            .canvas(512, 256)
                            .textureSize(217, 24)
                            .texturePosition(273, 42, 273, 120, 273, 94)
                            .motherWidget(this.scrollableWidget)
                            .build();

                    scrollableButtons.add(entityImageButton);
                    scrollableWidget.addButton(entityImageButton);
                    imageButtonMap.put(image, entityImageButton);
                }
            }
        }

        for (FrsScrollableButtonWidget widget : selectedEntityImages.keySet().stream().toList()) {
            if (!scrollableButtons.contains(widget)) {
                selectedEntityImages.remove(widget);
            }
        }

        if (isPlayerGM) {
            int addButtonY = scrollableWidget.getY() + (encounterEntityImages != null ? encounterEntityImages.size() * 26 + 1 : 1);
            FrsScrollableButtonWidget addButton = FrsScrollableButtonWidget.builder(Component.literal(""), button -> {
                        if (isPlayerGM) this.minecraft.setScreen(new PlayerPickUpScreen(this.encounterClient));
                    })
                    .dimensions(scrollableWidget.getX() + 1, addButtonY, 217, 24)
                    .texture(BACKGROUND)
                    .availableStatus(false, false)
                    .canvas(512, 256)
                    .textureSize(217, 24)
                    .texturePosition(273, 68, 0, 0, 0, 0)
                    .motherWidget(this.scrollableWidget)
                    .icon(ButtonIcons.PLUS)
                    .build();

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

        if (isPlayerGM || FRSClient.PERMISSION_LEVEL > 2) {
            drawBackButton(context, buttonBack, mouseX, mouseY);
            if (isPlayerGM) {
                if (encounterClient.isInProgress()) {
                    drawStopButton(context, buttonStop, mouseX, mouseY);
                    drawEndTurnButton(context, buttonEndTurn, mouseX, mouseY);
                } else {
                    drawRefillButton(context, buttonRefill, mouseX, mouseY);
                    drawRollButton(context, buttonRoll, mouseX, mouseY);
                    drawStartButton(context, buttonStart, mouseX, mouseY);
                }
            }
        } else {
            drawEndTurnButton(context, buttonEndTurn, mouseX, mouseY);
        }
    }

    private void drawBackground(GuiGraphicsExtractor context) {
        context.blit(RenderPipelines.GUI_TEXTURED, BACKGROUND, width / 2 - 128, height / 2 - 128, 0, 0, 256, 256, 512, 256);
    }

    public void drawStartButton(GuiGraphicsExtractor context, Button widget, int mouseX, int mouseY) {
        GuiUtils.drawButton(context, widget.getX(), widget.getY(), ButtonIcons.START, ButtonSizes.SMALL, widget.isMouseOver(mouseX, mouseY), false);
    }

    public void drawStopButton(GuiGraphicsExtractor context, Button widget, int mouseX, int mouseY) {
        GuiUtils.drawButton(context, widget.getX(), widget.getY(), ButtonIcons.STOP, ButtonSizes.SMALL, widget.isMouseOver(mouseX, mouseY), false);
    }

    public void drawRollButton(GuiGraphicsExtractor context, FrsButtonWidget widget, int mouseX, int mouseY) {
        GuiUtils.drawButton(context, widget.getX(), widget.getY(), ButtonIcons.ROLL, ButtonSizes.SMALL, widget.isMouseOver(mouseX, mouseY), widget.isPressed());
    }

    public void drawRefillButton(GuiGraphicsExtractor context, FrsButtonWidget widget, int mouseX, int mouseY) {
        GuiUtils.drawButton(context, widget.getX(), widget.getY(), ButtonIcons.REFRESH, ButtonSizes.SMALL, widget.isMouseOver(mouseX, mouseY), widget.isPressed());
    }

    public void drawEndTurnButton(GuiGraphicsExtractor context, FrsButtonWidget widget, int mouseX, int mouseY) {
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
        GuiUtils.drawButton(context, widget.getX(), widget.getY(), ButtonIcons.CROSS, ButtonSizes.TINY, widget.isMouseOver(mouseX, mouseY), false);
    }

    private void drawBackButton(GuiGraphicsExtractor context, Button widget, int mouseX, int mouseY) {
        GuiUtils.drawButton(context, widget.getX(), widget.getY(), ButtonIcons.BACK_ARROW, ButtonSizes.TINY, widget.isMouseOver(mouseX, mouseY), false);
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