package ru.toxic_dev.utils;

import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import ru.toxic_dev.ttrpg.FrsAttributesContainer;
import ru.toxic_dev.ttrpg.PlayerFrsAttributesAccessor;
import ru.toxic_dev.ttrpg.Stats;

import java.util.Arrays;

public class RollingUtil {
    public static MutableText rollStat(Stats stat, PlayerEntity player) {
        MutableText resultText = Text.literal("");
        DiceResultPairUtil diceResult = rollDice(2, 6);
        FrsAttributesContainer attributesContainer = PlayerFrsAttributesAccessor.getAttributes(player);
        int statValue = attributesContainer.getStatValue(stat);
        int resultNum = Integer.parseInt(diceResult.getResultNumber()) + statValue;

        MutableText resultNumText = Text.literal("=" + resultNum).formatted(Formatting.GOLD);
        MutableText statText = Text.literal("+" + statValue).formatted(Formatting.GOLD);
        MutableText diceResultText = diceResult.getTextResult();
        return resultText.append(diceResultText).append(statText).append(resultNumText);
    }

    public static void rollWeapon() {
    }

    /**
     * Rolls dice based on the provided expression and returns the result as formatted text.
     *
     * @param message the expression to evaluate (e.g., "2d6 + d4 - 3")
     * @return a MutableText object representing the formatted result, or null if the input is invalid
     */
    public static MutableText rollExpression(String message) {
        MutableText mutableTextResult = Text.literal("");

        MutableText outputMessageLeftSide = Text.literal("");
        MutableText outputMessageWrightSide = Text.literal("");
        message = message.replace(" ", "");
        String[] arrOperands = message.split("[+-]");
        String[] arrOperators = Arrays.stream(message.split("[^+-]")).filter(s -> !s.isEmpty()).toArray(String[]::new);

        if (arrOperators.length != arrOperands.length - 1) {
            return null;
        }

        int result = 0;
        for (int i = 0; i<=arrOperands.length-1 ;i++) {
            if (i == arrOperands.length-1) {
                outputMessageLeftSide.append(arrOperands[i]).formatted(Formatting.GOLD);
            } else {
                outputMessageLeftSide.append(arrOperands[i]).append(arrOperators[i]);
                outputMessageLeftSide.formatted(Formatting.GOLD);
            }

            if (arrOperands[i].matches("d\\d+") || arrOperands[i].matches("\\d+d\\d+")) {
                String[] diceParams;
                if (arrOperands[i].startsWith("d")) {
                    diceParams = arrOperands[i].substring(1).split("d", 2);
                } else {
                    diceParams = arrOperands[i].split("d", 2);
                }
                DiceResultPairUtil rollResult;

                //TODO Пересмотреть реализацию, какое-то Г
                if (diceParams.length == 2) {
                    rollResult = rollDice(Integer.parseInt(diceParams[0]), Integer.parseInt(diceParams[1]));
                } else {
                    rollResult = rollDice(1, Integer.parseInt(diceParams[0]));
                }

                arrOperands[i] = rollResult.getResultNumber();
                if (i == arrOperands.length-1) {
                    outputMessageWrightSide.append(rollResult.getTextResult());
                } else {
                    outputMessageWrightSide.append(rollResult.getTextResult()).append(arrOperators[i]);
                }
            } else {
                if (i == arrOperands.length-1) {
                    outputMessageWrightSide.append(arrOperands[i]);
                } else {
                    outputMessageWrightSide.append(arrOperands[i]).append(arrOperators[i]);
                }
            }
        }

        try {
            if (arrOperators.length > 0) {
                int intermediateResult = Integer.parseInt(arrOperands[0]);
                for (int i = arrOperators.length; i>0 ;i--) {
                    if (arrOperators[i-1].equals("+")) {intermediateResult += Integer.parseInt(arrOperands[i]);}
                    if (arrOperators[i-1].equals("-")) {intermediateResult -= Integer.parseInt(arrOperands[i]);}
                }
                result += intermediateResult;
            } else if (arrOperands[0].matches("\\d+")) {
                result += Integer.parseInt(arrOperands[0]);
            } else {
                return null;
            }
        } catch (Exception e) {
            return null;
        }

        MutableText mutableNumberResult = Text.literal(String.valueOf(result)).formatted(Formatting.GOLD);
        MutableText eq = Text.literal("=").formatted(Formatting.GOLD);
        return mutableTextResult.append(outputMessageLeftSide)
                .append(eq).append(outputMessageWrightSide)
                .append(eq).append(mutableNumberResult);
    }


    /**
     * Generates the result of rolling dice and returns it as a textual representation and a numeric value.
     *
     * @param diceCount the number of dice to roll
     * @param diceSide the number of sides on each die
     * @return a DiceResultPairUtil object containing the textual representation of the roll result and its numeric value
     */
    private static DiceResultPairUtil rollDice(int diceCount, int diceSide) {
        MutableText resultText = Text.literal("");
        String leftBracket = diceCount > 10 ? "{": "[";
        String wrightBracket  = diceCount > 10 ? "}": "]";
        MutableText leftBracketMutable = Text.literal(leftBracket).formatted(Formatting.GOLD);
        MutableText wrightBracketMutable = Text.literal(wrightBracket).formatted(Formatting.GOLD);
        MutableText temporaryMutable;

        int resultNumber = 0;
        resultText.append(leftBracketMutable);
        for (int i = diceCount; i>0; i--) {
            int temporary = (int) (Math.random() * diceSide + 1);
            if (diceCount <= 10) {
                if (diceSide == temporary) {
                    temporaryMutable = Text.literal(String.valueOf(temporary)).formatted(Formatting.GREEN);
                    resultText.append(temporaryMutable);
                } else if (temporary == 1) {
                    temporaryMutable = Text.literal(String.valueOf(temporary)).formatted(Formatting.RED);
                    resultText.append(temporaryMutable);
                } else {
                    temporaryMutable = Text.literal(String.valueOf(temporary)).formatted(Formatting.GOLD);
                    resultText.append(temporaryMutable);
                }
                if (i != 1) {
                    temporaryMutable = Text.literal(",").formatted(Formatting.GOLD);
                    resultText.append(temporaryMutable);
                }
            }
            resultNumber += temporary;
        }
        if (diceCount > 10) {
            resultText.append(String.valueOf(resultNumber));
        }
        resultText.append(wrightBracketMutable);

        return new DiceResultPairUtil(resultText, String.valueOf(resultNumber));
    }
}
