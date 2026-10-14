package ru.toxic_dev.commands;

import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.Commands;
import ru.toxic_dev.chat.ListenerCache;
import ru.toxic_dev.utils.RolesUtil;
import ru.toxic_dev.utils.accessors.ServerPlayerFieldsAccessorUtil;

/**
 * Handles the /listen command registration and execution.
 * Allows GMs to toggle the listener flag to receive all chat messages.
 */
public class CommandListen {
    /**
     * Registers the listen command with the command dispatcher.
     */
    public static void registerListenCommand() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            dispatcher.register(Commands.literal("listen")
                    .requires(source ->
                            source.getPlayer() != null && RolesUtil.isPlayerGameMaster(source.getPlayer()))
                    .executes(context -> {
                        ListenerCache.invalidate();
                        ServerPlayerFieldsAccessorUtil.invertListener(context.getSource().getPlayer());
                        return 1;
                    }));
        });
    }
}
