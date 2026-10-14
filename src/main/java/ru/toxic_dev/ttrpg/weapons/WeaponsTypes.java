package ru.toxic_dev.ttrpg.weapons;

import java.util.List;
import java.util.stream.Collectors;

import com.mojang.serialization.Codec;

/**
 * Represents all available weapon types in the TTRPG system.
 * Each weapon type has predefined default properties: traits, damage formula,
 * damage type, and attack range.
 *
 * <p>This enum is immutable and only stores default values.
 * All runtime modifications should be done through {@link WeaponData}.
 */
public enum WeaponsTypes {
    UNARMED(
            new WeaponsTraits[]{WeaponsTraits.FINESSE},
            "1d20",
            "1d6",
            new DamageTypes[]{DamageTypes.CRUSHING},
            1.0f
    ),
    KNUCKLES(
            new WeaponsTraits[]{WeaponsTraits.FREE_HAND, WeaponsTraits.CONCEALABLE, WeaponsTraits.MOMENTUM},
            "1d20",
            "2d6",
            new DamageTypes[]{DamageTypes.CRUSHING},
            1.0f
    ),
    CLUB(
            new WeaponsTraits[]{WeaponsTraits.BRUTAL},
            "1d20",
            "2d6",
            new DamageTypes[]{DamageTypes.CRUSHING},
            1.0f
    ),
    DAGGER(
            new WeaponsTraits[]{WeaponsTraits.FINESSE, WeaponsTraits.THROWN, WeaponsTraits.CONCEALABLE},
            "1d20",
            "2d6",
            new DamageTypes[]{DamageTypes.CUTTING, DamageTypes.PRICKING},
            10.0f
    ),
    ONE_HANDED_HATCHET(
            new WeaponsTraits[]{WeaponsTraits.THROWN, WeaponsTraits.MOMENTUM},
            "1d20",
            "2d6",
            new DamageTypes[]{DamageTypes.CUTTING},
            1.0f
    ),
    QUARTERSTAFF(
            new WeaponsTraits[]{WeaponsTraits.BASTARD, WeaponsTraits.REACH},
            "1d20",
            "3d6",
            new DamageTypes[]{DamageTypes.CRUSHING},
            2.0f
    ),
    SPEAR(
            new WeaponsTraits[]{WeaponsTraits.BASTARD, WeaponsTraits.THROWN},
            "1d20",
            "3d6",
            new DamageTypes[]{DamageTypes.PRICKING},
            1.0f
    ),
    BASTARD_SWORD(
            new WeaponsTraits[]{WeaponsTraits.BRUTAL, WeaponsTraits.PARRYING},
            "1d20",
            "3d6",
            new DamageTypes[]{DamageTypes.CUTTING, DamageTypes.PRICKING},
            1.0f
    ),
    FLAIL(
            new WeaponsTraits[]{WeaponsTraits.MOMENTUM, WeaponsTraits.REACH},
            "1d20",
            "4d6",
            new DamageTypes[]{DamageTypes.CRUSHING, DamageTypes.PRICKING},
            2.0f
    ),
    RAPIER(
            new WeaponsTraits[]{WeaponsTraits.FINESSE, WeaponsTraits.PARRYING},
            "1d20",
            "4d6",
            new DamageTypes[]{DamageTypes.CUTTING, DamageTypes.PRICKING},
            1.0f
    ),
    HAND_AND_A_HALF_SWORD(
            new WeaponsTraits[]{WeaponsTraits.BASTARD, WeaponsTraits.PARRYING},
            "1d20",
            "4d6",
            new DamageTypes[]{DamageTypes.CUTTING, DamageTypes.PRICKING},
            1.0f
    ),
    BATTLE_AXE(
            new WeaponsTraits[]{WeaponsTraits.BASTARD, WeaponsTraits.BRUTAL},
            "1d20",
            "4d6",
            new DamageTypes[]{DamageTypes.CUTTING},
            1.0f
    ),
    WAR_HAMMER(
            new WeaponsTraits[]{WeaponsTraits.HEAVY, WeaponsTraits.TWO_HANDED, WeaponsTraits.MOMENTUM},
            "1d20",
            "6d6",
            new DamageTypes[]{DamageTypes.CRUSHING},
            1.0f
    ),
    HALBERD(
            new WeaponsTraits[]{WeaponsTraits.HEAVY, WeaponsTraits.TWO_HANDED, WeaponsTraits.BRUTAL},
            "1d20",
            "6d6",
            new DamageTypes[]{DamageTypes.CUTTING, DamageTypes.PRICKING},
            1.0f
    ),
    TWO_HANDED_SWORD(
            new WeaponsTraits[]{WeaponsTraits.HEAVY, WeaponsTraits.TWO_HANDED, WeaponsTraits.PARRYING},
            "1d20",
            "6d6",
            new DamageTypes[]{DamageTypes.CUTTING, DamageTypes.PRICKING},
            1.0f
    ),
    SIEGE_SPEAR(
            new WeaponsTraits[]{WeaponsTraits.HEAVY, WeaponsTraits.TWO_HANDED, WeaponsTraits.REACH},
            "1d20",
            "6d6",
            new DamageTypes[]{DamageTypes.PRICKING},
            2.0f
    ),
    SLING(
            new WeaponsTraits[]{WeaponsTraits.TENSION, WeaponsTraits.CONCEALABLE},
            "1d20",
            "2d6",
            new DamageTypes[]{DamageTypes.CRUSHING, DamageTypes.PRICKING},
            30.0f
    ),
    SHORTBOW(
            new WeaponsTraits[]{WeaponsTraits.TENSION, WeaponsTraits.TWO_HANDED},
            "1d20",
            "3d6",
            new DamageTypes[]{DamageTypes.PRICKING},
            30.0f
    ),
    PISTOL(
            new WeaponsTraits[]{WeaponsTraits.RECOIL, WeaponsTraits.RELOAD, WeaponsTraits.BRUTAL},
            "1d20",
            "4d6",
            new DamageTypes[]{DamageTypes.PRICKING},
            30.0f
    ),
    LONGBOW(
            new WeaponsTraits[]{WeaponsTraits.TENSION, WeaponsTraits.TWO_HANDED},
            "1d20",
            "4d6",
            new DamageTypes[]{DamageTypes.PRICKING},
            30.0f
    ),
    CROSSBOW(
            new WeaponsTraits[]{WeaponsTraits.HEAVY, WeaponsTraits.RELOAD, WeaponsTraits.TWO_HANDED},
            "1d20",
            "4d6",
            new DamageTypes[]{DamageTypes.PRICKING},
            30.0f
    ),
    ARQUEBUS(
            new WeaponsTraits[]{WeaponsTraits.HEAVY, WeaponsTraits.RECOIL, WeaponsTraits.RELOAD, WeaponsTraits.TWO_HANDED, WeaponsTraits.BRUTAL},
            "1d20",
            "6d6",
            new DamageTypes[]{DamageTypes.PRICKING},
            30.0f
    );

    /**
     * Codec for serializing/deserializing a list of weapon traits.
     * Converts between a list of trait names and a list of {@link WeaponsTraits} enum values.
     */
    public static final Codec<List<WeaponsTraits>> TRAITS_LIST_CODEC = Codec.STRING.listOf().xmap(
            strings -> strings.stream()
                    .map(WeaponsTraits::valueOf)
                    .collect(Collectors.toList()),
            traits -> traits.stream()
                    .map(Enum::name)
                    .collect(Collectors.toList())
    );

    /**
     * Simple Codec for weapon type identification by name.
     * Only encodes/decodes the weapon name.
     *
     * <p>Example: "BASTARD_SWORD" ↔ {@link WeaponsTypes#BASTARD_SWORD}
     */
    public static final Codec<WeaponsTypes> CODEC = Codec.STRING.xmap(
            WeaponsTypes::valueOf,
            Enum::name
    );

    /**
     * The default traits associated with this weapon type.
     */
    private final List<WeaponsTraits> defaultTraits;

    /**
     * The default attack formula for this weapon type.
     * Example: "1d20", "1d20+2"
     */
    private final String defaultAttackFormula;

    /**
     * The default damage formula for this weapon type.
     * Example: "1d6", "2d4+3", "1d8+2"
     */
    private final String defaultDamageFormula;

    /**
     * The default damage type for this weapon.
     */
    private final List<DamageTypes> defaultDamageTypes;

    /**
     * The default attack range for this weapon type in units.
     */
    private final float defaultRange;

    /**
     * Private constructor for creating weapon enum constants with default properties.
     *
     * @param traits The default traits for this weapon type
     * @param defaultAttackFormula The default attack formula
     * @param defaultDamageFormula The default damage formula
     * @param defaultDamageTypes The default damage type
     * @param defaultRange The default attack range
     */
    WeaponsTypes(WeaponsTraits[] traits, String defaultAttackFormula, String defaultDamageFormula, DamageTypes[] defaultDamageTypes, float defaultRange) {
        this.defaultTraits = List.of(traits);
        this.defaultAttackFormula = defaultAttackFormula;
        this.defaultDamageFormula = defaultDamageFormula;
        this.defaultDamageTypes = List.of(defaultDamageTypes);
        this.defaultRange = defaultRange;
    }

    /**
     * Returns the default traits as an array.
     *
     * @return An array containing all default weapon traits
     */
    public WeaponsTraits[] getDefaultTraits() {
        return defaultTraits.toArray(new WeaponsTraits[0]);
    }

    /**
     * Returns the default traits as an immutable list.
     *
     * @return A list containing all default weapon traits
     */
    public List<WeaponsTraits> getDefaultTraitsList() {
        return defaultTraits;
    }

    /**
     * Returns the default attack formula for this weapon type.
     *
     * @return The formula string (e.g., "1d20", "1d20+2")
     */
    public String getDefaultAttackFormula() {
        return defaultAttackFormula;
    }

    /**
     * Returns the default damage formula for this weapon type.
     *
     * @return The formula string (e.g., "1d6", "2d6+3")
     */
    public String getDefaultDamageFormula() {
        return defaultDamageFormula;
    }

    /**
     * Returns the default damage type for this weapon.
     *
     * @return The damage type (CRUSHING, CUTTING, or PRICKING)
     */
    public List<DamageTypes> getDefaultDamageTypes() {
        return defaultDamageTypes;
    }

    /**
     * Returns the default attack range for this weapon type.
     *
     * @return The range in units
     */
    public float getDefaultRange() {
        return defaultRange;
    }
}