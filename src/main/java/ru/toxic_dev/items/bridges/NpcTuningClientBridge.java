package ru.toxic_dev.items.bridges;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;

public interface NpcTuningClientBridge {
    InteractionResult openScreen(Player user, InteractionHand hand);
    NpcTuningClientBridge NOOP = (user, hand) -> InteractionResult.SUCCESS;
}
