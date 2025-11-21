package ru.toxic_dev.gui;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.*;
import net.minecraft.client.gui.widget.*;
import net.minecraft.component.ComponentType;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import ru.toxic_dev.gui.utils.FrsButtonWidget;
import ru.toxic_dev.network.PacketsC2S;
import ru.toxic_dev.ttrpg.FRSAttributes;
import ru.toxic_dev.ttrpg.FRSComponents;
import ru.toxic_dev.ttrpg.Stats;


@Environment(EnvType.CLIENT)
public class CharacterSheetScreen extends Screen {
    private static final Identifier BACKGROUND = Identifier.of("frs:gui/textures/charsheet.png");
    private static PlayerEntity player = MinecraftClient.getInstance().player;

    public CharacterSheetScreen() {
        super(Text.literal("Character sheet"));
    }

    private FrsButtonWidget buttonDice; //109 UP 141 up
    private ButtonWidget buttonCraft; //151 up 183 up
    private ButtonWidget buttonInfo; // 193 up 225 up
    private ButtonWidget buttonPhysique;
    private ButtonWidget buttonFlair;
    private ButtonWidget buttonAgility;
    private ButtonWidget buttonConstitution;
    private ButtonWidget buttonMind;
    private ButtonWidget buttonSpirit;
    private StatsButtonSelector statsButtonSelector = new StatsButtonSelector();
    private final int numberWidth = 11;
    private final int numberHeight = 17;


    @Override
    protected void init() {

        buttonDice = new FrsButtonWidget(
                width/2 + 17,
                height/2 - 19,
                101,
                32,
                Text.literal(""),
                button -> {
                    if (statsButtonSelector.getSelectedStat() != null) PacketsC2S.rollStatC2S(statsButtonSelector.getSelectedStat());
                }
        );

        buttonCraft = ButtonWidget.builder(Text.literal(""), button -> {

                })
                .dimensions(width/2 + 17, height/2 + 23, 101, 32)
                .build();
        buttonInfo = ButtonWidget.builder(Text.literal(""), button -> {

                })
                .dimensions(width/2 + 17, height/2 + 65, 101, 32)
                .build();
        buttonPhysique = ButtonWidget.builder(Text.literal(""), button -> {
                    statsButtonSelector.setSelectedButton(buttonPhysique, Stats.PHYSIQUE);
                })
                .dimensions(width/2 - 83, height/2 - 39, 26, 26)
                .build();
        buttonFlair = ButtonWidget.builder(Text.literal(""), button -> {
                    statsButtonSelector.setSelectedButton(buttonFlair, Stats.FLAIR);
                })
                .dimensions(width/2 - 83, height/2 - 13, 26, 26)
                .build();
        buttonAgility = ButtonWidget.builder(Text.literal(""), button -> {
                    statsButtonSelector.setSelectedButton(buttonAgility, Stats.AGILITY);
                })
                .dimensions(width/2 - 83, height/2 + 13, 26, 26)
                .build();
        buttonConstitution = ButtonWidget.builder(Text.literal(""), button -> {
                    statsButtonSelector.setSelectedButton(buttonConstitution, Stats.CONSTITUTION);
                })
                .dimensions(width/2 - 83, height/2 + 39, 26, 26)
                .build();
        buttonMind = ButtonWidget.builder(Text.literal(""), button -> {
                    statsButtonSelector.setSelectedButton(buttonMind, Stats.MIND);
                })
                .dimensions(width/2 - 83, height/2 + 65, 26, 26)
                .build();
        buttonSpirit = ButtonWidget.builder(Text.literal(""), button -> {
                    statsButtonSelector.setSelectedButton(buttonSpirit, Stats.SPIRIT);
                })
                .dimensions(width/2 - 83, height/2 + 91, 26, 26)
                .build();

        addSelectableChild(buttonDice);
        addSelectableChild(buttonCraft);
        addSelectableChild(buttonInfo);
        addSelectableChild(buttonPhysique);
        addSelectableChild(buttonFlair);
        addSelectableChild(buttonAgility);
        addSelectableChild(buttonConstitution);
        addSelectableChild(buttonMind);
        addSelectableChild(buttonSpirit);
    }

    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        drawBackground(context);

        if (statsButtonSelector.getSelectedButton() != null) {
            drawSelectedButton(context, statsButtonSelector.getSelectedButton());
        }

        drawButtonOutlineIfHoveredOrPressed(context, buttonDice, mouseX, mouseY);
        drawButtonOutlineIfHovered(context, buttonCraft, mouseX, mouseY);
        drawButtonOutlineIfHovered(context, buttonInfo, mouseX, mouseY);
        drawButtonOutlineIfHovered(context, buttonPhysique, mouseX, mouseY);
        drawButtonOutlineIfHovered(context, buttonFlair, mouseX, mouseY);
        drawButtonOutlineIfHovered(context, buttonAgility, mouseX, mouseY);
        drawButtonOutlineIfHovered(context, buttonConstitution, mouseX, mouseY);
        drawButtonOutlineIfHovered(context, buttonMind, mouseX, mouseY);
        drawButtonOutlineIfHovered(context, buttonSpirit, mouseX, mouseY);

        //drawStatValue(EntityAttributes.MAX_HEALTH.value(), EntityAttributes.MAX_HEALTH.value(), width/2 - 58, height/2 - 110, context);
        //drawStatValue(FRSAttributes.CURRENT_WEIGHT, FRSAttributes.MAX_WEIGHT, width/2 + 25, height/2 - 110, context);
        //drawStatValue(FRSAttributes.CURRENT_MANA, FRSAttributes.MAX_MANA, width/2 -58, height/2 - 76, context);
        drawStatValue(FRSComponents.PHYSIQUE, height/2 - 34, context);
        drawStatValue(FRSComponents.FLAIR, height/2 - 8, context);
        drawStatValue(FRSComponents.AGILITY, height/2 + 18, context);
        drawStatValue(FRSComponents.CONSTITUTION, height/2 + 44, context);
        drawStatValue(FRSComponents.MIND, height/2 + 70, context);
        drawStatValue(FRSComponents.SPIRIT, height/2 + 96, context);

        //drawActionPoints(context);
    }



    private void drawButtonOutlineIfHovered(DrawContext context, ButtonWidget widget, int mouseX, int mouseY) {
        if (widget.isMouseOver(mouseX, mouseY)) {
            int u = 349;
            int v = 52;
            if (widget.equals(buttonDice)) {
                u = 296;
                v = 109;
            } else if (widget.equals(buttonCraft)) {
                u = 296;
                v = 151;
            }  else if (widget.equals(buttonInfo)) {
                u = 296;
                v = 193;
            }

            context.drawTexture(RenderPipelines.GUI_TEXTURED, BACKGROUND, widget.getX(), widget.getY(), u, v, widget.getWidth(), widget.getHeight(), 512, 256);
        }
    }

    private void drawButtonOutlineIfHoveredOrPressed(DrawContext context, FrsButtonWidget widget, int mouseX, int mouseY) {
        if (widget.isMouseOver(mouseX, mouseY) || widget.isPressed()) {
            int u = 296;
            int v = 109;

            if (widget.isPressed()) {
                u = 401;
            }

            context.drawTexture(RenderPipelines.GUI_TEXTURED, BACKGROUND, widget.getX(), widget.getY(), u, v, widget.getWidth(), widget.getHeight(), 512, 256);
        }
    }

    private void drawBackground(DrawContext context) {
        context.drawTexture(RenderPipelines.GUI_TEXTURED, BACKGROUND, width/2 - 128, height/2 - 128, 0, 0, 256, 256, 512, 256);
    }

    private void drawSelectedButton(DrawContext context, ButtonWidget widget) {
        context.drawTexture(RenderPipelines.GUI_TEXTURED, BACKGROUND, widget.getX(), widget.getY(), 349, 0, widget.getWidth(), widget.getHeight(), 512, 256);
    }

    private void drawStatValue(EntityAttribute currentAttribute, EntityAttribute maxAttribute, int numberX, int numberY, DrawContext context) { // Stats currentStat
        char[] statValueChar;
        int tempNumberX = numberX;

        if (maxAttribute == EntityAttributes.MAX_HEALTH) {
            statValueChar = String.valueOf((int) player.getHealth()).toCharArray();
        } else {
            statValueChar = String.valueOf((int) player.getAttributeValue(RegistryEntry.of(currentAttribute))).toCharArray();
        }
        for (int i = statValueChar.length-1; i >= 0; i--) {
            int[] numberPositionCoordinates = selectDigit(Integer.parseInt(String.valueOf(statValueChar[i])), numberY);
            context.drawTexture(RenderPipelines.GUI_TEXTURED, BACKGROUND, tempNumberX, numberY, numberPositionCoordinates[0], numberPositionCoordinates[1], numberWidth, numberHeight, 512, 256);
            tempNumberX -= 11;
        }
        statValueChar = String.valueOf((int) player.getAttributeValue(RegistryEntry.of(maxAttribute))).toCharArray();
        tempNumberX = numberX + 22;
        for (char c : statValueChar) {
            int[] numberPositionCoordinates = selectDigit(Integer.parseInt(String.valueOf(c)), numberY);
            context.drawTexture(RenderPipelines.GUI_TEXTURED, BACKGROUND, tempNumberX, numberY, numberPositionCoordinates[0], numberPositionCoordinates[1], numberWidth, numberHeight, 512, 256);
            tempNumberX += 11;
        }
    }

    private void drawStatValue(ComponentType<Integer> componentType, int numberY, DrawContext context) {
        char[] statValueChar = String.valueOf((int) player.get(componentType)).toCharArray();
        int numberX = statValueChar.length == 1 ? width/2 - 75 : width/2 - 81;
        for (char c : statValueChar) {
            int[] numberPositionCoordinates = selectDigit(Integer.parseInt(String.valueOf(c)), numberY);
            context.drawTexture(RenderPipelines.GUI_TEXTURED, BACKGROUND, numberX, numberY, numberPositionCoordinates[0], numberPositionCoordinates[1], numberWidth, numberHeight, 512, 256);
            numberX += 11;
        }
    }

    private void drawActionPoints(DrawContext context) {
        if ((int) player.getAttributeValue(RegistryEntry.of(FRSAttributes.ACTION_PRIMARY)) > 0) {
            context.drawTexture(RenderPipelines.GUI_TEXTURED, BACKGROUND, width/2 + 31, height/2 - 77, 352, 27, 21, 20, 512, 256);
        }
        if ((int) player.getAttributeValue(RegistryEntry.of(FRSAttributes.ACTION_SECONDARY)) > 0) {
            context.drawTexture(RenderPipelines.GUI_TEXTURED, BACKGROUND, width/2 + 37, height/2 - 65, 375, 39, 9, 8, 512, 256);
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

        return new int[]{u,v};
    }


    private class StatsButtonSelector {
        private ButtonWidget selectedButton;
        private Stats selectedStat;

        StatsButtonSelector() {
            selectedButton = null;
            selectedStat = null;
        }

        public void setSelectedButton(ButtonWidget selectedButton, Stats selectedStat) {
            if (this.selectedButton == selectedButton) {
                this.selectedButton = null;
                this.selectedStat = null;
            } else {
                this.selectedButton = selectedButton;
                this.selectedStat = selectedStat;
            }
        }

        public ButtonWidget getSelectedButton() {
            return this.selectedButton;
        }

        public Stats getSelectedStat() {return this.selectedStat;}
    }
}