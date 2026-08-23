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
import net.minecraft.world.entity.player.Player;
import ru.toxic_dev.gui.utils.FrsButtonWidget;
import ru.toxic_dev.network.PacketsC2S;
import ru.toxic_dev.ttrpg.abilities.Ability;
import ru.toxic_dev.ttrpg.attributes.*;

import java.util.ArrayList;

/**
 * Screen displaying the character sheet with stats, attributes, and action points.
 * Allows players to view their character stats and roll for specific attributes.
 */
@Environment(EnvType.CLIENT)
public class CharacterSheetScreen extends Screen {
    private static final Identifier BACKGROUND = Identifier.fromNamespaceAndPath("frs", "gui/textures/charsheet.png");
    private Player player;

    private FrsButtonWidget buttonDice;
    private Button buttonCraft;
    private Button buttonAbilitiesBook;
    private Button buttonPhysique;
    private Button buttonFlair;
    private Button buttonAgility;
    private Button buttonConstitution;
    private Button buttonMind;
    private Button buttonSpirit;
    private StatsButtonSelector statsButtonSelector = new StatsButtonSelector();
    private final int numberWidth = 11;
    private final int numberHeight = 17;
    private FrsAttributesContainer attributesContainer;

    public CharacterSheetScreen() {
        super(Component.literal("Character sheet"));
        player = Minecraft.getInstance().player;
        if (player != null) {
            attributesContainer = PlayerFrsFieldsAccessor.getAttributes(player);
        }
    }

    public CharacterSheetScreen(Player player) {
        super(Component.literal("Character sheet"));
        if (player != null) {
            attributesContainer = PlayerFrsFieldsAccessor.getAttributes(player);
        }
    }

    @Override
    protected void init() {
        if (attributesContainer == null) {
            onClose();
            return;
        }

        buttonDice = new FrsButtonWidget(
                width / 2 + 17,
                height / 2 - 19,
                101,
                32,
                Component.literal(""),
                button -> {
                    if (statsButtonSelector.getSelectedStat() != null) {
                        PacketsC2S.rollStatC2S(statsButtonSelector.getSelectedStat());
                    }
                }
        );

        buttonCraft = Button.builder(Component.literal(""), button -> {})
                .bounds(width / 2 + 17, height / 2 + 23, 101, 32)
                .build();

        buttonAbilitiesBook = Button.builder(Component.literal(""), button -> {
                    ArrayList<Ability> abilities = PlayerFrsFieldsAccessor.getAbilities(player);
                    this.minecraft.setScreen(new AbilitiesScreen(abilities));
                })
                .bounds(width / 2 + 17, height / 2 + 65, 101, 32)
                .build();

        buttonPhysique = Button.builder(Component.literal(""), button -> {
                    statsButtonSelector.setSelectedButton(buttonPhysique, StrictStats.PHYSIQUE);
                })
                .bounds(width / 2 - 83, height / 2 - 39, 26, 26)
                .build();

        buttonFlair = Button.builder(Component.literal(""), button -> {
                    statsButtonSelector.setSelectedButton(buttonFlair, StrictStats.FLAIR);
                })
                .bounds(width / 2 - 83, height / 2 - 13, 26, 26)
                .build();

        buttonAgility = Button.builder(Component.literal(""), button -> {
                    statsButtonSelector.setSelectedButton(buttonAgility, StrictStats.AGILITY);
                })
                .bounds(width / 2 - 83, height / 2 + 13, 26, 26)
                .build();

        buttonConstitution = Button.builder(Component.literal(""), button -> {
                    statsButtonSelector.setSelectedButton(buttonConstitution, StrictStats.CONSTITUTION);
                })
                .bounds(width / 2 - 83, height / 2 + 39, 26, 26)
                .build();

        buttonMind = Button.builder(Component.literal(""), button -> {
                    statsButtonSelector.setSelectedButton(buttonMind, StrictStats.MIND);
                })
                .bounds(width / 2 - 83, height / 2 + 65, 26, 26)
                .build();

        buttonSpirit = Button.builder(Component.literal(""), button -> {
                    statsButtonSelector.setSelectedButton(buttonSpirit, StrictStats.SPIRIT);
                })
                .bounds(width / 2 - 83, height / 2 + 91, 26, 26)
                .build();

        addWidget(buttonDice);
        addWidget(buttonCraft);
        addWidget(buttonAbilitiesBook);
        addWidget(buttonPhysique);
        addWidget(buttonFlair);
        addWidget(buttonAgility);
        addWidget(buttonConstitution);
        addWidget(buttonMind);
        addWidget(buttonSpirit);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
        if (attributesContainer == null) {
            return;
        }

        drawBackground(context);

        if (statsButtonSelector.getSelectedButton() != null) {
            drawSelectedButton(context, statsButtonSelector.getSelectedButton());
        }

        drawButtonOutlineIfHoveredOrPressed(context, buttonDice, mouseX, mouseY);
        drawButtonOutlineIfHovered(context, buttonCraft, mouseX, mouseY);
        drawButtonOutlineIfHovered(context, buttonAbilitiesBook, mouseX, mouseY);
        drawButtonOutlineIfHovered(context, buttonPhysique, mouseX, mouseY);
        drawButtonOutlineIfHovered(context, buttonFlair, mouseX, mouseY);
        drawButtonOutlineIfHovered(context, buttonAgility, mouseX, mouseY);
        drawButtonOutlineIfHovered(context, buttonConstitution, mouseX, mouseY);
        drawButtonOutlineIfHovered(context, buttonMind, mouseX, mouseY);
        drawButtonOutlineIfHovered(context, buttonSpirit, mouseX, mouseY);

        drawStatValue(BoundedStats.HEALTH, BoundedStats.MAX_HEALTH, width / 2 - 58, height / 2 - 110, context);
        drawStatValue(BoundedStats.WEIGHT, BoundedStats.MAX_WEIGHT, width / 2 + 25, height / 2 - 110, context);
        //drawStatValue(0F, attributesContainer.getMaxMana(), width / 2 - 58, height / 2 - 76, context);
        drawStatValue(attributesContainer.getPhysique(), height / 2 - 34, context);
        drawStatValue(attributesContainer.getFlair(), height / 2 - 8, context);
        drawStatValue(attributesContainer.getAgility(), height / 2 + 18, context);
        drawStatValue(attributesContainer.getConstitution(), height / 2 + 44, context);
        drawStatValue(attributesContainer.getMind(), height / 2 + 70, context);
        drawStatValue(attributesContainer.getSpirit(), height / 2 + 96, context);

        drawActionPoints(context);
    }

    private void drawButtonOutlineIfHovered(GuiGraphicsExtractor context, Button widget, int mouseX, int mouseY) {
        if (widget.isMouseOver(mouseX, mouseY)) {
            int u = 349;
            int v = 52;
            if (widget.equals(buttonDice)) {
                u = 296;
                v = 109;
            } else if (widget.equals(buttonCraft)) {
                u = 296;
                v = 151;
            } else if (widget.equals(buttonAbilitiesBook)) {
                u = 296;
                v = 193;
            }
            context.blit(RenderPipelines.GUI_TEXTURED, BACKGROUND, widget.getX(), widget.getY(), u, v, widget.getWidth(), widget.getHeight(), 512, 256);
        }
    }

    private void drawButtonOutlineIfHoveredOrPressed(GuiGraphicsExtractor context, FrsButtonWidget widget, int mouseX, int mouseY) {
        if (widget.isMouseOver(mouseX, mouseY) || widget.isPressed()) {
            int u = 296;
            int v = 109;

            if (widget.isPressed()) {
                u = 401;
            }
            context.blit(RenderPipelines.GUI_TEXTURED, BACKGROUND, widget.getX(), widget.getY(), u, v, widget.getWidth(), widget.getHeight(), 512, 256);
        }
    }

    private void drawBackground(GuiGraphicsExtractor context) {
        context.blit(RenderPipelines.GUI_TEXTURED, BACKGROUND, width / 2 - 128, height / 2 - 128, 0, 0, 256, 256, 512, 256);
    }

    private void drawSelectedButton(GuiGraphicsExtractor context, Button widget) {
        context.blit(RenderPipelines.GUI_TEXTURED, BACKGROUND, widget.getX(), widget.getY(), 349, 0, widget.getWidth(), widget.getHeight(), 512, 256);
    }

    private void drawStatValue(BoundedStats currentAttribute, BoundedStats maxAttribute, int numberX, int numberY, GuiGraphicsExtractor context) {
        char[] statValueChar;
        int tempNumberX = numberX;

        if (currentAttribute.equals(BoundedStats.HEALTH)) {
            statValueChar = "%.0f".formatted(player.getHealth()).toCharArray();
        } else {
            statValueChar = String.valueOf((int)attributesContainer.getBoundedStatValue(currentAttribute)).toCharArray();
        }

        for (int i = statValueChar.length - 1; i >= 0; i--) {
            int[] numberPositionCoordinates = selectDigit(Integer.parseInt(String.valueOf(statValueChar[i])), numberY);
            context.blit(RenderPipelines.GUI_TEXTURED, BACKGROUND, tempNumberX, numberY, numberPositionCoordinates[0], numberPositionCoordinates[1], numberWidth, numberHeight, 512, 256);
            tempNumberX -= 11;
        }

        statValueChar = String.valueOf((int)attributesContainer.getBoundedStatValue(maxAttribute)).toCharArray();
        tempNumberX = numberX + 22;
        for (char c : statValueChar) {
            int[] numberPositionCoordinates = selectDigit(Integer.parseInt(String.valueOf(c)), numberY);
            context.blit(RenderPipelines.GUI_TEXTURED, BACKGROUND, tempNumberX, numberY, numberPositionCoordinates[0], numberPositionCoordinates[1], numberWidth, numberHeight, 512, 256);
            tempNumberX += 11;
        }
    }


    private void drawStatValue(float currentAttribute, float maxAttribute, int numberX, int numberY, GuiGraphicsExtractor context) {
        char[] statValueChar;
        int tempNumberX = numberX;

        statValueChar = String.valueOf((int)currentAttribute).toCharArray();
        for (int i = statValueChar.length - 1; i >= 0; i--) {
            int[] numberPositionCoordinates = selectDigit(Integer.parseInt(String.valueOf(statValueChar[i])), numberY);
            context.blit(RenderPipelines.GUI_TEXTURED, BACKGROUND, tempNumberX, numberY, numberPositionCoordinates[0], numberPositionCoordinates[1], numberWidth, numberHeight, 512, 256);
            tempNumberX -= 11;
        }

        statValueChar = String.valueOf((int)maxAttribute).toCharArray();
        tempNumberX = numberX + 22;
        for (char c : statValueChar) {
            int[] numberPositionCoordinates = selectDigit(Integer.parseInt(String.valueOf(c)), numberY);
            context.blit(RenderPipelines.GUI_TEXTURED, BACKGROUND, tempNumberX, numberY, numberPositionCoordinates[0], numberPositionCoordinates[1], numberWidth, numberHeight, 512, 256);
            tempNumberX += 11;
        }
    }

    private void drawStatValue(int statValue, int numberY, GuiGraphicsExtractor context) {
        char[] statValueChar = String.valueOf(statValue).toCharArray();
        int numberX = statValueChar.length == 1 ? width / 2 - 75 : width / 2 - 81;
        for (char c : statValueChar) {
            int[] numberPositionCoordinates = selectDigit(Integer.parseInt(String.valueOf(c)), numberY);
            context.blit(RenderPipelines.GUI_TEXTURED, BACKGROUND, numberX, numberY, numberPositionCoordinates[0], numberPositionCoordinates[1], numberWidth, numberHeight, 512, 256);
            numberX += 11;
        }
    }

    private void drawActionPoints(GuiGraphicsExtractor context) {
        if (attributesContainer.getPrimaryActions() > 0) {
            context.blit(RenderPipelines.GUI_TEXTURED, BACKGROUND, width / 2 + 31, height / 2 - 77, 352, 27, 21, 20, 512, 256);
        }
        if (attributesContainer.getSecondaryActions() > 0) {
            context.blit(RenderPipelines.GUI_TEXTURED, BACKGROUND, width / 2 + 37, height / 2 - 65, 375, 39, 9, 8, 512, 256);
        }
    }

    private int[] selectDigit(int number, int numberY) {
        int u = 394;
        int v = 83;

        u = switch (number) {
            case 0 -> 394;
            case 1 -> 405;
            case 2 -> 416;
            case 3 -> 427;
            case 4 -> 438;
            case 5 -> 449;
            case 6 -> 460;
            case 7 -> 471;
            case 8 -> 482;
            case 9 -> 493;
            default -> u;
        };

        if (statsButtonSelector.getSelectedButton() != null) {
            if (statsButtonSelector.getSelectedButton().getY() < numberY &&
                    statsButtonSelector.getSelectedButton().getY() + 22 > numberY) {
                v = 225;
            }
        }
        return new int[]{u, v};
    }

    /**
     * Inner class for managing selected stat button state.
     */
    private class StatsButtonSelector {
        private Button selectedButton;
        private StrictStats selectedStat;

        StatsButtonSelector() {
            selectedButton = null;
            selectedStat = null;
        }

        public void setSelectedButton(Button selectedButton, StrictStats selectedStat) {
            if (this.selectedButton == selectedButton) {
                this.selectedButton = null;
                this.selectedStat = null;
            } else {
                this.selectedButton = selectedButton;
                this.selectedStat = selectedStat;
            }
        }

        public Button getSelectedButton() {
            return this.selectedButton;
        }

        public StrictStats getSelectedStat() {
            return this.selectedStat;
        }
    }
}