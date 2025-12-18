package ru.toxic_dev.mixin;

import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import ru.toxic_dev.ttrpg.FrsAttributesAccessor;
import ru.toxic_dev.ttrpg.FrsAttributesContainer;


@Mixin(PlayerEntity.class)
public abstract class PlayerEntityMixin implements FrsAttributesAccessor {
    @Unique
    private FrsAttributesContainer frs$attributes = new FrsAttributesContainer();

    @Unique
    public FrsAttributesContainer frs$getAttributes() {
        return this.frs$attributes;
    }

    @Unique
    public void frs$setAttributes(FrsAttributesContainer attributes) {
        this.frs$attributes = attributes;
    }
}
