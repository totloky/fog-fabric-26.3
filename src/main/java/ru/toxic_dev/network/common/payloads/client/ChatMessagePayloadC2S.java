package ru.toxic_dev.network.common.payloads.client;

import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import ru.toxic_dev.network.common.NetworkConstants;


public record ChatMessagePayloadC2S(String playerDisplayName, String content, int channelIndex, int volumeIndex) implements CustomPayload {
    public static final CustomPayload.Id<ChatMessagePayloadC2S> ID =
            new CustomPayload.Id<>(NetworkConstants.CHAT_MESSAGE);

    public static final PacketCodec<PacketByteBuf, ChatMessagePayloadC2S> CODEC =
            PacketCodec.of(
                    (payload, buf) -> {
                        buf.writeString(payload.content());
                        buf.writeString(payload.playerDisplayName());
                        buf.writeInt(payload.channelIndex);
                        buf.writeInt(payload.volumeIndex);
                    },
                    buf -> new ChatMessagePayloadC2S(
                            buf.readString(),
                            buf.readString(),
                            buf.readInt(),
                            buf.readInt()
                    )
            );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
