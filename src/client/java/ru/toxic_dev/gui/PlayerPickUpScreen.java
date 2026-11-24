package ru.toxic_dev.gui;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import ru.toxic_dev.gui.enums.Icons;
import ru.toxic_dev.gui.enums.ButtonSizes;
import ru.toxic_dev.gui.utils.PressableButtonWidget;
import ru.toxic_dev.gui.utils.ScrollableButtonWidget;
import ru.toxic_dev.gui.utils.ScrollableWidget;
import ru.toxic_dev.gui.utils.GuiUtils;
import ru.toxic_dev.network.PacketsC2S;
import ru.toxic_dev.ttrpg.EncounterClient;
import ru.toxic_dev.ttrpg.encounter.EncounterEntityImage;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.function.Consumer;

/**
 * Screen for selecting players and entities to add to an encounter.
 * Displays a scrollable list of nearby entities with search and radius functionality.
 */
public class PlayerPickUpScreen extends Screen {
    private static final Identifier BACKGROUND = Identifier.fromNamespaceAndPath("frs", "gui/textures/player_pick_up.png");
    private static final Identifier ASSETS = Identifier.fromNamespaceAndPath("frs", "gui/textures/common_assets.png");

    private EncounterClient encounterClient;
    private ScrollableWidget scrollableWidget;
    private PressableButtonWidget buttonPickUp;
    private PressableButtonWidget buttonSearch;
    private Button buttonClose;
    private Button buttonBack;
    private ArrayList<EncounterEntityImage> images = new ArrayList<>();
    private HashMap<ScrollableButtonWidget, EncounterEntityImage> selectedImages = new HashMap<>();
    private HashMap<ScrollableButtonWidget, EncounterEntityImage> scrollableButtons = new HashMap<>();
    private EditBox entitySearchBox;
    private EditBox radiusBox;

    protected PlayerPickUpScreen(EncounterClient encounterClient) {
        super(Component.literal("Search player"));
        this.encounterClient = encounterClient;
    }

    @Override
    protected void init() {
        Consumer<String> printConsumer = str -> addButtonsToScrollWidget();

        this.entitySearchBox = new EditBox(this.font, width / 2 - 111, height / 2 - 109, 96, this.font.lineHeight, Component.translatable("itemGroup.search"));
        this.entitySearchBox.setMaxLength(16);
        this.entitySearchBox.setBordered(false);
        this.entitySearchBox.setVisible(true);
        this.entitySearchBox.setTextColor(-1);
        this.entitySearchBox.setResponder(printConsumer);

        this.radiusBox = new EditBox(this.font, width / 2 + 4, height / 2 - 109, 18, this.font.lineHeight, Component.translatable("itemGroup.search"));
        this.radiusBox.setMaxLength(2);
        this.radiusBox.setValue("50");
        this.radiusBox.moveCursorToStart(false);
        this.radiusBox.setBordered(false);
        this.radiusBox.setVisible(true);
        this.radiusBox.setTextColor(-1);

        buttonPickUp = new PressableButtonWidget(
                width / 2 - 118,
                height / 2 + 51,
                64,
                32,
                Component.literal(""),
                button -> {
                    encounterClient.addEntities(selectedImages.values().stream().toList());
                    for (EncounterEntityImage image : selectedImages.values()) {
                        images.remove(image);
                    }
                    selectedImages.clear();
                    addButtonsToScrollWidget();
                });

        buttonSearch = new PressableButtonWidget(
                width / 2 + 99,
                height / 2 - 112,
                13,
                13,
                Component.literal(""),
                button -> {
                    try {
                        int radius = Integer.parseInt(this.radiusBox.getValue());
                        PacketsC2S.drawUpEntityListC2S(encounterClient.getEncounterUUID(), radius);
                    } catch (Exception exception) {
                        System.out.println("error");
                    }
                });

        buttonClose = Button.builder(Component.literal(""), button -> {
                    this.onClose();
                })
                .bounds(width / 2 + 121, height / 2 - 121, 32, 32)
                .build();

        buttonBack = Button.builder(Component.literal(""), button -> {
                    minecraft.setScreenAndShow(new EncounterScreen(encounterClient));
                })
                .bounds(width / 2 - 153, height / 2 - 121, 32, 32)
                .build();

        this.scrollableWidget = new ScrollableWidget(width / 2 - 117, height / 2 - 89, 236, 130, null) {

            @Override
            protected void extractWidgetRenderState(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
                context.enableScissor(this.getX(), this.getY(), this.getX() + this.width, this.getY() + this.height);
                context.pose().pushMatrix();
                //context.pose().translate(0, (int) -scrollAmount(), 0);
                context.pose().translate(0, (int) -scrollAmount());

                scrollableButtons.forEach((button, image) -> {
                    String entName = image.getEntityName();
                    button.extractContents(context, mouseX, mouseY, delta);
                    button.drawText(context, font, entName, 8, 104, 0xFFC51C);

                    if (selectedImages.containsKey(button)) {
                        button.drawText(context, font, entName, 8, 104, 0xFFC51C);
                    } else if (button.isMouseOver(mouseX, mouseY + scrollAmount())) {
                        button.drawText(context, font, entName, 8, 104, 0xFF1400);
                    } else {
                        button.drawText(context, font, entName, 8, 104, 0xCCCCCC);
                    }
                });

                context.pose().popMatrix();
                context.disableScissor();
            }

            @Override
            protected int getContentsHeight() {
                if (images.size() >= 5) {
                    return (images.size()) * 26 - 4;
                }
                return 122;
            }
        };

        this.addWidget(entitySearchBox);
        this.addWidget(radiusBox);
        this.addWidget(buttonClose);
        this.addWidget(buttonBack);
        this.addWidget(buttonPickUp);
        this.addWidget(buttonSearch);

        addButtonsToScrollWidget();
        this.addRenderableWidget(this.scrollableWidget);
    }

    @Override
    public void extractRenderState(final GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
        drawBackground(context);
        super.extractRenderState(context, mouseX, mouseY, delta);
        this.scrollableWidget.extractScrollbar(context, mouseX, mouseY);

        this.entitySearchBox.extractRenderState(context, mouseX, mouseY, delta);
        this.radiusBox.extractRenderState(context, mouseX, mouseY, delta);

        drawCloseButton(context, buttonClose, mouseX, mouseY);
        drawBackButton(context, buttonBack, mouseX, mouseY);
        drawSelectButton(context, buttonPickUp, mouseX, mouseY);
        drawSearchButton(context, buttonSearch, mouseX, mouseY);
    }

    public void addButtonsToScrollWidget() {
        scrollableWidget.clearButtons();
        scrollableButtons.clear();
        selectedImages.clear();

        int encounterIndex = 0;
        for (EncounterEntityImage image : images) {
            if (image.getEntityName().startsWith(entitySearchBox.getValue())) {
                ScrollableButtonWidget entityButton = ScrollableButtonWidget.builder(Component.literal(""), button -> {
                            if (!selectedImages.containsKey(button)) {
                                selectedImages.put(button, image);
                            } else {
                                selectedImages.remove(button);
                            }
                        })
                        .dimensions(scrollableWidget.getX() + 1, scrollableWidget.getY() + encounterIndex * 26 + 1, 217, 24)
                        .texture(BACKGROUND)
                        .canvas(256, 256)
                        .textureSize(217, 24)
                        .texturePosition(11, 175, 11, 223, 11, 199)
                        .availableStatus(true, true)
                        .motherWidget(this.scrollableWidget)
                        .build();

                scrollableButtons.put(entityButton, image);
                scrollableWidget.addButton(entityButton);
                encounterIndex += 1;
            }
        }
    }

    private void drawBackground(GuiGraphicsExtractor context) {
        context.blit(RenderPipelines.GUI_TEXTURED, BACKGROUND, width / 2 - 128, height / 2 - 128, 0, 0, 256, 175, 256, 256);
    }

    public void drawSelectButton(GuiGraphicsExtractor context, Button widget, int mouseX, int mouseY) {
        GuiUtils.drawButton(context, widget.getX(), widget.getY(), Icons.CHECK, ButtonSizes.SMALL, widget.isMouseOver(mouseX, mouseY), buttonPickUp.isPressed());
    }

    public void drawSearchButton(GuiGraphicsExtractor context, Button widget, int mouseX, int mouseY) {
        int u = 108;
        if (buttonSearch.isPressed()) {
            u += 26;
        } else if (widget.isMouseOver(mouseX, mouseY)) {
            u += 13;
        }
        context.blit(RenderPipelines.GUI_TEXTURED, ASSETS, widget.getX(), widget.getY(), u, 131, widget.getWidth(), widget.getHeight(), 512, 256);
    }

    public void drawBackButton(GuiGraphicsExtractor context, Button widget, int mouseX, int mouseY) {
        GuiUtils.drawButton(context, widget.getX(), widget.getY(), Icons.BACK_ARROW, ButtonSizes.TINY, widget.isMouseOver(mouseX, mouseY), false);
    }

    private void drawCloseButton(GuiGraphicsExtractor context, Button widget, int mouseX, int mouseY) {
        GuiUtils.drawButton(context, widget.getX(), widget.getY(), Icons.CROSS, ButtonSizes.TINY, widget.isMouseOver(mouseX, mouseY), false);
    }

    public void fillEntityList(ArrayList<EncounterEntityImage> images) {
        this.images = images;
        addButtonsToScrollWidget();
    }
}