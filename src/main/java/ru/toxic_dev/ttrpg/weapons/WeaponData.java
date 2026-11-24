package ru.toxic_dev.ttrpg.weapons;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import ru.toxic_dev.ttrpg.DefenseType;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Represents a complete weapon instance with all its properties.
 * Contains the weapon type, its traits, attack formula, damage formula,
 * damage type, attack range, and defense type required.
 */
public class WeaponData {
    private String attackFormula;
    private String damageFormula;
    private float weaponRange;
    private List<DamageTypes> weaponDamageTypes;
    private WeaponsTypes weaponType;
    private List<WeaponsTraits> weaponsTraits;
    private DefenseType defenseType;

    /**
     * Default constructor for weapon data.
     *
     * @param attackFormula The formula string for attack calculation
     * @param damageFormula The formula string for damage calculation
     * @param weaponRange The attack range of the weapon
     * @param weaponDamageTypes The damage types of the weapon
     * @param weaponType The type of weapon
     * @param weaponsTraits The list of traits associated with this weapon
     * @param defenseType The type of defense required against this weapon
     */
    public WeaponData(String attackFormula, String damageFormula, float weaponRange, List<DamageTypes> weaponDamageTypes, WeaponsTypes weaponType, List<WeaponsTraits> weaponsTraits, DefenseType defenseType) {
        this.attackFormula = attackFormula;
        this.damageFormula = damageFormula;
        this.weaponRange = weaponRange;
        this.weaponDamageTypes = new ArrayList<>(weaponDamageTypes);
        this.weaponType = weaponType;
        this.weaponsTraits = new ArrayList<>(weaponsTraits);
        this.defenseType = defenseType != null ? defenseType : DefenseType.DEFENCE;
    }

    /**
     * Constructor that initializes weapon with default values from the weapon type.
     *
     * @param weaponType The type of weapon
     */
    public WeaponData(WeaponsTypes weaponType) {
        this.attackFormula = weaponType.getDefaultAttackFormula();
        this.damageFormula = weaponType.getDefaultDamageFormula();
        this.weaponRange = weaponType.getDefaultRange();
        this.weaponDamageTypes = new ArrayList<>(weaponType.getDefaultDamageTypes());
        this.weaponType = weaponType;
        this.weaponsTraits = new ArrayList<>(weaponType.getDefaultTraitsList());
        this.defenseType = DefenseType.DEFENCE;
    }

    /**
     * Constructor that initializes weapon with default traits and damage type from the weapon type.
     *
     * @param attackFormula The formula string for attack calculation
     * @param damageFormula The formula string for damage calculation
     * @param weaponRange The attack range of the weapon
     * @param weaponType The type of weapon
     */
    public WeaponData(String attackFormula, String damageFormula, float weaponRange, WeaponsTypes weaponType) {
        this.attackFormula = attackFormula;
        this.damageFormula = damageFormula;
        this.weaponRange = weaponRange;
        this.weaponDamageTypes = weaponType.getDefaultDamageTypes();
        this.weaponType = weaponType;
        this.weaponsTraits = new ArrayList<>(weaponType.getDefaultTraitsList());
        this.defenseType = DefenseType.DEFENCE;
    }

    public String getAttackFormula() {
        return attackFormula;
    }

    public String getDamageFormula() {
        return damageFormula;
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

    public DefenseType getDefenseType() {
        return defenseType;
    }

    public WeaponsTraits[] getWeaponsTraitsArray() {
        return weaponsTraits.toArray(new WeaponsTraits[0]);
    }

    public void setAttackFormula(String attackFormula) {
        this.attackFormula = attackFormula;
    }

    public void setDamageFormula(String damageFormula) {
        this.damageFormula = damageFormula;
    }

    public void setWeaponRange(float weaponRange) {
        this.weaponRange = weaponRange;
    }

    public void setWeaponDamageTypes(List<DamageTypes> weaponDamageType) {
        this.weaponDamageTypes = weaponDamageType;
    }

    public void setWeaponType(WeaponsTypes weaponType) {
        this.weaponType = weaponType;
        this.attackFormula = weaponType.getDefaultAttackFormula();
        this.damageFormula = weaponType.getDefaultDamageFormula();
        this.weaponRange = weaponType.getDefaultRange();
        this.weaponDamageTypes = weaponType.getDefaultDamageTypes();
        this.weaponsTraits = new ArrayList<>(weaponType.getDefaultTraitsList());
    }

    public void setWeaponType(WeaponsTypes weaponType, boolean preserveTraits) {
        this.weaponType = weaponType;
        this.attackFormula = weaponType.getDefaultAttackFormula();
        this.damageFormula = weaponType.getDefaultDamageFormula();
        this.weaponRange = weaponType.getDefaultRange();
        this.weaponDamageTypes = weaponType.getDefaultDamageTypes();
        if (!preserveTraits) {
            this.weaponsTraits = new ArrayList<>(weaponType.getDefaultTraitsList());
        }
    }

    public void setWeaponsTraits(List<WeaponsTraits> weaponsTraits) {
        this.weaponsTraits = new ArrayList<>(weaponsTraits);
    }

    public void setDefenseType(DefenseType defenseType) {
        this.defenseType = defenseType != null ? defenseType : DefenseType.DEFENCE;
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
        this.attackFormula = weaponType.getDefaultAttackFormula();
        this.damageFormula = weaponType.getDefaultDamageFormula();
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
                    Codec.STRING.fieldOf("attack_formula").forGetter(WeaponData::getAttackFormula),
                    Codec.STRING.fieldOf("damage_formula").forGetter(WeaponData::getDamageFormula),
                    Codec.FLOAT.fieldOf("weapon_range").forGetter(WeaponData::getWeaponRange),
                    DamageTypes.LIST_CODEC.fieldOf("weapon_damage_type").forGetter(WeaponData::getWeaponDamageTypes),
                    WeaponsTypes.CODEC.fieldOf("weapon_type").forGetter(WeaponData::getWeaponType),
                    WeaponsTypes.TRAITS_LIST_CODEC.fieldOf("weapon_traits").forGetter(WeaponData::getWeaponsTraits),
                    DefenseType.CODEC.optionalFieldOf("defense_type", DefenseType.DEFENCE).forGetter(WeaponData::getDefenseType)
            ).apply(builder, WeaponData::new)
    );

    /**
     * StreamCodec for network transmission of WeaponData.
     */
    public static final StreamCodec<FriendlyByteBuf, WeaponData> STREAM_CODEC =
            StreamCodec.of(
                    (buf, weapon) -> {
                        buf.writeUtf(weapon.attackFormula);
                        buf.writeUtf(weapon.damageFormula);
                        buf.writeFloat(weapon.weaponRange);
                        DamageTypes.LIST_STREAM_CODEC.encode(buf, weapon.weaponDamageTypes);
                        buf.writeUtf(weapon.weaponType.name());
                        WeaponsTraits.LIST_STREAM_CODEC.encode(buf, weapon.weaponsTraits);
                        buf.writeEnum(weapon.defenseType);
                    },
                    buf -> {
                        String attackFormula = buf.readUtf();
                        String damageFormula = buf.readUtf();
                        float range = buf.readFloat();
                        List<DamageTypes> damageTypes = DamageTypes.LIST_STREAM_CODEC.decode(buf);
                        WeaponsTypes type = WeaponsTypes.valueOf(buf.readUtf());
                        List<WeaponsTraits> traits = WeaponsTraits.LIST_STREAM_CODEC.decode(buf);
                        DefenseType defenseType = buf.readEnum(DefenseType.class);
                        return new WeaponData(attackFormula, damageFormula, range, damageTypes, type, traits, defenseType);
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
                this.attackFormula,
                this.damageFormula,
                this.weaponRange,
                new ArrayList<>(this.weaponDamageTypes),
                this.weaponType,
                new ArrayList<>(this.weaponsTraits),
                this.defenseType
        );
    }

    @Override
    public String toString() {
        return "WeaponData{" +
                "attackFormula='" + attackFormula + '\'' +
                ", damageFormula='" + damageFormula + '\'' +
                ", weaponRange=" + weaponRange +
                ", weaponDamageType=" + weaponDamageTypes +
                ", weaponType=" + weaponType +
                ", weaponsTraits=" + weaponsTraits +
                '}';
    }
}