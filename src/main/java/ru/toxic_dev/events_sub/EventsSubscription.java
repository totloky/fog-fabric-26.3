package ru.toxic_dev.events_sub;

import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.network.ServerPlayerEntity;
import ru.toxic_dev.network.common.sql.SQLConnection;
import ru.toxic_dev.ttrpg.FRSAttributes;
import ru.toxic_dev.ttrpg.FRSAttributesContainer;
import ru.toxic_dev.ttrpg.FRSComponents;
import ru.toxic_dev.ttrpg.PlayerAttributesAccessor;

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
                       /*EntityAttributeInstance physiqueAttr = player.getAttributeInstance(RegistryEntry.of(FRSAttributes.PHYSIQUE));
                       physiqueAttr.setBaseValue(resultSet.getInt("physique"));*/


                       FRSAttributesContainer attributesContainer = PlayerAttributesAccessor.getAttributes(player);
                       attributesContainer.setPhysique(resultSet.getInt("physique"));
                       attributesContainer.setFlair(resultSet.getInt("flair"));
                       attributesContainer.setAgility(resultSet.getInt("agility"));
                       attributesContainer.setConstitution(resultSet.getInt("constitution"));
                       attributesContainer.setMind(resultSet.getInt("mind"));
                       attributesContainer.setSpirit(resultSet.getInt("spirit"));
                       PlayerAttributesAccessor.setAttributes(player, attributesContainer);

                       //System.out.println(resultSet.getInt("physique"));
                       /*player.setComponent(FRSComponents.PHYSIQUE, resultSet.getInt("physique"));
                       player.setComponent(FRSComponents.FLAIR, resultSet.getInt("flair"));
                       player.setComponent(FRSComponents.AGILITY, resultSet.getInt("agility"));
                       player.setComponent(FRSComponents.CONSTITUTION, resultSet.getInt("constitution"));
                       player.setComponent(FRSComponents.MIND, resultSet.getInt("mind"));
                       player.setComponent(FRSComponents.SPIRIT, resultSet.getInt("spirit"));

                       System.out.println(player.get(FRSComponents.PHYSIQUE));*/




                       /*EntityAttributeInstance flairAttr = player.getAttributeInstance(RegistryEntry.of(FRSAttributes.FLAIR));
                       flairAttr.setBaseValue(resultSet.getInt("flair"));
                       EntityAttributeInstance agilityAttr = player.getAttributeInstance(RegistryEntry.of(FRSAttributes.AGILITY));
                       agilityAttr.setBaseValue(resultSet.getInt("agility"));
                       EntityAttributeInstance constitutionAttr = player.getAttributeInstance(RegistryEntry.of(FRSAttributes.CONSTITUTION));
                       constitutionAttr.setBaseValue(resultSet.getInt("constitution"));
                       EntityAttributeInstance mindAttr = player.getAttributeInstance(RegistryEntry.of(FRSAttributes.MIND));
                       mindAttr.setBaseValue(resultSet.getInt("mind"));
                       EntityAttributeInstance spiritAttr = player.getAttributeInstance(RegistryEntry.of(FRSAttributes.SPIRIT));
                       spiritAttr.setBaseValue(resultSet.getInt("spirit"));*/

                       /*EntityAttributeInstance manaAttr = player.getAttributeInstance(RegistryEntry.of(FRSAttributes.MAX_MANA));
                       manaAttr.setBaseValue(resultSet.getInt("max_mana"));
                       EntityAttributeInstance currentManaAttr = player.getAttributeInstance(RegistryEntry.of(FRSAttributes.CURRENT_MANA));
                       currentManaAttr.setBaseValue(resultSet.getInt("current_mana"));

                       EntityAttributeInstance weightAttr = player.getAttributeInstance(RegistryEntry.of(FRSAttributes.MAX_WEIGHT));
                       weightAttr.setBaseValue(resultSet.getInt("max_weight"));  EntityAttributeInstance HealthAttr = player.getAttributeInstance(EntityAttributes.MAX_HEALTH);
                       HealthAttr.setBaseValue(resultSet.getInt("max_hp"));*/



                       //System.out.println(player.getAttributeValue(RegistryEntry.of(FRSAttributes.AGILITY)));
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
