package ru.toxic_dev.ttrpg.abilities;

import ru.toxic_dev.ttrpg.ActionTypes;
import ru.toxic_dev.ttrpg.DefenseType;

import java.util.EnumMap;

/**
 * Factory class for building Ability objects with a fluent builder pattern.
 */
public class AbilityFactory {
    private String name;
    private AbilityShape type;
    private ActionTypes actionType;
    private String formula;
    private float range;
    private float cooldown;
    private float current_cooldown;
    private float radius;


    /**
     * Constructs an AbilityFactory from a builder.
     *
     * @param builder the builder containing ability properties
     */
    AbilityFactory(Builder builder) {
        this.name = builder.name;
        this.type = builder.type;
        this.actionType = builder.actionType;
        this.formula = builder.formula;
        this.range = builder.range;
        this.cooldown = builder.cooldown;
        this.radius = builder.radius;
    }

    /**
     * Creates an Ability instance with default settings.
     *
     * @return the constructed Ability
     */
    private Ability ability() {
        AbilityCost.Builder builder = new AbilityCost.Builder();
        builder.manaCost(new EnumMap<>(MagicTypes.class));
        return new Ability(name, type, actionType, formula, range, cooldown, radius, AbilitiesTypes.MAGIC_AIR, builder.build(), DefenseType.ABILITY_CHECK);
    }


    /**
     * Builder class for constructing AbilityFactory instances.
     */
    public static class Builder {
        private String name;
        private AbilityShape type;
        private ActionTypes actionType;
        private String formula;
        private float range = 0;
        private float cooldown = 0;
        private float current_cooldown;
        private float radius = 0;


        /**
         * Creates a new Builder with default values.
         */
        public Builder() {

        }

        /**
         * Sets random values (placeholder).
         *
         * @return this builder
         */
        public AbilityFactory.Builder random() {
            return this;
        }

        /**
         * Sets the core ability properties.
         *
         * @param abilityName the ability name
         * @param abilityType the target shape
         * @param actionType the action type
         * @return this builder
         */
        public AbilityFactory.Builder kernel(String abilityName, AbilityShape abilityType, ActionTypes actionType) {
            this.name = abilityName;
            this.type = abilityType;
            this.actionType= actionType;
            return this;
        }

        /**
         * Sets the damage/effect formula.
         *
         * @param formula the formula string
         * @return this builder
         */
        public AbilityFactory.Builder formula(String formula) {
            this.formula = formula;
            return this;
        }

        /**
         * Sets the cooldown duration.
         *
         * @param cooldown the cooldown duration
         * @return this builder
         */
        public AbilityFactory.Builder cooldown(float cooldown) {
            this.cooldown = cooldown;
            return this;
        }

        /**
         * Sets the ability range.
         *
         * @param range the range in blocks
         * @return this builder
         */
        public AbilityFactory.Builder range(float range) {
            this.range = range;
            return this;
        }

        /**
         * Sets the effect radius.
         *
         * @param radius the radius in blocks
         * @return this builder
         */
        public AbilityFactory.Builder radius(float radius) {
            this.radius = radius;
            return this;
        }

        /**
         * Builds the Ability.
         *
         * @return the constructed Ability
         */
        public Ability build() {
            return new AbilityFactory(this).ability();
        }
    }
}
