package ru.toxic_dev.ttrpg.abilities;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.google.gson.Gson;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import ru.toxic_dev.ttrpg.ActionTypes;

import java.util.ArrayList;

public class Ability {
    private String name;
    private AbilityShape abilityTarget;
    private String formula;
    private float range;
    private float cooldown;
    private float current_cooldown;
    private float radius;
    private ActionTypes actionType;
    private AbilitiesTypes type;
    private AbilityCost cost;

    @JsonCreator
    public Ability(
            @JsonProperty("name") String name,
            @JsonProperty("abilityTarget") AbilityShape abilityTarget,
            @JsonProperty("actionType") ActionTypes actionType,
            @JsonProperty("formula") String formula,
            @JsonProperty("range") float range,
            @JsonProperty("cooldown") float cooldown,
            @JsonProperty("radius") float radius,
            @JsonProperty("type") AbilitiesTypes type,
            @JsonProperty("cost") AbilityCost cost) {
        this.name = name;
        this.abilityTarget = abilityTarget;
        this.actionType = actionType;
        this.formula = formula;
        this.range = range;
        this.cooldown = cooldown;
        this.radius = radius;
        this.type = type;
        this.cost = cost;
    }

    public AbilityShape abilityTarget() {
        return abilityTarget;
    }

    public float range() {
        return range;
    }

    public float cooldown() {
        return cooldown;
    }

    public float radius() {
        return radius;
    }

    public String name() {
        return name;
    }

    public String formula() {
        return formula;
    }

    public ActionTypes actionType() {
        return actionType;
    }

    public AbilitiesTypes type() {
        return type;
    }

    public AbilityCost cost() {
        return cost;
    }

    public void setActionType(ActionTypes actionType) {
        this.actionType = actionType;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Ability other)) return false;
        return Float.compare(range, other.range) == 0
                && Float.compare(cooldown, other.cooldown) == 0
                && Float.compare(radius, other.radius) == 0
                && name.equals(other.name)
                && abilityTarget == other.abilityTarget
                && actionType == other.actionType
                && formula.equals(other.formula);
    }

    public static final StreamCodec<FriendlyByteBuf, Ability> ABILITY_CODEC =
            StreamCodec.of(
                    (buf, ability) -> {
                        buf.writeUtf(ability.name());
                        buf.writeEnum(ability.abilityTarget());
                        buf.writeEnum(ability.actionType());
                        buf.writeUtf(ability.formula());
                        buf.writeFloat(ability.range());
                        buf.writeFloat(ability.cooldown());
                        buf.writeFloat(ability.radius());
                        buf.writeEnum(ability.type());
                        AbilityCost.STREAM_CODEC.encode(buf, ability.cost());
                    },
                    buf -> new Ability(
                            buf.readUtf(),
                            buf.readEnum(AbilityShape.class),
                            buf.readEnum(ActionTypes.class),
                            buf.readUtf(),
                            buf.readFloat(),
                            buf.readFloat(),
                            buf.readFloat(),
                            buf.readEnum(AbilitiesTypes.class),
                            AbilityCost.STREAM_CODEC.decode(buf)
                    )

            );

    public static final StreamCodec<FriendlyByteBuf, ArrayList<Ability>> ABILITY_LIST_CODEC =
            ByteBufCodecs.collection(
                    ArrayList::new,
                    Ability.ABILITY_CODEC
            );

    public static final Codec<Ability> CODEC = RecordCodecBuilder.create(builder ->
            builder.group(
                    Codec.STRING.fieldOf("name").forGetter(Ability::name),
                    AbilityShape.CODEC.fieldOf("abilityTarget").forGetter(Ability::abilityTarget),
                    ActionTypes.CODEC.fieldOf("actionType").forGetter(Ability::actionType),
                    Codec.STRING.fieldOf("formula").forGetter(Ability::formula),
                    Codec.FLOAT.fieldOf("range").forGetter(Ability::range),
                    Codec.FLOAT.fieldOf("cooldown").forGetter(Ability::cooldown),
                    Codec.FLOAT.fieldOf("radius").forGetter(Ability::radius),
                    AbilitiesTypes.CODEC.fieldOf("type").forGetter(Ability::type),
                    AbilityCost.CODEC.fieldOf("cost").forGetter(Ability::cost)
            ).apply(builder, Ability::new)
    );
}
