package ru.toxic_dev.mixin.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.toxic_dev.lighter.HighlightTargetStateAccessor;
import ru.toxic_dev.lighter.TargetHighlightClient;


@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin<
        T extends LivingEntity,
        S extends LivingEntityRenderState,
        M extends EntityModel<? super S>> {


    @Inject(method = "extractRenderState", at = @At("TAIL"))
    @Unique
    private void fhl$captureHighlightState(T entity, S state, float partialTicks, CallbackInfo ci) {
        ((HighlightTargetStateAccessor) state).fhl$setHighlightTarget(
                TargetHighlightClient.isHighlightTarget(entity.getUUID()));
    }


    @Inject(method = "getModelTint", at = @At("RETURN"), cancellable = true)
    @Unique
    private void fhl$applyHighlightTint(S state, CallbackInfoReturnable<Integer> cir) {
        if (((HighlightTargetStateAccessor) state).fhl$isHighlightTarget()) {
            cir.setReturnValue(TargetHighlightClient.getHighlightColor());
        }
    }
}
