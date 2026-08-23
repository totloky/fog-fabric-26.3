package ru.toxic_dev.gui;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.PlayerSkin;
import ru.toxic_dev.FrsClient;
import ru.toxic_dev.ttrpg.EncounterClient;
import ru.toxic_dev.ttrpg.attributes.FrsAttributesContainer;
import ru.toxic_dev.ttrpg.attributes.PlayerFrsFieldsAccessor;
import ru.toxic_dev.ttrpg.encounter.EncounterEntityImage;
import ru.toxic_dev.ttrpg.encounter.EncounterEntityTypes;

import java.util.Optional;
import java.util.concurrent.ExecutionException;

/**
 * HUD component that displays the encounter bar showing player and entity icons.
 * Renders bar of encounter participants.
 */
public class EncounterBarHud {

    private static final Identifier HUD_TEXTURE = Identifier.fromNamespaceAndPath("frs", "gui/textures/encounter_hud.png");
    private static final Identifier ENCOUNTER_BAR_ELEMENT_ID = Identifier.fromNamespaceAndPath("frs", "encounter_bar");

    public static void onInitialize() {
        HudElementRegistry.addFirst(
                ENCOUNTER_BAR_ELEMENT_ID,
                EncounterBarHud::renderEncounterBar
        );
    }

    private static void renderEncounterBar(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) return;

        FrsAttributesContainer attributesContainer = PlayerFrsFieldsAccessor.getAttributes(player);
        EncounterClient encounter = FrsClient.CLIENT_ENCOUNTERS.get(attributesContainer.getEncounter());

        if (encounter == null || !attributesContainer.isEncounterInProgress()) {
            return;
        }

        int screenWidth = graphics.guiWidth();

        graphics.blit(RenderPipelines.GUI_TEXTURED, HUD_TEXTURE, screenWidth / 2 - 128, 5, 4, 5, 240, 34, 256, 256);

        int startX = screenWidth / 2 - 124;

        for (int i = 0; i <= 8; i++) {
            graphics.blit(RenderPipelines.GUI_TEXTURED, HUD_TEXTURE, startX, 14, 11, 81, 18, 18, 256, 256);

            int imageIndex = i;
            var entities = encounter.getEncounterEntitiesImages();
            if (!entities.isEmpty()) {
                imageIndex = i % entities.size();
            }

            if (!entities.isEmpty()) {
                EncounterEntityImage image = entities.get(imageIndex);
                if (image.getEntityType().equals(EncounterEntityTypes.PLAYER)) {
                    Entity p = Minecraft.getInstance().level.getEntity(image.getEntityUuid());
                    if (p instanceof Player playerEntity) {
                        renderPlayerHead(graphics, playerEntity, startX + 1, 15, 8);
                    }
                }
            }

            if (i == 8 && entities.size() > 9) {
                graphics.blit(RenderPipelines.GUI_TEXTURED, HUD_TEXTURE, startX + 1, 15, 11, 44, 16, 16, 256, 256);
                return;
            }
            startX += 26;
        }
    }

    private static void renderPlayerHead(GuiGraphicsExtractor graphics, Player player, int x, int y, int size)  {
        Minecraft client = Minecraft.getInstance();
        try {
            Optional<PlayerSkin> playerSkin = client.getSkinManager().get(player.getGameProfile()).get();
            if (playerSkin.isPresent()) {
                Identifier skinTexture = playerSkin.get().body().texturePath();
                graphics.blit(RenderPipelines.GUI_TEXTURED, skinTexture, x, y, size, size, 16, 16, 8, 8, 64, 64);
            }
        } catch (InterruptedException | ExecutionException e) {
            e.printStackTrace();
        }
    }
}