package ru.toxic_dev.ttrpg.weapons;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Represents a complete weapon instance with all its properties.
 * Contains the weapon type, its traits, formula for damage calculation,
 * damage type, and attack range.
 */
public class WeaponData {
    private String weaponFormula;
    private float weaponRange;
    private List<DamageTypes> weaponDamageTypes;
    private WeaponsTypes weaponType;
    private List<WeaponsTraits> weaponsTraits;

    /**
     * Default constructor for weapon data.
     *
     * @param weaponFormula The formula string for damage calculation
     * @param weaponRange The attack range of the weapon
     * @param weaponDamageTypes The damage types of the weapon
     * @param weaponType The type of weapon
     * @param weaponsTraits The list of traits associated with this weapon
     */
    public WeaponData(String weaponFormula, float weaponRange, List<DamageTypes> weaponDamageTypes, WeaponsTypes weaponType, List<WeaponsTraits> weaponsTraits) {
        this.weaponFormula = weaponFormula;
        this.weaponRange = weaponRange;
        this.weaponDamageTypes = new ArrayList<>(weaponDamageTypes);
        this.weaponType = weaponType;
        this.weaponsTraits = new ArrayList<>(weaponsTraits);
    }

    /**
     * Constructor that initializes weapon with default values from the weapon type.
     *
     * @param weaponType The type of weapon
     */
    public WeaponData(WeaponsTypes weaponType) {
        this.weaponFormula = weaponType.getDefaultFormula();
        this.weaponRange = weaponType.getDefaultRange();
        this.weaponDamageTypes = new ArrayList<>(weaponType.getDefaultDamageTypes());
        this.weaponType = weaponType;
        this.weaponsTraits = new ArrayList<>(weaponType.getDefaultTraitsList());
    }

    /**
     * Constructor that initializes weapon with default traits and damage type from the weapon type.
     *
     * @param weaponFormula The formula string for damage calculation
     * @param weaponRange The attack range of the weapon
     * @param weaponType The type of weapon
     */
    public WeaponData(String weaponFormula, float weaponRange, WeaponsTypes weaponType) {
        this.weaponFormula = weaponFormula;
        this.weaponRange = weaponRange;
        this.weaponDamageTypes = weaponType.getDefaultDamageTypes();
        this.weaponType = weaponType;
        this.weaponsTraits = new ArrayList<>(weaponType.getDefaultTraitsList());
    }

    public String getWeaponFormula() {
        return weaponFormula;
    }

    public float getWeaponRange() {
        return weaponRange;
    }

    public List<DamageTypes> getWeaponDamageTypes() {
        return weaponDamageTypes;
    }

    public WeaponsTypes getWeaponType() {
        return weaponType;
    }

    public List<WeaponsTraits> getWeaponsTraits() {
        return new ArrayList<>(weaponsTraits);
    }

    public WeaponsTraits[] getWeaponsTraitsArray() {
        return weaponsTraits.toArray(new WeaponsTraits[0]);
    }

    public void setWeaponFormula(String weaponFormula) {
        this.weaponFormula = weaponFormula;
    }

    public void setWeaponRange(float weaponRange) {
        this.weaponRange = weaponRange;
    }

    public void setWeaponDamageTypes(List<DamageTypes> weaponDamageType) {
        this.weaponDamageTypes = weaponDamageType;
    }

    public void setWeaponType(WeaponsTypes weaponType) {
        this.weaponType = weaponType;
        this.weaponFormula = weaponType.getDefaultFormula();
        this.weaponRange = weaponType.getDefaultRange();
        this.weaponDamageTypes = weaponType.getDefaultDamageTypes();
        this.weaponsTraits = new ArrayList<>(weaponType.getDefaultTraitsList());
    }

    public void setWeaponType(WeaponsTypes weaponType, boolean preserveTraits) {
        this.weaponType = weaponType;
        this.weaponFormula = weaponType.getDefaultFormula();
        this.weaponRange = weaponType.getDefaultRange();
        this.weaponDamageTypes = weaponType.getDefaultDamageTypes();
        if (!preserveTraits) {
            this.weaponsTraits = new ArrayList<>(weaponType.getDefaultTraitsList());
        }
    }

    public void setWeaponsTraits(List<WeaponsTraits> weaponsTraits) {
        this.weaponsTraits = new ArrayList<>(weaponsTraits);
    }

    public void setWeaponsTraits(WeaponsTraits[] weaponsTraits) {
        this.weaponsTraits = new ArrayList<>(Arrays.asList(weaponsTraits));
    }

    public void addTrait(WeaponsTraits trait) {
        if (!weaponsTraits.contains(trait)) {
            weaponsTraits.add(trait);
        }
    }

    public void addTraits(WeaponsTraits... traits) {
        for (WeaponsTraits trait : traits) {
            if (!weaponsTraits.contains(trait)) {
                weaponsTraits.add(trait);
            }
        }
    }

    public void addTraits(List<WeaponsTraits> traits) {
        for (WeaponsTraits trait : traits) {
            if (!weaponsTraits.contains(trait)) {
                weaponsTraits.add(trait);
            }
        }
    }

    public void removeTrait(WeaponsTraits trait) {
        weaponsTraits.remove(trait);
    }

    public void removeTraits(WeaponsTraits... traits) {
        for (WeaponsTraits trait : traits) {
            weaponsTraits.remove(trait);
        }
    }

    public void removeTraits(List<WeaponsTraits> traits) {
        for (WeaponsTraits trait : traits) {
            weaponsTraits.remove(trait);
        }
    }

    public boolean hasTrait(WeaponsTraits trait) {
        return weaponsTraits.contains(trait);
    }

    public boolean hasAllTraits(WeaponsTraits... traits) {
        return weaponsTraits.containsAll(Arrays.asList(traits));
    }

    public boolean hasAllTraits(List<WeaponsTraits> traits) {
        return weaponsTraits.containsAll(traits);
    }

    public boolean hasAnyTrait(WeaponsTraits... traits) {
        for (WeaponsTraits trait : traits) {
            if (weaponsTraits.contains(trait)) {
                return true;
            }
        }
        return false;
    }

    public boolean hasAnyTrait(List<WeaponsTraits> traits) {
        for (WeaponsTraits trait : traits) {
            if (weaponsTraits.contains(trait)) {
                return true;
            }
        }
        return false;
    }

    public void resetTraitsToDefault() {
        this.weaponsTraits = new ArrayList<>(weaponType.getDefaultTraitsList());
    }

    public void resetToDefault() {
        this.weaponFormula = weaponType.getDefaultFormula();
        this.weaponRange = weaponType.getDefaultRange();
        this.weaponDamageTypes = weaponType.getDefaultDamageTypes();
        this.weaponsTraits = new ArrayList<>(weaponType.getDefaultTraitsList());
    }

    public void clearTraits() {
        weaponsTraits.clear();
    }

    public void mergeTraitsFrom(WeaponData other) {
        this.addTraits(other.getWeaponsTraits());
    }

    public void intersectTraits(List<WeaponsTraits> traits) {
        this.weaponsTraits.retainAll(traits);
    }

    public void intersectTraits(WeaponsTraits... traits) {
        this.weaponsTraits.retainAll(Arrays.asList(traits));
    }

    public int getTraitCount() {
        return weaponsTraits.size();
    }

    public boolean hasTraits() {
        return !weaponsTraits.isEmpty();
    }

    /**
     * Codec for WeaponData serialization/deserialization.
     */
    public static final Codec<WeaponData> CODEC = RecordCodecBuilder.create(builder ->
            builder.group(
                    Codec.STRING.fieldOf("weapon_formula").forGetter(WeaponData::getWeaponFormula),
                    Codec.FLOAT.fieldOf("weapon_range").forGetter(WeaponData::getWeaponRange),
                    DamageTypes.LIST_CODEC.fieldOf("weapon_damage_type").forGetter(WeaponData::getWeaponDamageTypes),
                    WeaponsTypes.CODEC.fieldOf("weapon_type").forGetter(WeaponData::getWeaponType),
                    WeaponsTypes.TRAITS_LIST_CODEC.fieldOf("weapon_traits").forGetter(WeaponData::getWeaponsTraits)
            ).apply(builder, WeaponData::new)
    );

    /**
     * StreamCodec for network transmission of WeaponData.
     */
    public static final StreamCodec<FriendlyByteBuf, WeaponData> STREAM_CODEC =
            StreamCodec.of(
                    (buf, weapon) -> {
                        buf.writeUtf(weapon.weaponFormula);
                        buf.writeFloat(weapon.weaponRange);
                        buf.writeCollection(weapon.weaponDamageTypes, (b, type) -> b.writeUtf(type.name()));
                        buf.writeUtf(weapon.weaponType.name());
                        buf.writeCollection(weapon.weaponsTraits, (b, trait) -> b.writeUtf(trait.name()));
                    },
                    buf -> {
                        String formula = buf.readUtf();
                        float range = buf.readFloat();
                        List<DamageTypes> damageTypes = buf.readCollection(
                                ArrayList::new,
                                b -> DamageTypes.valueOf(b.readUtf())
                        );
                        WeaponsTypes type = WeaponsTypes.valueOf(buf.readUtf());
                        List<WeaponsTraits> traits = buf.readCollection(
                                ArrayList::new,
                                b -> WeaponsTraits.valueOf(b.readUtf())
                        );
                        return new WeaponData(formula, range, damageTypes, type, traits);
                    }
            );

    /**
     * StreamCodec for lists of WeaponData.
     */
    public static final StreamCodec<FriendlyByteBuf, ArrayList<WeaponData>> STREAM_LIST_CODEC =
            ByteBufCodecs.collection(
                    ArrayList::new,
                    WeaponData.STREAM_CODEC
            );

    public WeaponData copy() {
        return new WeaponData(
                this.weaponFormula,
                this.weaponRange,
                new ArrayList<>(this.weaponDamageTypes),
                this.weaponType,
                new ArrayList<>(this.weaponsTraits)
        );
    }

    @Override
    public String toString() {
        return "WeaponData{" +
                "weaponFormula='" + weaponFormula + '\'' +
                ", weaponRange=" + weaponRange +
                ", weaponDamageType=" + weaponDamageTypes +
                ", weaponType=" + weaponType +
                ", weaponsTraits=" + weaponsTraits +
                '}';
    }
}