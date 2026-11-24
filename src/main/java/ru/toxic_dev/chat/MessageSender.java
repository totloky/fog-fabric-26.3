package ru.toxic_dev.chat;

import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import ru.toxic_dev.chat.enums.ChatChannels;
import ru.toxic_dev.chat.enums.ChatVolumes;
import ru.toxic_dev.utils.RolesUtil;
import ru.toxic_dev.utils.accessors.ServerPlayerFieldsAccessorUtil;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

/**
 * Handles sending chat messages to players based on volume, channel, and range.
 * <p>
 * Supports different volume levels ({@link ChatVolumes#WHISPER WHISPER}, {@link ChatVolumes#SPEECH SPEECH},
 * {@link ChatVolumes#YELL YELL}, etc.) and special channels ({@link ChatChannels#GM GM},
 * {@link ChatVolumes#WORLD WORLD}, {@link ChatVolumes#DIVINE_VOICE DIVINE_VOICE}).
 * <p>
 * Regular volumes are delivered as a radius around the sender. Special channels bypass the radius
 * and use their own audience rules:
 * <ul>
 *     <li>{@link ChatVolumes#DIVINE_VOICE} — every player on the server.</li>
 *     <li>{@link ChatVolumes#WORLD} — every player in the sender's level.</li>
 *     <li>{@link ChatChannels#GM} — game masters always, plus mention targets when the sender is a game master.</li>
 * </ul>
 * <p>
 * Independently of the audience rules above, any player who is both a game master and has the
 * {@code listener} flag enabled (see {@link ServerPlayerFieldsAccessorUtil#isListener(ServerPlayer)})
 * receives <em>every</em> message sent through this class, regardless of channel or volume.
 */
public class MessageSender {

    /**
     * Sends a chat message to the appropriate recipients based on volume and channel settings.
     * <p>
     * If the sender is a {@link ServerPlayer}, they always receive their own message regardless
     * of channel or volume. Other players are added based on the resolved audience (radius, world,
     * or GM rules). Additionally, any online game master with the {@code listener} flag enabled
     * receives the message as well.
     *
     * @param messageBuilder the message builder containing the formatted message and metadata
     * @param server         the Minecraft server instance
     * @param sender         the entity who sent the message (if a player, they receive their own copy)
     */
    public static void sendMessage(Message messageBuilder, MinecraftServer server, Entity sender) {
        boolean needRange = true;
        double range = 15.0;

        Collection<ServerPlayer> playerList = new ArrayList<>();
        if (messageBuilder.getChatVolume() == ChatVolumes.DIVINE_VOICE) {
            playerList = PlayerLookup.all(server);
            needRange = false;
        } else if (messageBuilder.getChatVolume() == ChatVolumes.WORLD) {
            playerList = PlayerLookup.level((ServerLevel) sender.level());
            needRange = false;
        } else if (messageBuilder.getChatChannel() == ChatChannels.GM) {
            playerList = resolveGmRecipients(server, sender, messageBuilder.getHandledMessage());
            needRange = false;
        }

        if (needRange) {
            range = switch (messageBuilder.getChatVolume()) {
                case WHISPER -> 1.5;
                case QUIET -> 5.0;
                case IN_A_LOW_VOICE -> 10.0;
                case SPEECH -> 15.0;
                case LOUD -> 30.0;
                case YELL -> 50.0;
                case SHOUT -> 100.0;
                default -> range;
            };

            playerList = PlayerLookup.around((ServerLevel) sender.level(), sender.position(), range);
        }

        Set<ServerPlayer> recipients = new HashSet<>(playerList);
        recipients.addAll(resolveListenerRecipients(server));

        if (sender instanceof ServerPlayer serverPlayer) {
            recipients.add(serverPlayer);
        }

        for (ServerPlayer player : recipients) {
            player.sendSystemMessage(messageBuilder.getHandledMessage());
        }
    }

    /**
     * Returns every online game master who has the {@code listener} flag enabled.
     * <p>
     * The result is served from {@link ListenerCache}; invalidation is expected to happen on
     * player join/leave, listener toggle, and permission changes.
     *
     * @param server the Minecraft server instance
     * @return an unmodifiable view over the listener game masters currently online
     */
    private static Set<ServerPlayer> resolveListenerRecipients(MinecraftServer server) {
        return ListenerCache.get(server);
    }

    /**
     * Resolves the recipients of a message sent to the {@link ChatChannels#GM GM} channel.
     * <p>
     * Rules:
     * <ul>
     *     <li>Every game master always sees the message.</li>
     *     <li>If the sender is a game master (i.e., a {@link ServerPlayer} with GM status),
     *         non-game-master players mentioned via {@code @Nickname} also see the message.</li>
     *     <li>If the sender is not a game master or not a player, mentions are ignored —
     *         only game masters see the message.</li>
     * </ul>
     * The sender is not included in the returned collection; their own copy is delivered separately
     * by {@link #sendMessage(Message, MinecraftServer, Entity)}.
     *
     * @param server  the Minecraft server instance
     * @param sender  the entity who sent the message
     * @param message the fully formatted message component
     * @return a collection of players who should receive the message (excluding the sender)
     */
    private static Collection<ServerPlayer> resolveGmRecipients(MinecraftServer server,
                                                                Entity sender,
                                                                Component message) {

        boolean senderIsGm = false;
        if (sender instanceof ServerPlayer) {
            senderIsGm = RolesUtil.isPlayerGameMaster((ServerPlayer) sender);
        }
        Collection<ServerPlayer> recipients = new ArrayList<>();

        for (ServerPlayer player : PlayerLookup.all(server)) {
            if (RolesUtil.isPlayerGameMaster(player)) {
                recipients.add(player);
                continue;
            }
            if (senderIsGm && isMentioned(message, player)) {
                recipients.add(player);
            }
        }
        return recipients;
    }

    /**
     * Checks whether the given message contains a plain-text mention of the player
     * in the form {@code @Nickname}.
     * <p>
     * The match is word-bounded: {@code @Nick} is treated as a mention only when it is not
     * immediately followed by another nickname character. For example, in {@code @NickExtra}
     * the substring {@code @Nick} does <em>not</em> count as a mention of {@code Nick}.
     * <p>
     * The comparison is case-sensitive and relies on {@link Component#getString()} — any
     * formatting or interactive click events attached to the mention are not inspected.
     *
     * @param message the message to scan
     * @param player  the player whose nickname is looked up
     * @return {@code true} if the message contains a valid {@code @Nickname} mention of the player
     */
    private static boolean isMentioned(Component message, ServerPlayer player) {
        String text = message.getString();
        String nick = player.getGameProfile().name();
        String needle = "@" + nick;

        int idx = 0;
        while ((idx = text.indexOf(needle, idx)) != -1) {
            int after = idx + needle.length();
            if (after >= text.length() || (!Character.isLetterOrDigit(text.charAt(after)) && text.charAt(after) != '_')) {
                return true;
            }
            idx = after;
        }
        return false;
    }
}