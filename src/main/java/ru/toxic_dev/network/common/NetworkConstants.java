package ru.toxic_dev.network.common;

import net.minecraft.resources.Identifier;

import static ru.toxic_dev.FrsMain.MOD_ID;

/**
 * Central registry of network channel identifiers for all custom packets.
 * Contains constants for both client-to-server (C2S) and server-to-client (S2C) communications.
 * Organizes identifiers by functionality: chat, stats, encounters, and player fields.
 */
public class NetworkConstants {

    // Chat and Stats Channels
    public static final Identifier CHAT_MESSAGE = Identifier.fromNamespaceAndPath(MOD_ID.toLowerCase(), "chat_message");
    public static final Identifier STATS_ID = Identifier.fromNamespaceAndPath(MOD_ID.toLowerCase(), "stats");
    public static final Identifier ROLL_STAT = Identifier.fromNamespaceAndPath(MOD_ID.toLowerCase(), "roll_stat");
    public static final Identifier ROLE_LEVEL = Identifier.fromNamespaceAndPath(MOD_ID.toLowerCase(), "role_level");

    // TTRPG Zone - Player fields
    public static final Identifier PLAYER_S2C_FRS_ATTRIBUTES_CONTAINER = Identifier.fromNamespaceAndPath(MOD_ID.toLowerCase(), "player_s2c_frs_attributes_container");
    public static final Identifier PLAYER_S2C_FRS_ABILITIES = Identifier.fromNamespaceAndPath(MOD_ID.toLowerCase(), "player_s2c_frs_abilities");
    public static final Identifier PLAYER_S2C_FRS_STRICT_ATTRIBUTE_UPDATE = Identifier.fromNamespaceAndPath(MOD_ID.toLowerCase(), "player_s2c_frs_strict_attribute_update");
    public static final Identifier PLAYER_S2C_FRS_BOUNDED_ATTRIBUTE_UPDATE = Identifier.fromNamespaceAndPath(MOD_ID.toLowerCase(), "player_s2c_frs_bounded_attribute_update");
    public static final Identifier MOVEMENT_POINTS_S2C = Identifier.fromNamespaceAndPath(MOD_ID.toLowerCase(), "movement_points_s2c");
    public static final Identifier ACTION_POINTS_S2C = Identifier.fromNamespaceAndPath(MOD_ID.toLowerCase(), "action_points_s2c");
    public static final Identifier ENTITY_S2C_FRS_ATTRIBUTES = Identifier.fromNamespaceAndPath(MOD_ID.toLowerCase(), "entity_s2c_frs_attributes");

    // Encounter S2C (Server to Client) Zone
    public static final Identifier ENCOUNTER_S2C_CONTENT = Identifier.fromNamespaceAndPath(MOD_ID.toLowerCase(), "encounter_s2c_content");
    public static final Identifier ENCOUNTER_S2C_ENTITY_LIST = Identifier.fromNamespaceAndPath(MOD_ID.toLowerCase(), "encounter_s2c_entity_list");
    public static final Identifier ENCOUNTER_S2C_START = Identifier.fromNamespaceAndPath(MOD_ID.toLowerCase(), "encounter_s2c_start");
    public static final Identifier ENCOUNTER_S2C_END = Identifier.fromNamespaceAndPath(MOD_ID.toLowerCase(), "encounter_s2c_end");
    public static final Identifier ENCOUNTER_S2C_QUEUE_FORWARD_ENTITY = Identifier.fromNamespaceAndPath(MOD_ID.toLowerCase(), "encounter_s2c_queue_forward_entity");
    public static final Identifier ENCOUNTER_S2C_QUEUE_BACKWARD_ENTITY = Identifier.fromNamespaceAndPath(MOD_ID.toLowerCase(), "encounter_s2c_queue_backward_entity");
    public static final Identifier ENCOUNTER_EVENT_S2C = Identifier.fromNamespaceAndPath(MOD_ID.toLowerCase(), "encounter_event_s2c");
    public static final Identifier ENCOUNTER_S2C_INITIATIVE_RESULT = Identifier.fromNamespaceAndPath(MOD_ID.toLowerCase(), "encounter_s2c_initiative_result");
    public static final Identifier ENCOUNTER_S2C_STATE = Identifier.fromNamespaceAndPath(MOD_ID.toLowerCase(), "encounter_s2c_state");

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
    public static final Identifier ENCOUNTER_C2S_REQUEST_INITIATIVE = Identifier.fromNamespaceAndPath(MOD_ID.toLowerCase(), "encounter_c2s_request_initiative");
    public static final Identifier ENCOUNTER_C2S_INITIATIVE_RESPONSE = Identifier.fromNamespaceAndPath(MOD_ID.toLowerCase(), "encounter_c2s_initiative_response");
    public static final Identifier ENCOUNTER_C2S_SORT_BY_INITIATIVE = Identifier.fromNamespaceAndPath(MOD_ID.toLowerCase(), "encounter_c2s_sort_by_initiative");
    public static final Identifier ENCOUNTER_C2S_REQUEST_SELECTED_INITIATIVE = Identifier.fromNamespaceAndPath(MOD_ID.toLowerCase(), "encounter_c2s_request_selected_initiative");

    public static final Identifier ATTRIBUTES_C2S_ASSIGN = Identifier.fromNamespaceAndPath(MOD_ID.toLowerCase(), "attributes_c2s_assign");
    public static final Identifier ATTRIBUTES_C2S_REQUEST = Identifier.fromNamespaceAndPath(MOD_ID.toLowerCase(), "attributes_c2s_request");

    // Actions Zone
    public static final Identifier WEAPON_C2S_INTERACTION = Identifier.fromNamespaceAndPath(MOD_ID.toLowerCase(), "weapon_c2s_interaction");
    public static final Identifier WEAPON_C2S_ABILITY = Identifier.fromNamespaceAndPath(MOD_ID.toLowerCase(), "weapon_c2s_ability");
    public static final Identifier WEAPON_C2S_TARGETED_ABILITY = Identifier.fromNamespaceAndPath(MOD_ID.toLowerCase(), "weapon_c2s_targeted_ability");
    public static final Identifier WEAPON_C2S_TARGETED_INTERACTION = Identifier.fromNamespaceAndPath(MOD_ID.toLowerCase(), "weapon_c2s_targeted_interaction");
    public static final Identifier ABILITY_C2S = Identifier.fromNamespaceAndPath(MOD_ID.toLowerCase(), "ability_c2s_usage");
    public static final Identifier LOAD_ABILITY_C2S = Identifier.fromNamespaceAndPath(MOD_ID.toLowerCase(), "load_ability_c2s_usage");
    public static final Identifier TARGETED_ABILITY_C2S = Identifier.fromNamespaceAndPath(MOD_ID.toLowerCase(), "targeted_ability_c2s_usage");
    public static final Identifier ENCOUNTER_EVENT_RESPONSE_C2S = Identifier.fromNamespaceAndPath(MOD_ID.toLowerCase(), "encounter_event_response_c2s");
}