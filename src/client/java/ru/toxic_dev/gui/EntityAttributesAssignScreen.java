package ru.toxic_dev.gui;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import org.jspecify.annotations.NonNull;
import ru.toxic_dev.gui.enums.ButtonSizes;
import ru.toxic_dev.gui.enums.Icons;
import ru.toxic_dev.gui.utils.GuiUtils;
import ru.toxic_dev.network.PacketsC2S;
import ru.toxic_dev.ttrpg.attributes.AttributesContainer;
import ru.toxic_dev.utils.accessors.EntityFieldsAccessorUtil;

/**
 * GUI screen for assigning attributes to entities.
 * Allows GMs to set physique, flair, agility, constitution, mind, and spirit values for entities.
 */
@Environment(EnvType.CLIENT)
public class EntityAttributesAssignScreen extends Screen {
    private static final Identifier BACKGROUND = Identifier.fromNamespaceAndPath("frs", "gui/textures/abilities_list.png");
    private static final Identifier ASSETS = Identifier.fromNamespaceAndPath("frs", "gui/textures/common_assets.png");

    private final LivingEntity entity;
    private AttributesContainer container;

    private Button buttonClose;
    private Button buttonAssign;

    private EditBox physiqueBox;
    private EditBox flairBox;
    private EditBox agilityBox;
    private EditBox constitutionBox;
    private EditBox mindBox;
    private EditBox spiritBox;

    private int physique;
    private int flair;
    private int agility;
    private int constitution;
    private int mind;
    private int spirit;

    private boolean waitingForResponse;

    private int level;

    /**
     * Constructs a new EntityAttributesAssignScreen for the specified entity.
     *
     * @param entity the entity to assign attributes to
     */
    public EntityAttributesAssignScreen(@NonNull LivingEntity entity, boolean waitingForResponse) {
        super(Component.literal("Assign Attributes"));
        this.waitingForResponse = waitingForResponse;
        this.entity = entity;
        this.container = EntityFieldsAccessorUtil.getAttributes(entity);
    }

    /**
     * Initializes the GUI components including stat boxes and buttons.
     */
    @Override
    protected void init() {
        buttonClose = Button.builder(Component.literal(""), button -> this.onClose())
                .bounds(width / 2 + 121, height / 2 - 121, 32, 32)
                .build();

        buttonAssign = Button.builder(Component.literal(""), button -> {
                    assignContainerToEntity();
                })
                .bounds(width / 2 - 118, height / 2 + 74, 236, 32)
                .build();

        this.addWidget(buttonClose);
        this.addWidget(buttonAssign);
        if (waitingForResponse) return;

        // Initialize stat values from container
        if (container != null) {
            physique = container.getPhysique();
            flair = container.getFlair();
            agility = container.getAgility();
            constitution = container.getConstitution();
            mind = container.getMind();
            spirit = container.getSpirit();
        }

        // Create EditBoxes for each stat
        int boxWidth = 30;
        int boxHeight = this.font.lineHeight;
        int startY = height / 2 - 80;
        int statSpacing = 25;

        physiqueBox = createStatBox(width / 2 + 60, startY, boxWidth, boxHeight, String.valueOf(physique));
        flairBox = createStatBox(width / 2 + 60, startY + statSpacing, boxWidth, boxHeight, String.valueOf(flair));
        agilityBox = createStatBox(width / 2 + 60, startY + statSpacing * 2, boxWidth, boxHeight, String.valueOf(agility));
        constitutionBox = createStatBox(width / 2 + 60, startY + statSpacing * 3, boxWidth, boxHeight, String.valueOf(constitution));
        mindBox = createStatBox(width / 2 + 60, startY + statSpacing * 4, boxWidth, boxHeight, String.valueOf(mind));
        spiritBox = createStatBox(width / 2 + 60, startY + statSpacing * 5, boxWidth, boxHeight, String.valueOf(spirit));


        // Add widgets
        this.addWidget(physiqueBox);
        this.addWidget(flairBox);
        this.addWidget(agilityBox);
        this.addWidget(constitutionBox);
        this.addWidget(mindBox);
        this.addWidget(spiritBox);
    }

    /**
     * Renders the GUI screen.
     *
     * @param context the graphics context
     * @param mouseX the mouse X position
     * @param mouseY the mouse Y position
     * @param delta the partial tick delta
     */
    @Override
    public void extractRenderState(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
        //drawBackground(context);
        drawCloseButton(context, buttonClose, mouseX, mouseY);
        if (waitingForResponse) return;
        // Render EditBoxes with standard Minecraft rendering
        physiqueBox.extractRenderState(context, mouseX, mouseY, delta);
        flairBox.extractRenderState(context, mouseX, mouseY, delta);
        agilityBox.extractRenderState(context, mouseX, mouseY, delta);
        constitutionBox.extractRenderState(context, mouseX, mouseY, delta);
        mindBox.extractRenderState(context, mouseX, mouseY, delta);
        spiritBox.extractRenderState(context, mouseX, mouseY, delta);

        super.extractRenderState(context, mouseX, mouseY, delta);

        drawAssignButton(context, buttonAssign, mouseX, mouseY);
    }

    /**
     * Draws the background texture.
     *
     * @param context the graphics context
     */
    private void drawBackground(GuiGraphicsExtractor context) {
        context.blit(RenderPipelines.GUI_TEXTURED, BACKGROUND,
                width / 2 - 128, height / 2 - 128, 0, 0, 256, 199, 256, 256);
    }

    /**
     * Draws the assign button.
     *
     * @param context the graphics context
     * @param widget the button widget
     * @param mouseX the mouse X position
     * @param mouseY the mouse Y position
     */
    private void drawAssignButton(GuiGraphicsExtractor context, Button widget, int mouseX, int mouseY) {
        GuiUtils.drawButton(context, widget.getX(), widget.getY(), Icons.CHECK,
                ButtonSizes.LARGE, widget.isMouseOver(mouseX, mouseY), false);
    }

    /**
     * Draws the close button.
     *
     * @param context the graphics context
     * @param widget the button widget
     * @param mouseX the mouse X position
     * @param mouseY the mouse Y position
     */
    private void drawCloseButton(GuiGraphicsExtractor context, Button widget, int mouseX, int mouseY) {
        GuiUtils.drawButton(context, widget.getX(), widget.getY(), Icons.CROSS,
                ButtonSizes.TINY, widget.isMouseOver(mouseX, mouseY), false);
    }

    /**
     * Creates a text input box for a stat value.
     *
     * @param x the X position
     * @param y the Y position
     * @param width the box width
     * @param height the box height
     * @param defaultValue the default value to display
     * @return the configured EditBox
     */
    private EditBox createStatBox(int x, int y, int width, int height, String defaultValue) {
        EditBox box = new EditBox(this.font, x, y, width, height, Component.literal(""));
        box.setMaxLength(3);
        box.setValue(defaultValue);
        box.moveCursorToStart(false);
        box.setBordered(true);
        box.setVisible(true);
        box.setTextColor(-1);
        return box;
    }



    /**
     * Builds an AttributesContainer from the current GUI values.
     *
     * @return the constructed AttributesContainer
     */
    private AttributesContainer buildContainer() {
        try {
            physique = Integer.parseInt(physiqueBox.getValue());
            flair = Integer.parseInt(flairBox.getValue());
            agility = Integer.parseInt(agilityBox.getValue());
            constitution = Integer.parseInt(constitutionBox.getValue());
            mind = Integer.parseInt(mindBox.getValue());
            spirit = Integer.parseInt(spiritBox.getValue());
        } catch (NumberFormatException e) {
            // Keep current values if parsing fails
        }

        AttributesContainer.Builder builder = new AttributesContainer.Builder();
        builder.stats(physique, flair, agility, constitution, mind, spirit);
        return new AttributesContainer(builder);
    }

    /**
     * Sends the attribute container to the server for assignment to the entity.
     */
    private void assignContainerToEntity() {
        AttributesContainer newContainer = buildContainer();
        PacketsC2S.assignAttributesToEntityC2S(entity.getUUID(), newContainer);
        this.onClose();
    }

    public void updateWithResponse(AttributesContainer container) {
        this.container = container;
        waitingForResponse = false;
        this.rebuildWidgets();
    }
}