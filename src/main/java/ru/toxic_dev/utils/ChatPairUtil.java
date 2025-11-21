package ru.toxic_dev.utils;

import ru.toxic_dev.chat.enums.IChatParam;

public class ChatPairUtil<Param extends IChatParam>{
    private Param param;
    private String message;

    public ChatPairUtil() {}

    public ChatPairUtil(Param cp, String s) {
        this.param = cp;
        this.message = s;
    }

    public Param getParam() {
        return param;
    }

    public String getMessage() {
        return message;
    }

    public void setParam(Param param) {
        this.param = param;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
