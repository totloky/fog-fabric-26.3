package ru.toxic_dev.mixin;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.toxic_dev.ttrpg.attributes.FrsAttributesAccessor;
import ru.toxic_dev.ttrpg.weight.ServerWeightManager;



@Mixin(ServerPlayer.class)
public abstract class ServerPlayerMixin implements FrsAttributesAccessor {
    @Shadow
    @Final
    private MinecraftServer server;

    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void addWeightToItem(final CallbackInfo ci) {
        if (server.getTickCount()%20 == 0) {
            ServerPlayer player = (ServerPlayer) (Object) this;
            ServerWeightManager.assignWeightEffect(player);
        }
    }
}