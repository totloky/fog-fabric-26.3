package ru.toxic_dev.events_sub;

import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.world.entity.ai.attributes.Attributes;
import ru.toxic_dev.FRS;
import ru.toxic_dev.network.common.PacketsS2C;
import ru.toxic_dev.network.common.sql.SQLConnection;
import ru.toxic_dev.ttrpg.attributes.BoundedStats;
import ru.toxic_dev.ttrpg.attributes.FrsAttributesContainer;
import ru.toxic_dev.ttrpg.attributes.PlayerFrsAttributesAccessor;
import ru.toxic_dev.ttrpg.attributes.StrictStats;
import ru.toxic_dev.ttrpg.encounter.EncounterServer;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Handles event subscriptions for player join and disconnect events.
 * Manages encounter synchronization and player attribute loading/saving.
 */
public class EventsSubscription {

    /**
     * Registers all event handlers for the mod.
     */
    public static void subscribe() {
        subscribeJoinEvent();
        subscribeDisconnectEvent();
        subscribeRespawnEvent();
    }

    /**
     * Registers the player join event handler.
     * Loads player attributes from database and synchronizes encounter data.
     */
    public static void subscribeJoinEvent() {
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            ServerPlayer player = handler.getPlayer();
            if (player.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER)) {
                for (EncounterServer encounter : FRS.ENCOUNTER_STORAGE.values()) {
                    PacketsS2C.sendEncounterContent(encounter, player);
                }
            }

            try (Connection connection = SQLConnection.getConnection();
                 PreparedStatement preparedStatement = connection.prepareStatement(
                         "SELECT * FROM public.stats WHERE player = ?")) {
                preparedStatement.setString(1, "totloky"); //TODO player.getName().getString());

                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    if (resultSet.next()) {
                        FrsAttributesContainer attributesContainer = PlayerFrsAttributesAccessor.getAttributes(player);
                        attributesContainer.setPhysique(resultSet.getInt(StrictStats.PHYSIQUE.getName()));
                        attributesContainer.setFlair(resultSet.getInt(StrictStats.FLAIR.getName()));
                        attributesContainer.setAgility(resultSet.getInt(StrictStats.AGILITY.getName()));
                        attributesContainer.setConstitution(resultSet.getInt(StrictStats.CONSTITUTION.getName()));
                        attributesContainer.setMind(resultSet.getInt(StrictStats.MIND.getName()));
                        attributesContainer.setSpirit(resultSet.getInt(StrictStats.SPIRIT.getName()));

                        //attributesContainer.setHealth(35);
                        attributesContainer.setMaxHealth(resultSet.getInt(BoundedStats.MAX_HEALTH.getName()));
                        player.getAttributes().getInstance(Attributes.MAX_HEALTH).setBaseValue(resultSet.getInt(BoundedStats.MAX_HEALTH.getName()));

                        attributesContainer.setMana(resultSet.getInt(BoundedStats.MANA.getName()));
                        attributesContainer.setMaxMana(resultSet.getInt(BoundedStats.MAX_MANA.getName()));
                        attributesContainer.setWeight(0);
                        attributesContainer.setMaxWeight(resultSet.getInt(BoundedStats.MAX_WEIGHT.getName()));
                        attributesContainer.setPrimaryActions(1);
                        attributesContainer.setSecondaryActions(1);
                        PlayerFrsAttributesAccessor.setAttributes(player, attributesContainer);

                        PacketsS2C.sendPlayerContainer(attributesContainer, player);
                        PacketsS2C.sendPlayerRole(player);
                    }
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        });
    }

    /**
     * Registers the player disconnect event handler.
     * Notifies encounters about player disconnection and saves player data to database.
     */
    public static void subscribeDisconnectEvent() {
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
            ServerPlayer player = handler.getPlayer();
            FrsAttributesContainer container = PlayerFrsAttributesAccessor.getAttributes(player);
            if (container.getEncounter() != null) {
                FRS.ENCOUNTER_STORAGE.get(container.getEncounter()).notifyAboutPlayerDisconnect(player);
            }

            try (Connection connection = SQLConnection.getConnection();
                 PreparedStatement preparedStatement = connection.prepareStatement(
                         "UPDATE public.stats SET current_mana = ?, current_hp = ? WHERE player = ?")) {
                 preparedStatement.setString(1, String.valueOf(container.getMana()));
                 preparedStatement.setString(2, String.valueOf((int) handler.player.getHealth()));
                 preparedStatement.setString(3, "totloky"); //TODO player.getName().getString());
            } catch (SQLException e) {
                e.printStackTrace();
            }
        });
    }

    public static void subscribeRespawnEvent() {
        ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> {
            FrsAttributesContainer attributesContainer = PlayerFrsAttributesAccessor.getAttributes(oldPlayer);
            PlayerFrsAttributesAccessor.setAttributes(newPlayer, attributesContainer);
            PacketsS2C.sendPlayerContainer(attributesContainer, newPlayer);
        });
    }
}