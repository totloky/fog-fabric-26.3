package ru.toxic_dev.ttrpg.abilities;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import ru.toxic_dev.ttrpg.ActionTypes;
import ru.toxic_dev.ttrpg.DefenseType;

import java.util.ArrayList;

/**
 * Represents a magical or special ability that can be used by entities.
 * Contains ability properties such as name, target shape, formula, range, cooldown, cost, and defense type.
 */
public class Ability {
    private String name;
    private AbilityShape abilityTarget;
    private String formula;
    private String damageFormula;
    private float range;
    private float cooldown;
    private float current_cooldown;
    private float radius;
    private ActionTypes actionType;
    private AbilitiesTypes type;
    private AbilityCost cost;
    private DefenseType defenseType;

    /**
     * Constructs an Ability with the specified properties.
     *
     * @param name the ability name
     * @param abilityTarget the target shape (directed, area, etc.)
     * @param actionType the action type required to use this ability
     * @param formula the damage/effect formula
     * @param range the ability range
     * @param cooldown the cooldown duration
     * @param radius the effect radius
     * @param type the ability type
     * @param cost the mana or resource cost
     * @param defenseType the type of defense required against this ability
     */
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
            @JsonProperty("cost") AbilityCost cost,
            @JsonProperty("defenseType") DefenseType defenseType) {
        this.name = name;
        this.abilityTarget = abilityTarget;
        this.actionType = actionType;
        this.formula = formula;
        this.range = range;
        this.cooldown = cooldown;
        this.radius = radius;
        this.type = type;
        this.cost = cost;
        this.defenseType = defenseType != null ? defenseType : DefenseType.DEFENCE;
    }

    /**
     * Returns the target shape of this ability.
     *
     * @return the AbilityShape
     */
    public AbilityShape abilityTarget() {
        return abilityTarget;
    }

    /**
     * Returns the range of this ability.
     *
     * @return the range in blocks
     */
    public float range() {
        return range;
    }

    /**
     * Returns the cooldown duration of this ability.
     *
     * @return the cooldown duration
     */
    public float cooldown() {
        return cooldown;
    }

    /**
     * Returns the effect radius of this ability.
     *
     * @return the radius in blocks
     */
    public float radius() {
        return radius;
    }

    /**
     * Returns the name of this ability.
     *
     * @return the ability name
     */
    public String name() {
        return name;
    }

    /**
     * Returns the formula for calculating damage or effects.
     *
     * @return the formula string
     */
    public String formula() {
        return formula;
    }

    /**
     * Returns the action type required to use this ability.
     *
     * @return the ActionTypes
     */
    public ActionTypes actionType() {
        return actionType;
    }

    /**
     * Returns the type classification of this ability.
     *
     * @return the AbilitiesTypes
     */
    public AbilitiesTypes type() {
        return type;
    }

    /**
     * Returns the cost of using this ability.
     *
     * @return the AbilityCost
     */
    public AbilityCost cost() {
        return cost;
    }

    /**
     * Returns the defense type required against this ability.
     *
     * @return the DefenseType
     */
    public DefenseType defenseType() {
        return defenseType;
    }

    /**
     * Sets the action type for this ability.
     *
     * @param actionType the new ActionTypes
     */
    public void setActionType(ActionTypes actionType) {
        this.actionType = actionType;
    }

    /**
     * Checks if this ability is equal to another object.
     *
     * @param o the object to compare
     * @return true if equal, false otherwise
     */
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

    /**
     * StreamCodec for serializing Ability objects to/from byte buffers.
     */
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
                        buf.writeEnum(ability.defenseType());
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
                            AbilityCost.STREAM_CODEC.decode(buf),
                            buf.readEnum(DefenseType.class)
                    )

            );

    /**
     * StreamCodec for serializing lists of Ability objects.
     */
    public static final StreamCodec<FriendlyByteBuf, ArrayList<Ability>> ABILITY_LIST_CODEC =
            ByteBufCodecs.collection(
                    ArrayList::new,
                    Ability.ABILITY_CODEC
            );

    /**
     * Codec for JSON serialization/deserialization of Ability objects.
     */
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
                    AbilityCost.CODEC.fieldOf("cost").forGetter(Ability::cost),
                    DefenseType.CODEC.optionalFieldOf("defenseType", DefenseType.DEFENCE).forGetter(Ability::defenseType)
            ).apply(builder, Ability::new)
    );
}
