package ru.toxic_dev.mixin;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Mob.class)
public abstract class MobMixin {
    @Inject(method = "getControllingPassenger", at = @At("HEAD"), cancellable = true)
    private void frs$getControllingPassenger(CallbackInfoReturnable<LivingEntity> cir) {
        Mob self = (Mob) (Object) this;
        Entity first = self.getFirstPassenger();
        if (first instanceof Player player && player.isCreative()) {
            cir.setReturnValue(player);
        }
    }
}