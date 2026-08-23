package ru.toxic_dev.events_sub;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.world.entity.ai.attributes.Attributes;
import ru.toxic_dev.FrsMain;
import ru.toxic_dev.network.common.PacketsS2C;
import ru.toxic_dev.network.common.sql.SQLConnection;
import ru.toxic_dev.ttrpg.ActionTypes;
import ru.toxic_dev.ttrpg.abilities.*;
import ru.toxic_dev.ttrpg.attributes.BoundedStats;
import ru.toxic_dev.ttrpg.attributes.FrsAttributesContainer;
import ru.toxic_dev.ttrpg.attributes.PlayerFrsFieldsAccessor;
import ru.toxic_dev.ttrpg.attributes.StrictStats;
import ru.toxic_dev.ttrpg.encounter.EncounterServer;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.UUID;

/**
 * Handles event subscriptions for player join and disconnect events.
 * Manages encounter synchronization and player attribute loading/saving.
 */
public class EventsSubscription {
    private static final ObjectMapper MAPPER = new ObjectMapper();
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
                for (EncounterServer encounter : FrsMain.ENCOUNTER_STORAGE.values()) {
                    PacketsS2C.sendEncounterContent(encounter, player);
                }
            }

            try (Connection connection = SQLConnection.getConnection();
                PreparedStatement preparedStatement_stats = connection.prepareStatement(
                         "SELECT * FROM public.players WHERE name = ?")) {
                preparedStatement_stats.setString(1, "totloky"); //TODO player.getName().getString());

                FrsAttributesContainer attributesContainer = PlayerFrsFieldsAccessor.getAttributes(player);
                try (ResultSet resultSet = preparedStatement_stats.executeQuery()) {
                    if (resultSet.next()) {
                        attributesContainer.setPhysique(resultSet.getInt(StrictStats.PHYSIQUE.getName()));
                        attributesContainer.setFlair(resultSet.getInt(StrictStats.FLAIR.getName()));
                        attributesContainer.setAgility(resultSet.getInt(StrictStats.AGILITY.getName()));
                        attributesContainer.setConstitution(resultSet.getInt(StrictStats.CONSTITUTION.getName()));
                        attributesContainer.setMind(resultSet.getInt(StrictStats.MIND.getName()));
                        attributesContainer.setSpirit(resultSet.getInt(StrictStats.SPIRIT.getName()));

                        //attributesContainer.setHealth(35);
                        attributesContainer.setMaxHealth(resultSet.getInt(BoundedStats.MAX_HEALTH.getName()));
                        player.getAttributes().getInstance(Attributes.MAX_HEALTH).setBaseValue(resultSet.getInt(BoundedStats.MAX_HEALTH.getName()));

                        EnumMap<MagicTypes, ManaContainer> manaMap =  new EnumMap<>(MagicTypes.class);
                        attributesContainer.setMana((new ManaPoolContainer(manaMap)));
                        attributesContainer.setWeight(0);
                        attributesContainer.setMaxWeight(resultSet.getInt(BoundedStats.MAX_WEIGHT.getName()));
                        attributesContainer.setPrimaryActions(1);
                        attributesContainer.setSecondaryActions(1);
                        PlayerFrsFieldsAccessor.setAttributes(player, attributesContainer);
                    }
                    PacketsS2C.sendPlayerContainer(attributesContainer, player);
                    PacketsS2C.sendPlayerRole(player);
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }


            ArrayList<Ability> abilities = new ArrayList<>();
            try (Connection connection = SQLConnection.getConnection();
                 PreparedStatement preparedStatement_abilities = connection.prepareStatement(
                         "SELECT a.name, a.ability_target, a.action_type, a.formula, " +
                                 "a.range, a.cooldown, a.radius, a.type, a.cost_json " +
                                 "FROM abilities a " +
                                 "JOIN player_abilities pa ON a.id = pa.ability_id " +
                                 "WHERE pa.player_name = ?")) {
                preparedStatement_abilities.setString(1, "totloky"); //TODO player.getName().getString());



                try (ResultSet resultSet = preparedStatement_abilities.executeQuery()) {
                    while (resultSet.next()) {
                        String name = resultSet.getString("name");
                        AbilityShape target = AbilityShape.valueOf(resultSet.getString("ability_target"));
                        ActionTypes actionType = ActionTypes.valueOf(resultSet.getString("action_type"));
                        String formula = resultSet.getString("formula");
                        float range = resultSet.getFloat("range");
                        float cooldown = resultSet.getFloat("cooldown");
                        float radius = resultSet.getFloat("radius");
                        AbilitiesTypes type = AbilitiesTypes.valueOf(resultSet.getString("type"));

                        String costJson = resultSet.getString("cost_json");
                        AbilityCost cost = (costJson != null) ? MAPPER.readValue(costJson, AbilityCost.class) : null;

                        Ability ability = new Ability(name, target, actionType, formula, range, cooldown, radius, type, cost);
                        abilities.add(ability);
                    }
                } catch (JsonProcessingException e) {
                    e.printStackTrace();
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }

            PlayerFrsFieldsAccessor.setAbilities(player, abilities);
            PacketsS2C.sendPlayerAbilities(abilities, player);
        });
    }

    /**
     * Registers the player disconnect event handler.
     * Notifies encounters about player disconnection and saves player data to database.
     */
    public static void subscribeDisconnectEvent() {
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
            ServerPlayer player = handler.getPlayer();
            FrsAttributesContainer container = PlayerFrsFieldsAccessor.getAttributes(player);
            if (container.getEncounter() != null) {
                FrsMain.ENCOUNTER_STORAGE.get(container.getEncounter()).notifyAboutPlayerDisconnect(player);
            }

            try (Connection connection = SQLConnection.getConnection();
                 PreparedStatement preparedStatement = connection.prepareStatement(
                         "UPDATE public.stats SET current_hp = ? WHERE player = ?")) {
                 //preparedStatement.setString(1, String.valueOf(container.getMana()));
                 preparedStatement.setString(1, String.valueOf((int) handler.player.getHealth()));
                 preparedStatement.setString(2, "totloky"); //TODO player.getName().getString());
            } catch (SQLException e) {
                e.printStackTrace();
            }
        });
    }

    public static void subscribeRespawnEvent() {
        ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> {
            FrsAttributesContainer attributesContainer = PlayerFrsFieldsAccessor.getAttributes(oldPlayer);
            PlayerFrsFieldsAccessor.setAttributes(newPlayer, attributesContainer);
            PacketsS2C.sendPlayerContainer(attributesContainer, newPlayer);
        });
    }
}