package ru.toxic_dev.ttrpg.abilities;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.player.Player;
import ru.toxic_dev.ttrpg.attributes.AttributesContainer;
import ru.toxic_dev.ttrpg.attributes.FrsAttributesManager;

import java.util.EnumMap;
import java.util.Map;

/**
 * Represents the resource cost of using an ability.
 * Includes action point cost and mana costs for different magic types.
 */
public class AbilityCost {
    private final float actions;
    private final EnumMap<MagicTypes, Float> manaCost;

    /**
     * Constructs an AbilityCost from JSON properties.
     *
     * @param primaryActions the primary action point cost
     * @param secondaryActions the secondary action point cost (unused)
     * @param manaCost the mana cost map by magic type
     */
    @JsonCreator
    private AbilityCost(
            @JsonProperty("primaryActions") float primaryActions,
            @JsonProperty("secondaryActions") float secondaryActions,
            @JsonProperty("manaCost") EnumMap<MagicTypes, Float> manaCost) {
        this.actions = primaryActions;
        this.manaCost = manaCost != null ? manaCost : new EnumMap<>(MagicTypes.class);
    }

    /**
     * Constructs an AbilityCost from a builder.
     *
     * @param builder the builder containing cost values
     */
    private AbilityCost(Builder builder) {
        this.actions = builder.actions;
        this.manaCost = builder.manaCost;
    }

    /**
     * Attempts to consume the required resources to use this ability.
     *
     * @param container the attributes container to check resources from
     * @param player the player using the ability
     * @return true if the ability was used successfully, false if resources were insufficient
     */
    public boolean attemptToUse(AttributesContainer container, Player player) {
        if (!hasEnoughActions(container) && hasEnoughMana(container)) {
            return false;
        }

        boolean primaryConsumed = FrsAttributesManager.consumeActionPoint(player, this.actions);

        if (primaryConsumed) {
            FrsAttributesManager.burnMovementPoints(player);
        }

        return true;
    }

    /**
     * Checks if the entity has enough action points.
     *
     * @param container the attributes container
     * @return true if action points are sufficient
     */
    private boolean hasEnoughActions(AttributesContainer container) {
        return actions <= container.getEncounterData().getActions();
    }

    /**
     * Checks if the entity has enough mana for all required magic types.
     *
     * @param container the attributes container
     * @return true if mana is sufficient for all types
     */
    private boolean hasEnoughMana(AttributesContainer container) {
        for (Map.Entry<MagicTypes, Float> entry : manaCost.entrySet()) {
            MagicTypes magicType = entry.getKey();
            float cost = entry.getValue();
            if (cost > container.getMana().getSpecifiedMana(magicType).getCurrentMana()) {
                return false;
            }
        }
        return true;
    }

    /**
     * Returns the action point cost.
     *
     * @return the action cost
     */
    public float getActions() { return actions; }
    /**
     * Returns the mana cost map by magic type.
     *
     * @return the mana cost map
     */
    public EnumMap<MagicTypes, Float> getManaCost() { return manaCost; }

    /**
     * Builder class for constructing AbilityCost instances.
     */
    public static class Builder {
        private float actions = 0;
        private EnumMap<MagicTypes, Float> manaCost;


        /**
         * Creates a new Builder with default values.
         */
        public Builder() {

        }

        /**
         * Sets the action point cost.
         *
         * @param actions the action cost
         * @return this builder
         */
        public AbilityCost.Builder actionsCost(float actions) {
            this.actions = actions;
            return this;
        }

        /**
         * Sets the mana cost map.
         *
         * @param manaCost the mana cost map by magic type
         * @return this builder
         */
        public AbilityCost.Builder manaCost(EnumMap<MagicTypes, Float> manaCost) {
            this.manaCost = manaCost;
            return this;
        }


        /**
         * Builds the AbilityCost.
         *
         * @return the constructed AbilityCost
         */
        public AbilityCost build() {
            return new AbilityCost(this);
        }
    }

    /**
     * Codec for serializing mana cost maps.
     */
    public static final Codec<EnumMap<MagicTypes, Float>> MANA_COST_CODEC =
            Codec.unboundedMap(MagicTypes.CODEC, Codec.FLOAT)
                    .xmap(
                            map -> {
                                EnumMap<MagicTypes, Float> enumMap = new EnumMap<>(MagicTypes.class);
                                enumMap.putAll(map);
                                return enumMap;
                            },
                            enumMap -> enumMap
                    );

    /**
     * Codec for JSON serialization/deserialization of AbilityCost.
     */
    public static final Codec<AbilityCost> CODEC = RecordCodecBuilder.create(builder ->
            builder.group(
                    Codec.FLOAT.optionalFieldOf("actions", 0f).forGetter(AbilityCost::getActions),
                    MANA_COST_CODEC.optionalFieldOf("manaCost", new EnumMap<>(MagicTypes.class))
                            .forGetter(AbilityCost::getManaCost)
            ).apply(builder, (actions, mana) ->
                    new Builder()
                            .actionsCost(actions)
                            .manaCost(mana)
                            .build()
            )
    );

    /**
     * StreamCodec for network transmission of AbilityCost.
     */
    public static final StreamCodec<FriendlyByteBuf, AbilityCost> STREAM_CODEC =
            StreamCodec.of(
                    (buf, cost) -> {
                        buf.writeFloat(cost.getActions());
                        EnumMap<MagicTypes, Float> mana = cost.getManaCost();
                        buf.writeVarInt(mana.size());
                        mana.forEach((type, value) -> {
                            buf.writeEnum(type);
                            buf.writeFloat(value);
                        });
                    },
                    buf -> {
                        float actions = buf.readFloat();
                        int size = buf.readVarInt();
                        EnumMap<MagicTypes, Float> mana = new EnumMap<>(MagicTypes.class);
                        for (int i = 0; i < size; i++) {
                            mana.put(buf.readEnum(MagicTypes.class), buf.readFloat());
                        }
                        return new Builder()
                                .actionsCost(actions)
                                .manaCost(mana)
                                .build();
                    }
            );
}
