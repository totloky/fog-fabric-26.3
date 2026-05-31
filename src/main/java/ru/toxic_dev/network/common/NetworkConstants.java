package ru.toxic_dev.network.common;

import net.minecraft.resources.Identifier;

import static ru.toxic_dev.FRS.MOD_ID;

/**
 * Central registry of network channel identifiers for all custom packets.
 * Contains constants for both client-to-server (C2S) and server-to-client (S2C) communications.
 * Organizes identifiers by functionality: chat, stats, encounters, and player attributes.
 */
public class NetworkConstants {

    // Chat and Stats Channels
    public static final Identifier CHAT_MESSAGE = Identifier.fromNamespaceAndPath(MOD_ID.toLowerCase(), "chat_message");
    public static final Identifier STATS_ID = Identifier.fromNamespaceAndPath(MOD_ID.toLowerCase(), "stats");
    public static final Identifier ROLL_STAT = Identifier.fromNamespaceAndPath(MOD_ID.toLowerCase(), "roll_stat");
    public static final Identifier ROLE_LEVEL = Identifier.fromNamespaceAndPath(MOD_ID.toLowerCase(), "role_level");

    // TTRPG Zone - Player Attributes
    public static final Identifier PLAYER_S2C_FRS_ATTRIBUTES_CONTAINER = Identifier.fromNamespaceAndPath(MOD_ID.toLowerCase(), "player_s2c_frs_attributes_container");
    public static final Identifier PLAYER_S2C_FRS_ATTRIBUTE_UPDATE = Identifier.fromNamespaceAndPath(MOD_ID.toLowerCase(), "player_s2c_frs_attribute_update");

    // Encounter S2C (Server to Client) Zone
    public static final Identifier ENCOUNTER_S2C_CONTENT = Identifier.fromNamespaceAndPath(MOD_ID.toLowerCase(), "encounter_s2c_content");
    public static final Identifier ENCOUNTER_S2C_ENTITY_LIST = Identifier.fromNamespaceAndPath(MOD_ID.toLowerCase(), "encounter_s2c_entity_list");
    public static final Identifier ENCOUNTER_S2C_START = Identifier.fromNamespaceAndPath(MOD_ID.toLowerCase(), "encounter_s2c_start");
    public static final Identifier ENCOUNTER_S2C_END = Identifier.fromNamespaceAndPath(MOD_ID.toLowerCase(), "encounter_s2c_end");
    public static final Identifier ENCOUNTER_S2C_QUEUE_FORWARD_ENTITY = Identifier.fromNamespaceAndPath(MOD_ID.toLowerCase(), "encounter_s2c_queue_forward_entity");
    public static final Identifier ENCOUNTER_S2C_QUEUE_BACKWARD_ENTITY = Identifier.fromNamespaceAndPath(MOD_ID.toLowerCase(), "encounter_s2c_queue_backward_entity");

    // Encounter C2S (Client to Server) Zone
    public static final Identifier ENCOUNTER_C2S_DRAW_UP_ENCOUNTER_LIST = Identifier.fromNamespaceAndPath(MOD_ID.toLowerCase(), "encounter_c2s_draw_up_encounter_list");
    public static final Identifier ENCOUNTER_C2S_DRAW_UP_ENTITY_LIST = Identifier.fromNamespaceAndPath(MOD_ID.toLowerCase(), "encounter_c2s_draw_up_entity_list");
    public static final Identifier ENCOUNTER_C2S_ADD_ENTITIES = Identifier.fromNamespaceAndPath(MOD_ID.toLowerCase(), "encounter_c2s_add_entities");
    public static final Identifier ENCOUNTER_C2S_CREATE = Identifier.fromNamespaceAndPath(MOD_ID.toLowerCase(), "encounter_c2s_create");
    public static final Identifier ENCOUNTER_C2S_START = Identifier.fromNamespaceAndPath(MOD_ID.toLowerCase(), "encounter_c2s_start");
    public static final Identifier ENCOUNTER_C2S_NEXT_TURN = Identifier.fromNamespaceAndPath(MOD_ID.toLowerCase(), "encounter_c2s_next_turn");
    public static final Identifier ENCOUNTER_C2S_END = Identifier.fromNamespaceAndPath(MOD_ID.toLowerCase(), "encounter_c2s_end");
    public static final Identifier ENCOUNTER_C2S_QUEUE_FORWARD_ENTITY = Identifier.fromNamespaceAndPath(MOD_ID.toLowerCase(), "encounter_c2s_queue_forward_entity");
    public static final Identifier ENCOUNTER_C2S_QUEUE_BACKWARD_ENTITY = Identifier.fromNamespaceAndPath(MOD_ID.toLowerCase(), "encounter_c2s_queue_backward_entity");
    public static final Identifier ENCOUNTER_C2S_REMOVE_ENTITIES = Identifier.fromNamespaceAndPath(MOD_ID.toLowerCase(), "encounter_c2s_remove_entities");

    public static final Identifier WEAPON_INTERACTION = Identifier.fromNamespaceAndPath(MOD_ID.toLowerCase(), "weapon_c2s_interaction");
    public static final Identifier WEAPON_TARGETED_INTERACTION = Identifier.fromNamespaceAndPath(MOD_ID.toLowerCase(), "weapon_c2s_targeted_interaction");;
}