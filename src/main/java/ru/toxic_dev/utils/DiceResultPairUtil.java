package ru.toxic_dev.utils;

import net.minecraft.network.chat.MutableComponent;

/**
 * Utility class for storing and retrieving dice roll results.
 * Holds both a formatted text representation and a numeric result value.
 */
public class DiceResultPairUtil {
    private MutableComponent textResult;
    private int resultNumber;

    /**
     * Default constructor for creating an empty DiceResultPairUtil instance.
     */
    public DiceResultPairUtil() {}

    /**
     * Constructs a DiceResultPairUtil with the specified text result and numeric result.
     *
     * @param textResult the formatted text representation of the dice roll result
     * @param message the numeric result as a string (e.g., "7", "15")
     */
    public DiceResultPairUtil(MutableComponent textResult, int message) {
        this.textResult = textResult;
        this.resultNumber = message;
    }

    /**
     * Returns the formatted text representation of the dice roll result.
     *
     * @return the MutableComponent containing the formatted result with colors and brackets
     */
    public MutableComponent getTextResult() {
        return textResult;
    }

    /**
     * Returns the numeric result of the dice roll as a string.
     *
     * @return the result number as a String (e.g., "7", "15")
     */
    public String getResultNumberAsString() {
        return String.valueOf(resultNumber);
    }

    public int getResultNumber() {
        return resultNumber;
    }

    public void setTextResult(MutableComponent textResult) {
        this.textResult = textResult;
    }

    public void setResultNumber(int resultNumber) {
        this.resultNumber = resultNumber;
    }
}