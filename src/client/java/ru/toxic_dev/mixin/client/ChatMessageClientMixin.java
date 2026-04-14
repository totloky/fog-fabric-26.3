package ru.toxic_dev.mixin.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.toxic_dev.network.PacketsC2S;

/**
 * Mixin that intercepts chat messages before they are sent to the server.
 * Redirects chat messages to custom packet handling system for FRS chat features.
 */
@Mixin(value = ClientPacketListener.class)
public class ChatMessageClientMixin {

	/**
	 * Intercepts the sendChatMessage method and redirects it to the custom packet system.
	 * Cancels the original message sending to prevent duplicate messages.
	 *
	 * @param content the chat message content
	 * @param info the callback information for cancelling the original method
	 */
	@Inject(method = "sendChat", at = @At("HEAD"), cancellable = true)
	private void init(String content, CallbackInfo info) {
		PacketsC2S.sendChatMessageC2S(Minecraft.getInstance().player, content);
		info.cancel();
	}
}