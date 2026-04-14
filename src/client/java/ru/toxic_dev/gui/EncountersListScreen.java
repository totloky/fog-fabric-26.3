package ru.toxic_dev.gui;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;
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

import java.util.ArrayList;
import java.util.HashMap;

/**
 * Screen that displays a list of all active encounters.
 * Allows players to select, join, or delete encounters.
 */
public class EncountersListScreen extends Screen {
    private static final Identifier BACKGROUND = Identifier.fromNamespaceAndPath("frs", "gui/textures/encounter_list.png");
    private static final Identifier ASSETS = Identifier.fromNamespaceAndPath("frs", "gui/textures/common_assets.png");
    private FrsScrollableWidget scrollableWidget;
    private ArrayList<FrsScrollableButtonWidget> scrollableButtons = new ArrayList<>();
    private HashMap<Button, EncounterClient> selectedEncounters = new HashMap<>();
    private Button buttonSelect;
    private FrsButtonWidget buttonDelete;
    private Button buttonClose;

    public EncountersListScreen() {
        super(Component.literal("Encounters list"));
    }

    @Override
    protected void init() {
        buttonSelect = Button.builder(Component.literal(""), button -> {
                    if (selectedEncounters.size() == 1) {
                        minecraft.setScreen(new EncounterScreen(selectedEncounters.values().iterator().next()));
                    } else if (selectedEncounters.size() > 1) {
                        if (minecraft.player != null) {
                            minecraft.player.sendOverlayMessage(
                                    Component.literal("ABOBA").withStyle(ChatFormatting.GREEN)
                            );
                        }
                    } else {
                        if (minecraft.player != null) {
                            minecraft.player.sendOverlayMessage(
                                    Component.literal("ABOBA2").withStyle(ChatFormatting.GREEN)
                            );
                        }
                    }
                })
                .bounds(width / 2 - 118, height / 2 + 51, 64, 32)
                .build();

        buttonClose = Button.builder(Component.literal(""), button -> {
                    this.onClose();
                })
                .bounds(width / 2 + 121, height / 2 - 121, 32, 32)
                .build();

        buttonDelete = new FrsButtonWidget(
                width / 2 + 54,
                height / 2 + 51,
                64,
                32,
                Component.literal(""),
                button -> {
                    for (EncounterClient encounterClient : selectedEncounters.values()) {
                        PacketsC2S.endEncounterC2S(encounterClient.getEncounterUUID());
                    }
                }
        );

        this.scrollableWidget = new FrsScrollableWidget(width / 2 - 117, height / 2 - 88, 236, 130, null) {

            @Override
            public void extractWidgetRenderState(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
                context.enableScissor(this.getX(), this.getY(), this.getX() + this.width, this.getY() + this.height);
                context.pose().pushMatrix();
                //context.pose().translate(0, (int) -scrollAmount(), 0);
                context.pose().translate(0, (int) -scrollAmount());

                for (int i = 0; i < scrollableButtons.size(); i++) {
                    FrsScrollableButtonWidget button = scrollableButtons.get(i);
                    button.extractContents(context, mouseX, mouseY, delta);
                    if (i != scrollableButtons.size() - 1) {
                        if (button.isPushed()) {
                            button.drawText(context, font, button.getMessage().getString(), 2, 215, 0xFFC51C);
                        } else if (button.isMouseOver(mouseX, mouseY + this.scrollAmount())) {
                            button.drawText(context, font, button.getMessage().getString(), 2, 215, 0xFF1400);
                        } else {
                            button.drawText(context, font, button.getMessage().getString(), 2, 215, 0xE58E37);
                        }
                    }
                }

                context.pose().popMatrix();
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

        addWidget(buttonSelect);
        addWidget(buttonDelete);
        addWidget(buttonClose);

        addButtonsToScrollWidget();
        this.addRenderableWidget(this.scrollableWidget);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
        drawBackground(context);
        super.extractRenderState(context, mouseX, mouseY, delta);
        this.scrollableWidget.extractScrollbar(context, mouseX, mouseY);

        drawSelectButton(context, buttonSelect, mouseX, mouseY);
        drawDeleteButton(context, buttonDelete, mouseX, mouseY);
        drawCloseButton(context, buttonClose, mouseX, mouseY);
    }

    public void addButtonsToScrollWidget() {
        scrollableWidget.clearButtons();
        scrollableButtons.clear();
        selectedEncounters.clear();

        if (FRSClient.CLIENT_ENCOUNTERS != null) {
            int encounterIndex = 0;
            for (EncounterClient encounterClient : FRSClient.CLIENT_ENCOUNTERS.values()) {
                String displayText = encounterClient.getEncounterUUID().toString().substring(0, 17);
                FrsScrollableButtonWidget entityButton = FrsScrollableButtonWidget.builder(Component.literal(displayText), button -> {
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
        FrsScrollableButtonWidget addButton = FrsScrollableButtonWidget.builder(Component.literal(""), button -> {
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

    private void drawBackground(GuiGraphicsExtractor context) {
        context.blit(RenderPipelines.GUI_TEXTURED, BACKGROUND, width / 2 - 128, height / 2 - 128, 0, 0, 256, 256, 512, 256);
    }

    public void drawSelectButton(GuiGraphicsExtractor context, Button widget, int mouseX, int mouseY) {
        GuiUtils.drawButton(context, widget.getX(), widget.getY(), ButtonIcons.CHECK, ButtonSizes.SMALL, widget.isMouseOver(mouseX, mouseY), false);
    }

    public void drawDeleteButton(GuiGraphicsExtractor context, Button widget, int mouseX, int mouseY) {
        GuiUtils.drawButton(context, widget.getX(), widget.getY(), ButtonIcons.JUNK, ButtonSizes.SMALL, widget.isMouseOver(mouseX, mouseY), false);
    }

    private void drawCloseButton(GuiGraphicsExtractor context, Button widget, int mouseX, int mouseY) {
        GuiUtils.drawButton(context, widget.getX(), widget.getY(), ButtonIcons.CROSS, ButtonSizes.TINY, widget.isMouseOver(mouseX, mouseY), false);
    }
}