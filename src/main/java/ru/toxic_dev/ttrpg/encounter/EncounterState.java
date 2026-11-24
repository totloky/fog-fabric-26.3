package ru.toxic_dev.ttrpg.encounter;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

/**
 * Enum representing the different states an encounter can be in.
 * The encounter can be waiting for players to make various types of rolls.
 */
public enum EncounterState {

    /**
     * Encounter has been created, but not yet started.
     */
    POPULATING,

    /**
     * Normal turn-based gameplay, no pending rolls.
     */
    NORMAL,

    /**
     * Waiting for one or more players to roll initiative.
     */
    WAITING_FOR_INITIATIVE,

    /**
     * Waiting for queue sort to start the encounter.
     */
    WAITING_FOR_START,

    /**
     * Waiting for one or more players to make a saving throw.
     */
    WAITING_FOR_SAVING_THROW,

    /**
     * Waiting for one or more players to make an ability/skill check.
     */
    WAITING_FOR_ABILITY_CHECK,

    /**
     * Waiting for one or more players to make an attack roll.
     */
    WAITING_FOR_ATTACK;

    /**
     * StreamCodec for serializing EncounterState to/from network buffers.
     */
    public static final StreamCodec<FriendlyByteBuf, EncounterState> STREAM_CODEC =
            StreamCodec.of(
                    (buf, state) -> buf.writeUtf(state.name()),
                    buf -> EncounterState.valueOf(buf.readUtf())
            );
}
