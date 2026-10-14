package ru.toxic_dev.mixin;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(Entity.class)
public abstract class EntityMixin {
    @Inject(method = "getControllingPassenger", at = @At("HEAD"), cancellable = true)
    private void frs$getControllingPassenger(CallbackInfoReturnable<LivingEntity> cir) {
        Entity self = (Entity) (Object) this;
        if (!(self instanceof LivingEntity)) return;
        List<Entity> passengers = self.getPassengers();
        if (passengers.isEmpty()) return;

        Entity first = passengers.getFirst();
        if (first instanceof Player player && player.isCreative()) {
            cir.setReturnValue(player);
        }
    }
}