package ru.toxic_dev.gui;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.texture.PlayerSkinProvider;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Identifier;
import ru.toxic_dev.FRSClient;
import ru.toxic_dev.ttrpg.EncounterClient;
import ru.toxic_dev.ttrpg.attributes.FrsAttributesContainer;
import ru.toxic_dev.ttrpg.attributes.PlayerFrsAttributesAccessor;
import ru.toxic_dev.ttrpg.encounter.EncounterEntityImage;
import ru.toxic_dev.ttrpg.encounter.EncounterEntityTypes;

@Environment(EnvType.CLIENT)
public class EncounterBarHud {
    private static final Identifier HUD = Identifier.of("frs","gui/textures/encounter_hud.png");

    public static void initialize() {
        HudRenderCallback.EVENT.register((drawContext, tickDelta) -> {
            renderCustomHud(drawContext);
        });
    }

    private static void renderCustomHud(DrawContext context) {
        PlayerEntity player = MinecraftClient.getInstance().player;
        FrsAttributesContainer attributesContainer = PlayerFrsAttributesAccessor.getAttributes(player);
        EncounterClient encounter = FRSClient.CLIENT_ENCOUNTERS.get(attributesContainer.getEncounter());

        if (encounter == null || !attributesContainer.isEncounterInProgress()) {
            return;
        }

        int width = context.getScaledWindowWidth();

        context.drawTexture(RenderPipelines.GUI_TEXTURED, HUD, width/2 - 128, 5, 4, 5, 240, 34, 256, 256);

        int startX = width/2 - 124;

        for (int i = 0; i <= 8; i++) {
            context.drawTexture(RenderPipelines.GUI_TEXTURED, HUD, startX, 14, 11, 81, 18, 18, 256, 256);
            int imageIndex = encounter.getEncounterEntitiesImages().size()-1 >= i ? i : i % (encounter.getEncounterEntitiesImages().size());

            EncounterEntityImage image = encounter.getEncounterEntitiesImages().get(imageIndex);
            if (image.getEntityType().equals(EncounterEntityTypes.PLAYER)) {
                Entity p = MinecraftClient.getInstance().world.getEntity(image.getEntityUuid());
                if (p instanceof PlayerEntity) {
                    renderPlayerHead(context, (PlayerEntity) p, startX + 1, 15, 8);
                }
            }

            if (i == 8 && encounter.getEncounterEntitiesImages().size() > 9) {
                context.drawTexture(RenderPipelines.GUI_TEXTURED, HUD, startX+1, 15, 11, 44, 16, 16, 256, 256);
                return;
            }
            startX += 26;
        }
    }

    public static void renderPlayerHead(DrawContext context, PlayerEntity player, int x, int y, int size) {
        MinecraftClient client = MinecraftClient.getInstance();
        PlayerSkinProvider skinProvider = client.getSkinProvider();

        skinProvider.fetchSkinTextures(player.getGameProfile()).thenAccept(optional -> optional.ifPresent(skin -> {
            Identifier headTexture = skin.body().texturePath();
            context.drawTexture(RenderPipelines.GUI_TEXTURED, headTexture, x, y, size, size, 16, 16, 8, 8, 64, 64);
        }));
    }
}
