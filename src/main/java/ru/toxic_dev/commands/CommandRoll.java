package ru.toxic_dev.commands;

import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.server.command.CommandManager;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import ru.toxic_dev.chat.MessageSender;
import ru.toxic_dev.chat.RollMessageBuilder;
import ru.toxic_dev.chat.enums.ChatChannels;
import ru.toxic_dev.chat.enums.ChatVolume;
import ru.toxic_dev.utils.RollingUtil;

public class CommandRoll {
    public static void registerRollCommand() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            dispatcher.register(CommandManager.literal("roll")
                    .requires(CommandManager.requirePermissionLevel(CommandManager.ALWAYS_PASS_CHECK))
                    .executes(context -> {
                        context.getSource()
                                .sendFeedback(() -> Text.literal("Usage: /roll [expression]. Example: /roll d6+d6+4"), false);
                        return 1;
                    }).then(CommandManager.argument("expression", StringArgumentType.string()).executes(context -> {
                        final String expression = StringArgumentType.getString(context, "expression");
                        MutableText mutableText = RollingUtil.rollExpression(expression);
                        if (mutableText == null) {
                            context.getSource()
                                    .sendFeedback(
                                            () -> Text.literal("Wrong expression").formatted(Formatting.RED), false);
                        } else {
                            RollMessageBuilder rollMessageBuilder = new RollMessageBuilder(context.getSource().getDisplayName().getString(),
                                    mutableText, ChatChannels.ROLL, ChatVolume.SPEECH);
                            MessageSender.sendMessage(rollMessageBuilder, context.getSource().getServer(), context.getSource().getPlayer());
                        }
                        return 1;
                    })));
        });
    }
}
