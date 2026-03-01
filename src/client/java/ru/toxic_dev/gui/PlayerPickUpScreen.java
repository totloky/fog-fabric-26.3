package ru.toxic_dev.gui;

import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.entity.Entity;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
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
import java.util.function.Consumer;

public class PlayerPickUpScreen extends Screen {
    private static final Identifier BACKGROUND = Identifier.of("frs:gui/textures/player_pick_up.png");
    private static final Identifier ASSETS = Identifier.of("frs:gui/textures/common_assets.png");
    private EncounterClient encounterClient;
    private FrsScrollableWidget scrollableWidget;
    private FrsButtonWidget buttonPickUp;
    private FrsButtonWidget buttonSearch;
    private ButtonWidget buttonClose;
    private ButtonWidget buttonBack;
    private ArrayList<EncounterEntityImage> images = new ArrayList<>();
    private HashMap<FrsScrollableButtonWidget, EncounterEntityImage> selectedImages = new HashMap<>();
    private HashMap<FrsScrollableButtonWidget, EncounterEntityImage> scrollableButtons = new HashMap<>();
    private TextFieldWidget entitySearchBox;
    private TextFieldWidget radiusBox;

    protected PlayerPickUpScreen(EncounterClient encounterClient) {
        super(Text.literal("Search player"));
        this.encounterClient = encounterClient;
    }

    @Override
    protected void init() {
        Consumer<String> printConsumer = str -> addButtonsToScrollWidget();
        this.entitySearchBox = new TextFieldWidget(this.textRenderer, width/2 - 111, height/2 - 109, 96, this.textRenderer.fontHeight,(Text)Text.translatable((String)"itemGroup.search"));
        this.entitySearchBox.setMaxLength(16);
        this.entitySearchBox.setDrawsBackground(false);
        this.entitySearchBox.setVisible(true);
        this.entitySearchBox.setEditableColor(-1);
        this.entitySearchBox.setChangedListener(printConsumer);

        this.radiusBox = new TextFieldWidget(this.textRenderer, width/2 + 4, height/2 - 109, 18, this.textRenderer.fontHeight, (Text)Text.translatable((String)"itemGroup.search"));
        this.radiusBox.setMaxLength(2);
        this.radiusBox.setText("50");
        this.radiusBox.setDrawsBackground(false);
        this.radiusBox.setVisible(true);
        this.radiusBox.setEditableColor(-1);

        buttonPickUp = new FrsButtonWidget(
                width/2 - 118,
                height/2 + 51,
                64,
                32,
                Text.literal(""),
                button -> {
                    encounterClient.addEntities(selectedImages.values().stream().toList());
                    for (EncounterEntityImage image : selectedImages.values()) {
                        images.remove(image);
                    }
                    selectedImages.clear();
                    addButtonsToScrollWidget();
                });

        buttonSearch = new FrsButtonWidget(
                width/2 + 99,
                height/2 - 112,
                13,
                13,
                Text.literal(""),
                button -> {
                    try {
                        int radius = Integer.parseInt(this.radiusBox.getText());
                        PacketsC2S.drawUpEntityListC2S(encounterClient.getEncounterUUID(), radius);
                    } catch (Exception exception) {
                        System.out.println("error");
                    }
                });


        buttonClose = ButtonWidget.builder(Text.literal(""), button -> {
                    this.close();
                })
                .dimensions(width/2 + 121, height / 2 - 121, 32, 32)
                .build();

        buttonBack = ButtonWidget.builder(Text.literal(""), button -> {
                    client.setScreen(new EncounterScreen(encounterClient));
                })
                .dimensions(width/2 - 153, height / 2 - 121, 32, 32)
                .build();


        this.scrollableWidget = new FrsScrollableWidget(width / 2 - 117, height / 2 - 89, 236, 130, null) {
            @Override
            protected void renderWidget(DrawContext context, int mouseX, int mouseY, float delta) {
                context.enableScissor(this.getX(), this.getY(), this.getX() + this.width, this.getY() + this.height);
                context.getMatrices().pushMatrix();
                context.getMatrices().translate(0, (int) -getScrollY(), context.getMatrices());

                scrollableButtons.forEach((button, image) -> {
                    String entName = image.getEntityName();
                    //String entCoordinates = getString(image);
                    button.drawIcon(context, mouseX, mouseY, delta);
                    button.drawText(context, textRenderer, entName, 8,  104, 0xFFC51C);
                    //button.drawText(context, textRenderer, entCoordinates, 111,  211, 0xFFC51C);

                    if (selectedImages.containsKey(button)) {
                        button.drawText(context, textRenderer, entName, 8,  104, 0xFFC51C);
                        //button.drawText(context, textRenderer, entCoordinates, 111,  211, 0xFFC51C);
                    } else if (button.isMouseOver(mouseX, mouseY + getScrollY())) {
                        button.drawText(context, textRenderer, entName, 8,  104, 0xFF1400);
                        //button.drawText(context, textRenderer, entCoordinates, 111,  211, 0xFF1400);
                    } else {
                        button.drawText(context, textRenderer, entName, 8,  104, 0xCCCCCC);
                        //button.drawText(context, textRenderer, entCoordinates, 111,  211, 0xCCCCCC);
                    }
                });

                context.getMatrices().popMatrix();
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

        this.addSelectableChild(this.entitySearchBox);
        this.addSelectableChild(this.radiusBox);

        addSelectableChild(buttonClose);
        addSelectableChild(buttonBack);
        addSelectableChild(buttonPickUp);
        addSelectableChild(buttonSearch);

        addButtonsToScrollWidget();
        this.addDrawableChild(this.scrollableWidget);
    }


    private static String getString(Entity entity) {
        String entityX = String.valueOf((int) entity.getX());
        String entityZ = String.valueOf((int) entity.getZ());

        if (entityX.length() > 6) {
            entityX = "*" + entityX.substring(entityX.length() - 6);
        }

        if (entityZ.length() > 6) {
            entityZ = "*" + entityZ.substring(entityZ.length() - 6);
        }

        String ecstr = "X:" + entityX + " Z:" + entityZ;
        return ecstr;
    }


    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        drawBackground(context);
        super.render(context, mouseX, mouseY, delta);
        this.scrollableWidget.drawScrollbar(context, mouseX, mouseY);

        this.entitySearchBox.render(context, mouseX, mouseY, delta);
        this.radiusBox.render(context, mouseX, mouseY, delta);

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
        for (EncounterEntityImage image: images) {
            if (image.getEntityName().startsWith(entitySearchBox.getText())) {
                FrsScrollableButtonWidget entityButton = FrsScrollableButtonWidget.builder(Text.literal(""), button -> {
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

    private void drawBackground (DrawContext context){
        context.drawTexture(RenderPipelines.GUI_TEXTURED, BACKGROUND, width / 2 - 128, height / 2 - 128, 0, 0, 256, 175, 256, 256);
    }

    public void drawSelectButton(DrawContext context, ButtonWidget widget, int mouseX, int mouseY) {
        GuiUtils.drawButton(context, widget.getX(), widget.getY(), ButtonIcons.CHECK, ButtonSizes.SMALL, widget.isMouseOver(mouseX, mouseY), buttonPickUp.isPressed());
    }

    public void drawSearchButton(DrawContext context, ButtonWidget widget, int mouseX, int mouseY) {
        int u = 108;
        if (buttonSearch.isPressed()) {
            u += 26;
        } else if (widget.isMouseOver(mouseX, mouseY)) {
            u += 13;
        }

        context.drawTexture(RenderPipelines.GUI_TEXTURED, ASSETS, widget.getX(), widget.getY(), u, 131, widget.getWidth(), widget.getHeight(), 512, 256);
    }

    public void drawBackButton(DrawContext context, ButtonWidget widget, int mouseX, int mouseY) {
        GuiUtils.drawButton(context, widget.getX(), widget.getY(), ButtonIcons.BACK_ARROW, ButtonSizes.TINY, widget.isMouseOver(mouseX, mouseY), false);
    }

    private void drawCloseButton(DrawContext context, ButtonWidget widget, int mouseX, int mouseY) {
        GuiUtils.drawButton(context, widget.getX(), widget.getY(), ButtonIcons.CROSS, ButtonSizes.TINY, widget.isMouseOver(mouseX, mouseY), false);
    }

    public void fillEntityList(ArrayList<EncounterEntityImage> images) {
        this.images = images;
        addButtonsToScrollWidget();
    }
}
