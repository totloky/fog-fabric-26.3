package ru.toxic_dev.network.common.payloads.client;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import ru.toxic_dev.network.common.NetworkConstants;

/**
 * Client-to-server payload for sending a chat message.
 * Contains all necessary information for message routing and display.
 *
 * @param playerDisplayName the display name of the player sending the message
 * @param content the actual message content/text
 * @param channelIndex the index of the chat channel (COMMON, GM, OOC, ACTION)
 * @param volumeIndex the index of the chat volume (SPEECH, WHISPER, LOUD, YELL, etc.)
 */
public record ChatMessagePayloadC2S(String playerDisplayName, String content, int channelIndex, int volumeIndex) implements CustomPacketPayload {

    public static final Type<ChatMessagePayloadC2S> TYPE = new Type<>(NetworkConstants.CHAT_MESSAGE);

    public static final StreamCodec<RegistryFriendlyByteBuf, ChatMessagePayloadC2S> STREAM_CODEC =
            StreamCodec.of(
                    (buf, payload) -> {
                        buf.writeUtf(payload.playerDisplayName());
                        buf.writeUtf(payload.content());
                        buf.writeInt(payload.channelIndex());
                        buf.writeInt(payload.volumeIndex());
                    },
                    buf -> new ChatMessagePayloadC2S(
                            buf.readUtf(),
                            buf.readUtf(),
                            buf.readInt(),
                            buf.readInt()
                    )
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}