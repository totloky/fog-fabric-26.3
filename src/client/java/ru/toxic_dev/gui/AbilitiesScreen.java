package ru.toxic_dev.gui;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import org.jspecify.annotations.NonNull;
import ru.toxic_dev.gui.enums.Icons;
import ru.toxic_dev.gui.enums.ButtonSizes;
import ru.toxic_dev.gui.utils.GuiUtils;
import ru.toxic_dev.network.PacketsC2S;
import ru.toxic_dev.ttrpg.abilities.AbilitiesTypes;
import ru.toxic_dev.ttrpg.abilities.Ability;

import java.util.ArrayList;
import java.util.List;

/**
 * Screen displaying a paginated list of abilities.
 * Shows up to 12 ability buttons per page in a 6x2 grid layout.
 * Provides next/previous page navigation when abilities exceed one page.
 * Supports ability selection with toggle behaviour and three-state rendering.
 */
@Environment(EnvType.CLIENT)
public class AbilitiesScreen extends Screen {
    private Button buttonClose;
    private Button buttonBack;
    private Button buttonSelect;
    private ArrayList<Ability> abilities;
    private static final Identifier BACKGROUND = Identifier.fromNamespaceAndPath("frs", "gui/textures/abilities_list.png");
    private static final Identifier ASSETS = Identifier.fromNamespaceAndPath("frs", "gui/textures/common_assets.png");
    private Button buttonNextPage;
    private Button buttonPreviousPage;
    private List<AbilityButton> abilityButtons = new ArrayList<>();
    private AbilityButtonSelector abilityButtonSelector = new AbilityButtonSelector();
    private int page;
    private boolean showNextPage;
    private boolean showPreviousPage;

    public AbilitiesScreen(@NonNull ArrayList<Ability> abilities) {
        super(Component.literal("Abilities"));
        this.abilities = abilities;
    }

    @Override
    protected void init() {
        buttonClose = Button.builder(Component.literal(""), button -> {
                    this.onClose();
                })
                .bounds(width / 2 + 121, height / 2 - 121, 32, 32)
                .build();

        buttonBack = Button.builder(Component.literal(""), button -> {
                    minecraft.setScreenAndShow(new CharacterSheetScreen());
                })
                .bounds(width / 2 - 153, height / 2 - 121, 32, 32)
                .build();

        buttonSelect = Button.builder(Component.literal(""), button -> {
                    if (minecraft.player.getMainHandItem() != null || abilityButtonSelector.selectedAbility != null) {
                        PacketsC2S.loadAbilityC2S(abilityButtonSelector.selectedAbility);
                    }
                })
                .bounds(width / 2 - 118, height / 2 + 74, 236, 32)
                .build();

        buttonNextPage = Button.builder(Component.literal(""), button -> {
                    page++;
                    updateWidgets();
                })
                .bounds(width / 2 + 95, height / 2 + 58, 18, 10)
                .build();

        buttonPreviousPage = Button.builder(Component.literal(""), button -> {
                    page--;
                    updateWidgets();
                })
                .bounds(width / 2 - 113, height / 2 + 58, 18, 10)
                .build();

        updateWidgets();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
        drawBackground(context);
        drawBackButton(context, buttonBack, mouseX, mouseY);
        drawCloseButton(context, buttonClose, mouseX, mouseY);

        for (AbilityButton button : abilityButtons) {
            button.extractRenderState(context, mouseX, mouseY, delta);
        }

        super.extractRenderState(context, mouseX, mouseY, delta);

        if (showNextPage) {
            drawNextPageButton(context, buttonNextPage);
        }
        if (showPreviousPage) {
            drawPreviousPageButton(context, buttonPreviousPage);
        }

        if (abilityButtonSelector.getSelectedButton() != null) {
            drawSelectButton(context, buttonSelect, mouseX, mouseY);
        }
    }

    private void drawBackground(GuiGraphicsExtractor context) {
        context.blit(RenderPipelines.GUI_TEXTURED, BACKGROUND, width / 2 - 128, height / 2 - 128, 0, 0, 256, 199, 256, 256);
    }

    private void drawSelectButton(GuiGraphicsExtractor context, Button widget, int mouseX, int mouseY) {
        GuiUtils.drawButton(context, widget.getX(), widget.getY(), Icons.CHECK, ButtonSizes.LARGE, widget.isMouseOver(mouseX, mouseY), false);
    }

    private void drawNextPageButton(GuiGraphicsExtractor context, Button widget) {
        context.blit(RenderPipelines.GUI_TEXTURED, ASSETS, widget.getX(), widget.getY(), Icons.FORWARD_ARROW.getU(), Icons.FORWARD_ARROW.getV(), Icons.FORWARD_ARROW.getWidth(), Icons.FORWARD_ARROW.getHeight(), 512, 256);
    }

    private void drawPreviousPageButton(GuiGraphicsExtractor context, Button widget) {
        context.blit(RenderPipelines.GUI_TEXTURED, ASSETS, widget.getX(), widget.getY(), Icons.BACK_ARROW.getU(), Icons.BACK_ARROW.getV(), Icons.BACK_ARROW.getWidth(), Icons.BACK_ARROW.getHeight(), 512, 256);
    }

    private void drawCloseButton(GuiGraphicsExtractor context, Button widget, int mouseX, int mouseY) {
        GuiUtils.drawButton(context, widget.getX(), widget.getY(), Icons.CROSS, ButtonSizes.TINY, widget.isMouseOver(mouseX, mouseY), false);
    }

    private void drawBackButton(GuiGraphicsExtractor context, Button widget, int mouseX, int mouseY) {
        GuiUtils.drawButton(context, widget.getX(), widget.getY(), Icons.BACK_ARROW, ButtonSizes.TINY, widget.isMouseOver(mouseX, mouseY), false);
    }

    protected void updateWidgets() {
        int totalPages = (int) Math.ceil((double) abilities.size() / 12);
        showPreviousPage = page > 0;
        showNextPage = page < totalPages - 1;

        clearWidgets();

        addWidget(buttonClose);
        addWidget(buttonBack);
        if (abilityButtonSelector.getSelectedButton() != null) {
            addWidget(buttonSelect);
        }

        addAbilitiesButtons();
        if (showPreviousPage) {
            addWidget(buttonPreviousPage);
        }
        if (showNextPage) {
            addWidget(buttonNextPage);
        }
    }

    private void addAbilitiesButtons() {
        abilityButtons.clear();
        int start = page * 12;
        int end = Math.min(start + 12, abilities.size());

        for (int i = start; i < end; i++) {
            Ability ability = abilities.get(i);
            int index = i - start;
            int row = index / 2;
            int column = index % 2;

            int x = column == 0  ? width / 2 - 128 + 10 : width / 2 - 128 + 132;
            int y = height / 2 - 128 + 41 + row * 24;

            AbilityButton button = new AbilityButton(x, y, ability,
                    b -> abilityButtonSelector.setSelected((AbilityButton) b));
            abilityButtons.add(button);
            addWidget(button);
        }

        Ability selectedAbility = abilityButtonSelector.getSelectedAbility();
        if (selectedAbility != null) {
            for (AbilityButton button : abilityButtons) {
                if (button.getAbility() == selectedAbility) {
                    abilityButtonSelector.restoreSelected(button);
                    break;
                }
            }
        }
    }

    /**
     * Inner class representing a clickable ability button with custom rendering.
     * Extends {@link Button} to integrate with Minecraft's widget system while
     * providing three-state visual rendering (normal / hover / selected).
     */
    @Environment(EnvType.CLIENT)
    private static class AbilityButton extends Button {
        private final Ability ability;
        private boolean selected;
        private static final Identifier ASSETS =
                Identifier.fromNamespaceAndPath("frs", "gui/textures/common_assets.png");

        AbilityButton(int x, int y, Ability ability, OnPress onPress) {
            super(x, y, 114, 24, Component.empty(), onPress, DEFAULT_NARRATION);
            this.ability = ability;
            this.setTooltip(Tooltip.create(Component.literal(ability.name())));
        }

        public Ability getAbility() {
            return ability;
        }

        public void setSelected(boolean selected) {
            this.selected = selected;
        }

        public boolean isSelected() {
            return selected;
        }

        @Override
        protected void extractContents(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
            int v;
            if (selected) {
                v = 159;
            } else if (isMouseOver(mouseX, mouseY)) {
                v = 135;
            } else {
                v = 111;
            }

            context.blit(RenderPipelines.GUI_TEXTURED, ASSETS,
                    getX(), getY(), 271, v, 114, 24, 512, 256);
            drawText(context);
            drawAbilityOverlays(context, determinateAbilityIcon(ability.type()));
        }

        private void drawText(GuiGraphicsExtractor context) {
            String msg = ability.name();
            int left = this.getX() + 25;
            int right = this.getX() + 108;
            int textWidth = Minecraft.getInstance().font.width(msg);
            int textY = (this.getY() + this.getY() + this.getHeight() - 9) / 2 + 1;
            int textBoxWidth = right - left;
            if (textWidth > textBoxWidth) {
                msg = msg.substring(0, textBoxWidth / 6 - 3) + "...";
            }
            int color;
            if (isSelected()) {
                color = 0xFFC51C;
            } else {
                color = 0xE58E37;
            }

            color = ARGB.color(alpha, color);
            context.centeredText(Minecraft.getInstance().font, msg, (left + right) / 2, textY, color);
        }

        private void drawAbilityOverlays(GuiGraphicsExtractor context, Icons icon) {
            context.blit(RenderPipelines.GUI_TEXTURED, ASSETS, this.getX() + 5, this.getY() + 5, icon.getU(), icon.getV(), icon.getWidth(), icon.getHeight(), 512, 256);
        }

        private Icons determinateAbilityIcon(AbilitiesTypes type) {
            return switch (type) {
                case MAGIC_FIRE -> Icons.MAGIC_FIRE;
                case MAGIC_EARTH -> Icons.MAGIC_EARTH;
                case MAGIC_WATER -> Icons.MAGIC_WATER;
                case MAGIC_AIR -> Icons.MAGIC_AIR;
                case MAGIC_DEATH -> Icons.MAGIC_DEATH;
                case MAGIC_LIFE -> Icons.MAGIC_LIFE;
                case MAGIC_NATURE -> Icons.MAGIC_NATURE;
                case MAGIC_ASTRAL -> Icons.MAGIC_ASTRAL;
                case MAGIC_CHAOS -> Icons.MAGIC_CHAOS;
                case MAGIC_LIGHT -> Icons.MAGIC_LIGHT;
                case MAGIC_DARKNESS -> Icons.MAGIC_DARKNESS;
                case MAGIC_LIGHTNING -> Icons.MAGIC_LIGHTNING;
                case MAGIC_ICE -> Icons.MAGIC_ICE;
                case MAGIC_METAL -> Icons.MAGIC_METAL;
                case MAGIC_BLOOD -> Icons.MAGIC_BLOOD;
            };
        }
    }

    /**
     * Inner class for managing selected ability button state.
     * Toggle behaviour: clicking the already-selected button deselects it.
     * Also manages the visibility of the confirm-select button.
     */
    private class AbilityButtonSelector {
        private AbilityButton selectedButton;
        private Ability selectedAbility;

        AbilityButtonSelector() {
            selectedButton = null;
            selectedAbility = null;
        }

        public void setSelected(AbilityButton button) {
            if (this.selectedButton == button) {
                this.selectedButton.setSelected(false);
                this.selectedButton = null;
                this.selectedAbility = null;
            } else {
                if (this.selectedButton != null) {
                    this.selectedButton.setSelected(false);
                }
                this.selectedButton = button;
                this.selectedButton.setSelected(true);
                this.selectedAbility = button.getAbility();
            }

            if (this.selectedButton != null) {
                if (!children().contains(buttonSelect)) {
                    addWidget(buttonSelect);
                }
            } else {
                if (children().contains(buttonSelect)) {
                    removeWidget(buttonSelect);
                }
            }
        }

        public void restoreSelected(AbilityButton button) {
            this.selectedButton = button;
            button.setSelected(true);
        }

        public AbilityButton getSelectedButton() {
            return this.selectedButton;
        }

        public Ability getSelectedAbility() {
            return this.selectedAbility;
        }
    }
}
