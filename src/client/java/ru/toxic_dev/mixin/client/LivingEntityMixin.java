package ru.toxic_dev.mixin.client;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.toxic_dev.FrsClient;

@Mixin(LivingEntity.class)
public class LivingEntityMixin {
    @Inject(method = "stopRiding", at = @At("HEAD"))
    private void onDismount(CallbackInfo ci) {
        LivingEntity self = (LivingEntity) (Object) this;
        Entity vehicle = self.getVehicle();
        if (vehicle != null) {
            FrsClient.ENTITY_ATTRIBUTES_CACHE = null;
        }
    }
}
