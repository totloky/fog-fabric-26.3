package ru.toxic_dev.ttrpg;

import net.minecraft.entity.player.PlayerEntity;

public class PlayerAttributesAccessor {
    public static FRSAttributesContainer getAttributes(PlayerEntity player) {
        return ((FRSAttributesAccessor) player).frs$getAttributes();
    }

    public static void setAttributes(PlayerEntity player, FRSAttributesContainer attributes) {
        ((FRSAttributesAccessor) player).frs$setAttributes(attributes);
    }
}
