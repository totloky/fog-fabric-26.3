package ru.toxic_dev.commands;

import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;
import net.minecraft.server.level.ServerPlayer;
import ru.toxic_dev.chat.MessageSender;
import ru.toxic_dev.chat.message_templates.RollMessage;
import ru.toxic_dev.chat.enums.ChatChannels;
import ru.toxic_dev.chat.enums.ChatVolumes;
import ru.toxic_dev.utils.DiceResultPairUtil;
import ru.toxic_dev.utils.RolesUtil;
import ru.toxic_dev.utils.RollingUtil;
import ru.toxic_dev.utils.ServerControlUtil;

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
                    .requires(source ->
                            source.getPlayer() != null && RolesUtil.isPlayerPlayer(source.getPlayer()))
                    .executes(context -> {
                        context.getSource()
                                .sendSystemMessage(Component.translatable("frs.text.command.roll_example"));
                        return 1;
                    }).then(Commands.argument("expression", StringArgumentType.string()).executes(context -> {
                        final String expression = StringArgumentType.getString(context, "expression");
                        DiceResultPairUtil rollResult = RollingUtil.rollExpression(expression);
                        if (rollResult == null) {
                            context.getSource()
                                    .sendSystemMessage(
                                            Component.translatable("frs.text.command.wrong_formula").withStyle(ChatFormatting.RED));
                        } else {
                            ServerPlayer player = context.getSource().getPlayer();
                            Component effectiveDisplayName = ServerControlUtil.getEffectiveDisplayName(player);
                            RollMessage rollMessageBuilder = new RollMessage(
                                    effectiveDisplayName,
                                    rollResult.getTextResult(),
                                    ChatChannels.ROLL,
                                    ChatVolumes.SPEECH);
                            MessageSender.sendMessage(rollMessageBuilder, context.getSource().getServer(), player);
                        }
                        return 1;
                    })));
        });
    }
}