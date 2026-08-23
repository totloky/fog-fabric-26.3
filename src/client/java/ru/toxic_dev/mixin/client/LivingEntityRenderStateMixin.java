package ru.toxic_dev.mixin.client;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import ru.toxic_dev.lighter.HighlightTargetStateAccessor;

@Mixin(LivingEntityRenderState.class)
public abstract class LivingEntityRenderStateMixin implements HighlightTargetStateAccessor {

    @Unique
    private boolean fhl$highlightTarget = false;

    @Override
    public boolean fhl$isHighlightTarget() {
        return this.fhl$highlightTarget;
    }

    @Override
    public void fhl$setHighlightTarget(boolean value) {
        this.fhl$highlightTarget = value;
    }
}
