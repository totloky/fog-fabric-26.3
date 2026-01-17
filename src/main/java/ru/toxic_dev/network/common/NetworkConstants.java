package ru.toxic_dev.network.common;

import net.minecraft.util.Identifier;

import static ru.toxic_dev.FRS.MOD_ID;

public class NetworkConstants {
    public static final Identifier CHAT_MESSAGE = Identifier.of(MOD_ID.toLowerCase(), "chat_message");
    public static final Identifier STATS_ID = Identifier.of(MOD_ID.toLowerCase(), "stats");
    public static final Identifier ROLL_STAT = Identifier.of(MOD_ID.toLowerCase(), "roll_stat");

    //TTRPG ZONE
    public static final Identifier PLAYER_S2C_FRS_ATTRIBUTES_CONTAINER = Identifier.of(MOD_ID.toLowerCase(), "player_s2c_frs_attributes_container");

    //ENCOUNTER S2C ZONE
    public static final Identifier ENCOUNTER_S2C_CONTENT = Identifier.of(MOD_ID.toLowerCase(), "encounter_s2c_content");
    public static final Identifier ENCOUNTER_S2C_ENTITY_LIST = Identifier.of(MOD_ID.toLowerCase(), "encounter_s2c_entity_list");
    //public static final Identifier ENCOUNTER_S2C_NEXT_TURN = Identifier.of(MOD_ID.toLowerCase(), "encounter_s2c_next_turn");
    //public static final Identifier ENCOUNTER_CREATE_RESPONSE = Identifier.of(MOD_ID.toLowerCase(), "encounter_s2c_create_response");
    public static final Identifier ENCOUNTER_S2C_START = Identifier.of(MOD_ID.toLowerCase(), "encounter_s2c_start");
    public static final Identifier ENCOUNTER_S2C_END = Identifier.of(MOD_ID.toLowerCase(), "encounter_s2c_end");
    public static final Identifier ENCOUNTER_S2C_QUEUE_FORWARD_ENTITY = Identifier.of(MOD_ID.toLowerCase(), "encounter_s2c_queue_forward_entity");
    public static final Identifier ENCOUNTER_S2C_QUEUE_BACKWARD_ENTITY = Identifier.of(MOD_ID.toLowerCase(), "encounter_s2c_queue_backward_entity");

    //ENCOUNTER C2S ZONE
    public static final Identifier ENCOUNTER_C2S_DRAW_UP_ENCOUNTER_LIST = Identifier.of(MOD_ID.toLowerCase(), "encounter_c2s_draw_up_encounter_list");
    public static final Identifier ENCOUNTER_C2S_DRAW_UP_ENTITY_LIST = Identifier.of(MOD_ID.toLowerCase(), "encounter_c2s_draw_up_entity_list");
    public static final Identifier ENCOUNTER_C2S_ADD_ENTITIES = Identifier.of(MOD_ID.toLowerCase(), "encounter_c2s_add_entities");
    public static final Identifier ENCOUNTER_C2S_CREATE = Identifier.of(MOD_ID.toLowerCase(), "encounter_c2s_create");
    public static final Identifier ENCOUNTER_C2S_START = Identifier.of(MOD_ID.toLowerCase(), "encounter_c2s_start");
    public static final Identifier ENCOUNTER_C2S_NEXT_TURN = Identifier.of(MOD_ID.toLowerCase(), "encounter_c2s_next_turn");
    public static final Identifier ENCOUNTER_C2S_END = Identifier.of(MOD_ID.toLowerCase(), "encounter_c2s_end");
    public static final Identifier ENCOUNTER_C2S_QUEUE_FORWARD_ENTITY = Identifier.of(MOD_ID.toLowerCase(), "encounter_c2s_queue_forward_entity");
    public static final Identifier ENCOUNTER_C2S_QUEUE_BACKWARD_ENTITY = Identifier.of(MOD_ID.toLowerCase(), "encounter_c2s_queue_backward_entity");
    public static final Identifier ENCOUNTER_C2S_REMOVE_ENTITIES = Identifier.of(MOD_ID.toLowerCase(), "encounter_c2s_remove_entities");
}
