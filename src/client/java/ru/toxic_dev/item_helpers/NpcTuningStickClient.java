package ru.toxic_dev.item_helpers;

import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import ru.toxic_dev.gui.EntityAttributesAssignScreen;
import ru.toxic_dev.items.bridges.NpcTuningClientBridge;
import ru.toxic_dev.network.PacketsC2S;
import ru.toxic_dev.utils.ActionUtil;

public final class NpcTuningStickClient implements NpcTuningClientBridge {

    @Override
    public InteractionResult openScreen(Player user, InteractionHand hand) {
        ActionUtil.raycastEntity(user, 10).ifPresent(entity -> {
                Minecraft.getInstance().setScreenAndShow(
                        new EntityAttributesAssignScreen((LivingEntity) entity, false)
                );
                PacketsC2S.requestEntityAttributesC2S(entity.getUUID());
        });
        return InteractionResult.SUCCESS;
    }
}
