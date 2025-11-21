package ru.toxic_dev.ttrpg;

import net.minecraft.entity.attribute.*;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

import static ru.toxic_dev.FRS.MOD_ID;

/**
 * A utility class that registers and holds custom entity attributes for the mod.
 *
 * <p>This class defines various player attributes with their respective default values, minimums, and maximums.
 * All attributes are registered with the game's attribute registry and are tracked by default.</p>
 *
 * <p>Each attribute is clamped between a minimum and maximum value to ensure it stays
 * within reasonable bounds.</p>
 */
public class FRSAttributes extends EntityAttributes {
    public static final EntityAttribute CURRENT_MANA = Registry.register(
            Registries.ATTRIBUTE,
            Identifier.of(MOD_ID.toLowerCase(), "player.mana"),
            new ClampedEntityAttribute(
                    "attribute.name.frs.mana",
                    0.0,
                    0.0,
                    100.0
            ).setTracked(true)
    );


    public static final EntityAttribute MAX_MANA = Registry.register(
            Registries.ATTRIBUTE,
            Identifier.of(MOD_ID.toLowerCase(), "player.max_mana"),
            new ClampedEntityAttribute(
                    "attribute.name.frs.mana",
                    0.0,
                    0.0,
                    100.0
            ).setTracked(true)
    );


    public static final EntityAttribute CURRENT_WEIGHT = Registry.register(
            Registries.ATTRIBUTE,
            Identifier.of(MOD_ID.toLowerCase(), "player.weight"),
            new ClampedEntityAttribute(
                    "attribute.name.frs.weight",
                    0.0,
                    0.0,
                    100.0
            ).setTracked(true)
    );


    public static final EntityAttribute MAX_WEIGHT = Registry.register(
            Registries.ATTRIBUTE,
            Identifier.of(MOD_ID.toLowerCase(), "player.max_weight"),
            new ClampedEntityAttribute(
                    "attribute.name.frs.weight",
                    0.0,
                    0.0,
                    100.0
            ).setTracked(true)
    );


    public static final EntityAttribute PHYSIQUE = Registry.register(
            Registries.ATTRIBUTE,
            Identifier.of(MOD_ID.toLowerCase(), "player.physique"),
            new ClampedEntityAttribute(
                    "attribute.name.frs.physique",
                    2.0,
                    1.0,
                    100.0
            ).setTracked(true)
    );


    public static final EntityAttribute FLAIR = Registry.register(
            Registries.ATTRIBUTE,
            Identifier.of(MOD_ID.toLowerCase(), "player.flair"),
            new ClampedEntityAttribute(
                    "attribute.name.frs.flair",
                    3.0,
                    1.0,
                    100.0
            ).setTracked(true)
    );
    public static final EntityAttribute AGILITY = Registry.register(
            Registries.ATTRIBUTE,
            Identifier.of(MOD_ID.toLowerCase(), "player.agility"),
            new ClampedEntityAttribute(
                    "attribute.name.frs.agility",
                    4.0,
                    1.0,
                    100.0
            ).setTracked(true)
    );


    public static final EntityAttribute CONSTITUTION = Registry.register(
            Registries.ATTRIBUTE,
            Identifier.of(MOD_ID.toLowerCase(), "player.constitution"),
            new ClampedEntityAttribute(
                    "attribute.name.frs.constitution",
                    5.0,
                    1.0,
                    100.0
            ).setTracked(true)
    );


    public static final EntityAttribute MIND = Registry.register(
            Registries.ATTRIBUTE,
            Identifier.of(MOD_ID.toLowerCase(), "player.mind"),
            new ClampedEntityAttribute(
                    "attribute.name.frs.mind",
                    6.0,
                    1.0,
                    100.0
            ).setTracked(true)
    );


    public static final EntityAttribute SPIRIT = Registry.register(
            Registries.ATTRIBUTE,
            Identifier.of(MOD_ID.toLowerCase(), "player.spirit"),
            new ClampedEntityAttribute(
                    "attribute.name.frs.spirit",
                    7.0,
                    1.0,
                    100.0
            ).setTracked(true)
    );


    public static final EntityAttribute ACTION_PRIMARY = Registry.register(
            Registries.ATTRIBUTE,
            Identifier.of(MOD_ID.toLowerCase(), "player.action_primary"),
            new ClampedEntityAttribute(
                    "attribute.name.frs.action_primary",
                    1.0,
                    0.0,
                    10.0
            ).setTracked(true)
    );


    public static final EntityAttribute ACTION_SECONDARY = Registry.register(
            Registries.ATTRIBUTE,
            Identifier.of(MOD_ID.toLowerCase(), "player.action_secondary"),
            new ClampedEntityAttribute(
                    "attribute.name.frs.action_secondary",
                    1.0,
                    0.0,
                    10.0
            ).setTracked(true)
    );
}
