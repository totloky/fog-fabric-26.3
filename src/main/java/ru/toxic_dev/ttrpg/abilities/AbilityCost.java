package ru.toxic_dev.ttrpg.abilities;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.player.Player;
import ru.toxic_dev.ttrpg.attributes.FrsAttributesContainer;
import ru.toxic_dev.ttrpg.attributes.FrsAttributesManager;

import java.util.EnumMap;

public class AbilityCost {
    private final float primaryActions;
    private final float secondaryActions;
    private final EnumMap<MagicTypes, Float> manaCost;

    @JsonCreator
    private AbilityCost(
            @JsonProperty("primaryActions") float primaryActions,
            @JsonProperty("secondaryActions") float secondaryActions,
            @JsonProperty("manaCost") EnumMap<MagicTypes, Float> manaCost) {
        this.primaryActions = primaryActions;
        this.secondaryActions = secondaryActions;
        this.manaCost = manaCost != null ? manaCost : new EnumMap<>(MagicTypes.class);
    }

    private AbilityCost(Builder builder) {
        this.primaryActions = builder.primaryActions;
        this.secondaryActions = builder.secondaryActions;
        this.manaCost = builder.manaCost;
    }

    public boolean attemptToUse(FrsAttributesContainer container, Player player) {
        if (!(hasEnoughPrimaryActions(container)
                && hasEnoughSecondaryActions(container)
                && hasEnoughMana(container))) {
            return false;
        }

        FrsAttributesManager.consumePrimaryPoint(player, this.primaryActions);
        FrsAttributesManager.consumeSecondaryPoint(player, this.secondaryActions);

        return true;
    }

    private boolean hasEnoughPrimaryActions(FrsAttributesContainer container) {
        return primaryActions <= container.getPrimaryActions();
    }

    private boolean hasEnoughSecondaryActions(FrsAttributesContainer container) {
        return secondaryActions <= container.getSecondaryActions();
    }

    private boolean hasEnoughMana(FrsAttributesContainer container) {
        for (var entry : manaCost.entrySet()) {
            MagicTypes magicType = entry.getKey();
            float cost = entry.getValue();
            if (cost > container.getMana().getSpecifiedMana(magicType).getCurrentMana()) {
                return false;
            }
        }
        return true;
    }

    public float getPrimaryActions() { return primaryActions; }
    public float getSecondaryActions() { return secondaryActions; }
    public EnumMap<MagicTypes, Float> getManaCost() { return manaCost; }

    public static class Builder {
        private float primaryActions = 0;
        private float secondaryActions = 0;
        private EnumMap<MagicTypes, Float> manaCost;


        public Builder() {

        }

        public AbilityCost.Builder actionsCost(float primaryActions, float secondaryActions) {
            this.primaryActions = primaryActions;
            this.secondaryActions = secondaryActions;
            return this;
        }

        public AbilityCost.Builder manaCost(EnumMap<MagicTypes, Float> manaCost) {
            this.manaCost = manaCost;
            return this;
        }


        public AbilityCost build() {
            return new AbilityCost(this);
        }
    }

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

    public static final Codec<AbilityCost> CODEC = RecordCodecBuilder.create(builder ->
            builder.group(
                    Codec.FLOAT.optionalFieldOf("primaryActions", 0f).forGetter(AbilityCost::getPrimaryActions),
                    Codec.FLOAT.optionalFieldOf("secondaryActions", 0f).forGetter(AbilityCost::getSecondaryActions),
                    MANA_COST_CODEC.optionalFieldOf("manaCost", new EnumMap<>(MagicTypes.class))
                            .forGetter(AbilityCost::getManaCost)
            ).apply(builder, (primary, secondary, mana) ->
                    new Builder()
                            .actionsCost(primary, secondary)
                            .manaCost(mana)
                            .build()
            )
    );

    public static final StreamCodec<FriendlyByteBuf, AbilityCost> STREAM_CODEC =
            StreamCodec.of(
                    (buf, cost) -> {
                        buf.writeFloat(cost.getPrimaryActions());
                        buf.writeFloat(cost.getSecondaryActions());
                        EnumMap<MagicTypes, Float> mana = cost.getManaCost();
                        buf.writeVarInt(mana.size());
                        mana.forEach((type, value) -> {
                            buf.writeEnum(type);
                            buf.writeFloat(value);
                        });
                    },
                    buf -> {
                        float primary = buf.readFloat();
                        float secondary = buf.readFloat();
                        int size = buf.readVarInt();
                        EnumMap<MagicTypes, Float> mana = new EnumMap<>(MagicTypes.class);
                        for (int i = 0; i < size; i++) {
                            mana.put(buf.readEnum(MagicTypes.class), buf.readFloat());
                        }
                        return new Builder()
                                .actionsCost(primary, secondary)
                                .manaCost(mana)
                                .build();
                    }
            );
}
