package ru.toxic_dev.ttrpg.attributes;

import net.minecraft.entity.player.PlayerEntity;

public class PlayerFrsAttributesAccessor {
    public static FrsAttributesContainer getAttributes(PlayerEntity player) {
        return ((FrsAttributesAccessor) player).frs$getAttributes();
    }

    public static void setAttributes(PlayerEntity player, FrsAttributesContainer attributes) {
        ((FrsAttributesAccessor) player).frs$setAttributes(attributes);
    }
}
