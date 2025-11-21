package ru.toxic_dev.mixin.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;
import ru.toxic_dev.network.PacketsC2S;


@Mixin(value = ClientPlayNetworkHandler.class)
public class ChatMessageClientMixin {
	@Inject(method = "sendChatMessage", at = @At("HEAD"), cancellable = true, locals = LocalCapture.CAPTURE_FAILHARD)
	private void init(String content, CallbackInfo info) {
		PacketsC2S.sendChatMessageC2S(MinecraftClient.getInstance().player, content);
		info.cancel();
	}
}

