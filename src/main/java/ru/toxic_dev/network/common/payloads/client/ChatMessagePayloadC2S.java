package ru.toxic_dev.network.common.payloads.client;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import ru.toxic_dev.chat.enums.ChatChannels;
import ru.toxic_dev.chat.enums.ChatVolumes;
import ru.toxic_dev.network.common.NetworkConstants;

/**
 * Client-to-server payload for sending a chat message.
 * Contains all necessary information for message routing and display.
 *
 * @param playerDisplayName the display name of the player sending the message
 * @param content the actual message content/text
 * @param channel the chat channel (COMMON, GM, OOC, ACTION)
 * @param volume the chat volume (SPEECH, WHISPER, LOUD, YELL, etc.)
 */
public record ChatMessagePayloadC2S(String playerDisplayName, String content, ChatChannels channel, ChatVolumes volume) implements CustomPacketPayload {

    public static final Type<ChatMessagePayloadC2S> TYPE = new Type<>(NetworkConstants.CHAT_MESSAGE);

    public static final StreamCodec<RegistryFriendlyByteBuf, ChatMessagePayloadC2S> STREAM_CODEC =
            StreamCodec.of(
                    (buf, payload) -> {
                        buf.writeUtf(payload.playerDisplayName());
                        buf.writeUtf(payload.content());
                        buf.writeEnum(payload.channel());
                        buf.writeEnum(payload.volume());
                    },
                    buf -> new ChatMessagePayloadC2S(
                            buf.readUtf(),
                            buf.readUtf(),
                            buf.readEnum(ChatChannels.class),
                            buf.readEnum(ChatVolumes.class)
                    )
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}