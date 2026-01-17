package ru.toxic_dev.events_sub;

import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.server.network.ServerPlayerEntity;
import ru.toxic_dev.network.common.PacketsS2C;
import ru.toxic_dev.network.common.sql.SQLConnection;
import ru.toxic_dev.ttrpg.attributes.FrsAttributesContainer;
import ru.toxic_dev.ttrpg.attributes.PlayerFrsAttributesAccessor;
import ru.toxic_dev.ttrpg.Stats;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class EventsSubscription {
    public static void subscribe() {
        subscribeJoinEvent();
        subscribeDisconnectEvent();
    }

    public static void subscribeJoinEvent() {
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            ServerPlayerEntity player = handler.player;

            try (Connection connection = SQLConnection.getConnection();
                PreparedStatement preparedStatement = connection.prepareStatement(
                    "SELECT * FROM public.stats WHERE player = ?")) {
                //TODO
                preparedStatement.setString(1, "totloky"); //player.getName().getString());

               try (ResultSet resultSet = preparedStatement.executeQuery()) {
                   if (resultSet.next()) {
                       FrsAttributesContainer attributesContainer = PlayerFrsAttributesAccessor.getAttributes(player);
                       attributesContainer.setPhysique(resultSet.getInt(Stats.PHYSIQUE.getDataBaseColumn()));
                       attributesContainer.setFlair(resultSet.getInt(Stats.FLAIR.getDataBaseColumn()));
                       attributesContainer.setAgility(resultSet.getInt(Stats.AGILITY.getDataBaseColumn()));
                       attributesContainer.setConstitution(resultSet.getInt(Stats.CONSTITUTION.getDataBaseColumn()));
                       attributesContainer.setMind(resultSet.getInt(Stats.MIND.getDataBaseColumn()));
                       attributesContainer.setSpirit(resultSet.getInt(Stats.SPIRIT.getDataBaseColumn()));
                       attributesContainer.setEncounter(null);

                       attributesContainer.setHealth(35);
                       attributesContainer.setMaxHealth(resultSet.getInt(Stats.MAX_HEALTH.getDataBaseColumn()));
                       attributesContainer.setMana(resultSet.getInt(Stats.MANA.getDataBaseColumn()));
                       attributesContainer.setMaxMana(resultSet.getInt(Stats.MAX_MANA.getDataBaseColumn()));
                       attributesContainer.setWeight(0);
                       attributesContainer.setMaxWeight(resultSet.getInt(Stats.MAX_WEIGHT.getDataBaseColumn()));
                       attributesContainer.setPrimaryActions(1);
                       attributesContainer.setSecondaryActions(1);
                       PlayerFrsAttributesAccessor.setAttributes(player, attributesContainer);

                       PacketsS2C.sendPlayerContainer(attributesContainer, player);
                    }
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        });
    }

    public static void subscribeDisconnectEvent() {
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
            /*try (Connection connection = SQLConnection.getConnection();
                 PreparedStatement preparedStatement = connection.prepareStatement(
                         "UPDATE public.stats SET current_mana = ?, current_hp = ? WHERE player = ?")) {
                 preparedStatement.setString(1, String.valueOf((int) handler.player.getAttributeValue(RegistryEntry.of(FRSAttributes.CURRENT_MANA))));
                 preparedStatement.setString(2, String.valueOf((int) handler.player.getHealth()));
                 preparedStatement.setString(3, "totloky");
            } catch (SQLException e) {
                e.printStackTrace();
            }*/
        });
    }
}
