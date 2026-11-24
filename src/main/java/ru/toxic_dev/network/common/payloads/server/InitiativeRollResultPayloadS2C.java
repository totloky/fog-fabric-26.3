package ru.toxic_dev.network.common.payloads.server;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import ru.toxic_dev.network.common.NetworkConstants;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Server-to-client payload for sending initiative roll results to the GM.
 * Contains a map of entity UUIDs to their initiative roll values.
 *
 * @param encounterUUID the UUID of the encounter
 * @param initiativeRolls a map of entity UUIDs to their initiative values
 */
public record InitiativeRollResultPayloadS2C(UUID encounterUUID, Map<UUID, Integer> initiativeRolls) implements CustomPacketPayload {

    public static final Type<InitiativeRollResultPayloadS2C> TYPE = new Type<>(NetworkConstants.ENCOUNTER_S2C_INITIATIVE_RESULT);

    public static final StreamCodec<RegistryFriendlyByteBuf, InitiativeRollResultPayloadS2C> STREAM_CODEC =
            StreamCodec.of(
                    (buf, payload) -> {
                        buf.writeUUID(payload.encounterUUID());
                        buf.writeInt(payload.initiativeRolls().size());
                        for (Map.Entry<UUID, Integer> entry : payload.initiativeRolls().entrySet()) {
                            buf.writeUUID(entry.getKey());
                            buf.writeInt(entry.getValue());
                        }
                    },
                    buf -> {
                        UUID encounterUUID = buf.readUUID();
                        int size = buf.readInt();
                        Map<UUID, Integer> initiativeRolls = new HashMap<>();
                        for (int i = 0; i < size; i++) {
                            UUID entityUuid = buf.readUUID();
                            int initiativeValue = buf.readInt();
                            initiativeRolls.put(entityUuid, initiativeValue);
                        }
                        return new InitiativeRollResultPayloadS2C(encounterUUID, initiativeRolls);
                    }
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
