package ru.toxic_dev.commands;

import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import ru.toxic_dev.chat.ChatMessageBuilder;
import ru.toxic_dev.chat.MessageSender;
import ru.toxic_dev.chat.RollMessageBuilder;
import ru.toxic_dev.chat.enums.ChatChannels;
import ru.toxic_dev.chat.enums.ChatVolumes;
import ru.toxic_dev.data_components.FrsDataComponents;
import ru.toxic_dev.utils.RollingUtil;

import java.util.Objects;

public class CommandWeapon {
    public static void registerWeaponCommand() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            dispatcher.register(Commands.literal("weapon")
                    .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                    .executes(context -> {
                        if (!Objects.requireNonNull(context.getSource().getPlayer()).getMainHandItem().isEmpty()) {
                            Objects.requireNonNull(context.getSource().getPlayer()).getMainHandItem().set(FrsDataComponents.WEAPON_FORMULA, "d6+d6+spirit");
                        }
                        return 1;
                    }));
        });
    }
}
