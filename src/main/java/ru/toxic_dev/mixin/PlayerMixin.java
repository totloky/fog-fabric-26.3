package ru.toxic_dev.mixin;

import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.toxic_dev.ttrpg.attributes.FrsAttributesAccessor;
import ru.toxic_dev.ttrpg.attributes.FrsAttributesContainer;
import ru.toxic_dev.ttrpg.weight.ServerWeightManager;

/**
 * Mixin that adds FRS attributes functionality to Player entities.
 * Implements FrsAttributesAccessor interface to provide attribute storage and retrieval.
 */
@Mixin(Player.class)
public abstract class PlayerMixin implements FrsAttributesAccessor {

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