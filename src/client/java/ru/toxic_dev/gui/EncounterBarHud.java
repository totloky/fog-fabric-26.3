package ru.toxic_dev.gui;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import ru.toxic_dev.ttrpg.FrsAttributesContainer;
import ru.toxic_dev.ttrpg.PlayerFrsAttributesAccessor;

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
        if (!attributesContainer.isEncounterActive()) {
            return;
        }

        int width = context.getScaledWindowWidth();
        int height = context.getScaledWindowHeight();

        context.drawTexture(RenderPipelines.GUI_TEXTURED, HUD, width/2 - 128, 5, 4, 5, 248, 37, 256, 256);

        int startX = width/2 - 124;
        for (int i = 0; i <= 8; i++) {
            context.drawTexture(RenderPipelines.GUI_TEXTURED, HUD, startX, 14, 11, 81, 20, 19, 256, 256);
            startX += 26;
        }
    }
}
