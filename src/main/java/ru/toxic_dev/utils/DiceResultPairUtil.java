package ru.toxic_dev.utils;

import net.minecraft.text.MutableText;

public class DiceResultPairUtil {
    private MutableText textResult;
    private String resultNumber;

    public DiceResultPairUtil() {}

    public DiceResultPairUtil(MutableText textResult, String message) {
        this.textResult = textResult;
        this.resultNumber = message;
    }

    public MutableText getTextResult() {
        return textResult;
    }

    public String getResultNumber() {
        return resultNumber;
    }
}
