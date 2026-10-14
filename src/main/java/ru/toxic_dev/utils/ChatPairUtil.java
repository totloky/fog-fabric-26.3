package ru.toxic_dev.utils;

import ru.toxic_dev.chat.enums.IChatParam;

/**
 * Generic utility class for storing a parameter and message pair.
 * Used for chat message processing where a parameter (like volume or channel)
 * is paired with the processed message string.
 *
 * @param <Param> the parameter type, must implement IChatParam
 */
public class ChatPairUtil<Param extends IChatParam>{
    private Param param;
    private String message;

    /**
     * Default constructor for creating an empty ChatPairUtil instance.
     */
    public ChatPairUtil() {}

    /**
     * Constructs a ChatPairUtil with the specified parameter and message.
     *
     * @param cp the parameter value
     * @param s the message string
     */
    public ChatPairUtil(Param cp, String s) {
        this.param = cp;
        this.message = s;
    }

    /**
     * Returns the parameter value.
     *
     * @return the parameter
     */
    public Param getParam() {
        return param;
    }

    /**
     * Returns the message string.
     *
     * @return the message
     */
    public String getMessage() {
        return message;
    }

    /**
     * Sets the parameter value.
     *
     * @param param the new parameter value
     */
    public void setParam(Param param) {
        this.param = param;
    }

    /**
     * Sets the message string.
     *
     * @param message the new message string
     */
    public void setMessage(String message) {
        this.message = message;
    }
}
