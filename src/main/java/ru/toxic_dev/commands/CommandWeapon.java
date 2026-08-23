package ru.toxic_dev.commands;

import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.Commands;
import ru.toxic_dev.data_components.FrsDataComponents;
import ru.toxic_dev.data_components.ItemAbilityComponent;
import ru.toxic_dev.data_components.WeaponDataComponent;
import ru.toxic_dev.ttrpg.ActionTypes;
import ru.toxic_dev.ttrpg.abilities.*;
import ru.toxic_dev.ttrpg.weapons.WeaponData;
import ru.toxic_dev.ttrpg.weapons.WeaponsTypes;

import java.util.EnumMap;
import java.util.Objects;

public class CommandWeapon {
    public static void registerWeaponCommand() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            dispatcher.register(Commands.literal("weapon")
                    .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                    .executes(context -> {
                        if (!Objects.requireNonNull(context.getSource().getPlayer()).getMainHandItem().isEmpty()) {
                            Objects.requireNonNull(context.getSource().getPlayer()).getMainHandItem().set(FrsDataComponents.WEAPON_DATA, new WeaponDataComponent(new WeaponData(WeaponsTypes.DAGGER)));
                            AbilityCost.Builder builder = new AbilityCost.Builder();
                            builder.manaCost(new EnumMap<MagicTypes, Float>(MagicTypes.class));
                            Ability ability = new Ability("ABOBA", AbilityShape.AREA, ActionTypes.ATTACK,
                                    "2d6",0, 1, 2, AbilitiesTypes.MAGIC_AIR, builder.build());
                            Objects.requireNonNull(context.getSource().getPlayer()).getMainHandItem().set(FrsDataComponents.ITEM_ABILITY, new ItemAbilityComponent(ability));
                        }
                        return 1;
                    }));
        });
    }
}
