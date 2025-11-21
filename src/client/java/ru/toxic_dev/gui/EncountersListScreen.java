package ru.toxic_dev.gui;

import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import ru.toxic_dev.FRSClient;
import ru.toxic_dev.gui.enums.ButtonIcons;
import ru.toxic_dev.gui.enums.ButtonSizes;
import ru.toxic_dev.gui.utils.FrsButtonWidget;
import ru.toxic_dev.gui.utils.FrsScrollableButtonWidget;
import ru.toxic_dev.gui.utils.FrsScrollableWidget;
import ru.toxic_dev.gui.utils.GuiUtils;
import ru.toxic_dev.network.PacketsC2S;
import ru.toxic_dev.ttrpg.EncounterClient;

import java.util.ArrayList;
import java.util.HashMap;

public class EncountersListScreen extends Screen {
    private static final Identifier BACKGROUND = Identifier.of("frs:gui/textures/encounter_list.png");
    private static final Identifier ASSETS = Identifier.of("frs:gui/textures/common_assets.png");
    private FrsScrollableWidget scrollableWidget;
    private ArrayList<FrsScrollableButtonWidget> scrollableButtons = new ArrayList<>();
    private HashMap<ButtonWidget, EncounterClient> selectedEncounters = new HashMap<>();
    private ButtonWidget buttonSelect;
    private FrsButtonWidget buttonDelete;
    private ButtonWidget buttonClose;


    public EncountersListScreen() {
        super(Text.literal("Encounters list"));
    }

    @Override
    protected void init() {
        buttonSelect = ButtonWidget.builder(Text.literal(""), button -> {
                    if (selectedEncounters.size() == 1) {
                        client.setScreen(new EncounterScreen(selectedEncounters.values().iterator().next()));
                    } else if (selectedEncounters.size() > 1) {
                        client.player.sendMessage(
                                Text.literal("ABOBA").formatted(Formatting.GREEN),
                                true
                        );
                    } else {
                        client.player.sendMessage(
                                Text.literal("ABOBA2").formatted(Formatting.GREEN),
                                true
                        );
                    }
                })
                .dimensions(width / 2 - 118, height / 2 + 51, 64, 32)
                .build();


        buttonClose = ButtonWidget.builder(Text.literal(""), button -> {
                    this.close();
                })
                .dimensions(width / 2 + 121, height / 2 - 121, 32, 32)
                .build();


        buttonDelete = new FrsButtonWidget(
                width / 2 + 54,
                height / 2 + 51,
                64,
                32,
                Text.literal(""),
                button -> {
                    for (EncounterClient encounterClient : selectedEncounters.values()) {
                        PacketsC2S.endEncounterC2S(encounterClient.getEncounterUUID());
                    }
                }
        );

        this.scrollableWidget = new FrsScrollableWidget(width / 2 - 117, height / 2 - 88, 236, 130, null) {

            @Override
            public void renderWidget(DrawContext context, int mouseX, int mouseY, float delta) {
                context.enableScissor(this.getX(), this.getY(), this.getX() + this.width, this.getY() + this.height);
                context.getMatrices().pushMatrix();
                context.getMatrices().translate(0, (int) -getScrollY(), context.getMatrices());

                for (int i = 0; i < scrollableButtons.size(); i++) {
                    FrsScrollableButtonWidget button = scrollableButtons.get(i);
                    button.renderWidget(context, mouseX, mouseY, delta);
                    if (i != scrollableButtons.size() - 1) {
                        if (button.isPushed()) {
                            button.drawText(context, textRenderer, button.getMessage(), button.getX(), button.getX() + button.getWidth(), 0xFFC51C);
                        } else if (button.isMouseOver(mouseX, mouseY + this.getScrollY())) {
                            button.drawText(context, textRenderer, button.getMessage(), button.getX(), button.getX() + button.getWidth(), 0xFF1400);
                        } else {
                            button.drawText(context, textRenderer, button.getMessage(), button.getX(), button.getX() + button.getWidth(), 0xE58E37);
                        }
                    }
                }

                context.getMatrices().popMatrix();
                context.disableScissor();
            }


            @Override
            protected int getContentsHeight() {
                if (FRSClient.CLIENT_ENCOUNTERS != null && FRSClient.CLIENT_ENCOUNTERS.size() >= 5) {
                    return (FRSClient.CLIENT_ENCOUNTERS.size()) * 26 + 22;
                }
                return 122;
            }
        };

        addSelectableChild(buttonSelect);
        addSelectableChild(buttonDelete);
        addSelectableChild(buttonClose);

        addButtonsToScrollWidget();
        this.addDrawableChild(this.scrollableWidget);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        drawBackground(context);
        super.render(context, mouseX, mouseY, delta);
        this.scrollableWidget.drawScrollbar(context);

        drawSelectButton(context, buttonSelect, mouseX, mouseY);
        drawDeleteButton(context, buttonDelete, mouseX, mouseY);
        drawCloseButton(context, buttonClose, mouseX, mouseY);
    }


    public void addButtonsToScrollWidget () {
        scrollableWidget.clearButtons();
        scrollableButtons.clear();
        selectedEncounters.clear();

        if (FRSClient.CLIENT_ENCOUNTERS != null) {
            int encounterIndex = 0;
            for (EncounterClient encounterClient: FRSClient.CLIENT_ENCOUNTERS.values()) {

                FrsScrollableButtonWidget entityButton = FrsScrollableButtonWidget.builder(Text.literal(encounterClient.getEncounterUUID().toString().substring(0,17)), button -> {
                            if (!selectedEncounters.containsKey(button)) {
                                selectedEncounters.put(button, encounterClient);
                            } else {
                                selectedEncounters.remove(button);
                            }
                        })
                        .dimensions(scrollableWidget.getX() + 1, scrollableWidget.getY() + encounterIndex * 26 + 1, 217, 24)
                        .texture(BACKGROUND)
                        .availableStatus(true, true)
                        .textureSize(217, 24)
                        .canvas(512, 256)
                        .texturePosition(257, 7, 257, 57, 257, 32)
                        .motherWidget(this.scrollableWidget)
                        .build();

                scrollableButtons.add(entityButton);
                scrollableWidget.addButton(entityButton);

                encounterIndex += 1;
            }
        }

        int addButtonY = scrollableWidget.getY() + (FRSClient.CLIENT_ENCOUNTERS != null ? FRSClient.CLIENT_ENCOUNTERS.size() * 26 + 1 : 1);
        FrsScrollableButtonWidget addButton = FrsScrollableButtonWidget.builder(Text.literal(""), button -> {
                    PacketsC2S.createEncounterC2S();
                })
                .dimensions(scrollableWidget.getX() + 1, addButtonY, 217, 24)
                .texture(BACKGROUND)
                .availableStatus(false, false)
                .canvas(512, 256)
                .textureSize(217, 24)
                .texturePosition(257, 82, 0, 0, 257, 107)
                .motherWidget(this.scrollableWidget)
                .icon(ButtonIcons.PLUS)
                .build();


        scrollableButtons.add(addButton);
        scrollableWidget.addButton(addButton);
    }

    private void drawBackground (DrawContext context){
        context.drawTexture(RenderPipelines.GUI_TEXTURED, BACKGROUND, width / 2 - 128, height / 2 - 128, 0, 0, 256, 256, 512, 256);
    }

    public void drawSelectButton(DrawContext context, ButtonWidget widget, int mouseX, int mouseY) {
        GuiUtils.drawButton(context, widget.getX(), widget.getY(), ButtonIcons.CHECK, ButtonSizes.SMALL, widget.isMouseOver(mouseX, mouseY), false);
    }

    public void drawDeleteButton(DrawContext context, ButtonWidget widget, int mouseX, int mouseY) {
        GuiUtils.drawButton(context, widget.getX(), widget.getY(), ButtonIcons.JUNK, ButtonSizes.SMALL, widget.isMouseOver(mouseX, mouseY), false);
    }

    private void drawCloseButton(DrawContext context, ButtonWidget widget, int mouseX, int mouseY) {
        GuiUtils.drawButton(context, widget.getX(), widget.getY(), ButtonIcons.CROSS, ButtonSizes.TINY, widget.isMouseOver(mouseX, mouseY), false);
    }
}
