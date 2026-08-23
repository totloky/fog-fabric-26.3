package ru.toxic_dev.commands;

import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;
import ru.toxic_dev.chat.MessageSender;
import ru.toxic_dev.chat.RollMessage;
import ru.toxic_dev.chat.enums.ChatChannels;
import ru.toxic_dev.chat.enums.ChatVolumes;
import ru.toxic_dev.utils.RollingUtil;

/**
 * Handles the /roll command registration and execution.
 * Allows players to roll dice using expressions like "2d6+3" or "d20".
 */
public class CommandRoll {

    /**
     * Registers the roll command with the command dispatcher.
     */
    public static void registerRollCommand() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            dispatcher.register(Commands.literal("roll")
                    .requires(Commands.hasPermission(Commands.LEVEL_ALL))
                    .executes(context -> {
                        context.getSource()
                                .sendSystemMessage(Component.translatable("frs.text.command.roll_example"));
                        return 1;
                    }).then(Commands.argument("expression", StringArgumentType.string()).executes(context -> {
                        final String expression = StringArgumentType.getString(context, "expression");
                        MutableComponent mutableText = RollingUtil.rollExpression(expression);
                        if (mutableText == null) {
                            context.getSource()
                                    .sendSystemMessage(
                                            Component.translatable("frs.text.command.wrong_formula").withStyle(ChatFormatting.RED));
                        } else {
                            RollMessage rollMessageBuilder = new RollMessage(
                                    context.getSource().getDisplayName(),
                                    mutableText,
                                    ChatChannels.ROLL,
                                    ChatVolumes.SPEECH);
                            MessageSender.sendMessage(rollMessageBuilder, context.getSource().getServer(), context.getSource().getPlayer());
                        }
                        return 1;
                    })));
        });
    }
}