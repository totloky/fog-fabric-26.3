package ru.toxic_dev.ttrpg.abilities;

import ru.toxic_dev.ttrpg.ActionTypes;

import java.util.EnumMap;

public class AbilityFactory {
    private String name;
    private AbilityShape type;
    private ActionTypes actionType;
    private String formula;
    private float range;
    private float cooldown;
    private float current_cooldown;
    private float radius;


    AbilityFactory(Builder builder) {
        this.name = builder.name;
        this.type = builder.type;
        this.actionType = builder.actionType;
        this.formula = builder.formula;
        this.range = builder.range;
        this.cooldown = builder.cooldown;
        this.radius = builder.radius;
    }

    private Ability ability() {
        AbilityCost.Builder builder = new AbilityCost.Builder();
        builder.manaCost(new EnumMap<>(MagicTypes.class));
        return new Ability(name, type, actionType, formula, range, cooldown, radius, AbilitiesTypes.MAGIC_AIR, builder.build());
    }


    public static class Builder {
        private String name;
        private AbilityShape type;
        private ActionTypes actionType;
        private String formula;
        private float range = 0;
        private float cooldown = 0;
        private float current_cooldown;
        private float radius = 0;


        public Builder() {

        }

        public AbilityFactory.Builder random() {
            return this;
        }

        public AbilityFactory.Builder kernel(String abilityName, AbilityShape abilityType, ActionTypes actionType) {
            this.name = abilityName;
            this.type = abilityType;
            this.actionType= actionType;
            return this;
        }

        public AbilityFactory.Builder formula(String formula) {
            this.formula = formula;
            return this;
        }

        public AbilityFactory.Builder cooldown(float cooldown) {
            this.cooldown = cooldown;
            return this;
        }

        public AbilityFactory.Builder range(float range) {
            this.range = range;
            return this;
        }

        public AbilityFactory.Builder radius(float radius) {
            this.radius = radius;
            return this;
        }

        public Ability build() {
            return new AbilityFactory(this).ability();
        }
    }
}
