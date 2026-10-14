package ru.toxic_dev.utils;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;
import net.minecraft.world.item.ItemStack;
import ru.toxic_dev.data_components.DataComponents;
import ru.toxic_dev.ttrpg.abilities.Ability;
import ru.toxic_dev.ttrpg.attributes.AttributesContainer;
import ru.toxic_dev.utils.accessors.AttributesAccessor;
import ru.toxic_dev.utils.accessors.PlayerFieldsAccessorUtil;
import ru.toxic_dev.ttrpg.attributes.StrictStats;

import java.util.Arrays;

public class RollingUtil {
    
    private static AttributesContainer getAttributesContainer(LivingEntity entity) {
        if (entity instanceof Player) {
            return PlayerFieldsAccessorUtil.getAttributes((Player) entity);
        } else if (entity instanceof AttributesAccessor) {
            AttributesContainer container = ((AttributesAccessor) entity).frs$getAttributes();
            return container;
        }
        return null;
    }
    public static MutableComponent rollStat(StrictStats stat, LivingEntity entity) {
        MutableComponent resultText = Component.literal("");
        DiceResultPairUtil diceResult = rollDice(2, 6);
        AttributesContainer attributesContainer = getAttributesContainer(entity);
        if (attributesContainer == null) {
            // Return default roll if no attributes container
            int resultNum = Integer.parseInt(diceResult.getResultNumber());
            MutableComponent resultNumText = Component.literal("=" + resultNum).withStyle(ChatFormatting.GOLD);
            MutableComponent diceResultText = diceResult.getTextResult();
            return resultText.append(diceResultText).append(resultNumText);
        }
        int statValue = attributesContainer.getStrictStatValue(stat);
        int resultNum = Integer.parseInt(diceResult.getResultNumber()) + statValue;

        MutableComponent resultNumText = Component.literal("=" + resultNum).withStyle(ChatFormatting.GOLD);
        MutableComponent statText = Component.literal("+" + statValue).withStyle(ChatFormatting.GOLD);
        MutableComponent diceResultText = diceResult.getTextResult();
        return resultText.append(diceResultText).append(statText).append(resultNumText);
    }


    public static MutableComponent rollWeapon(ItemStack stack, LivingEntity entity) {
        String expression = stack.get(DataComponents.WEAPON_DATA).data().getDamageFormula();
        AttributesContainer container = getAttributesContainer(entity);
        if (container == null) {
            // Roll without stat bonuses if no attributes container
            return rollExpression(expression);
        }
        for (StrictStats stat: StrictStats.values()) {
            if (expression.contains(stat.getName())) {
                expression = expression.replace(stat.getName(), String.valueOf(container.getStrictStatValue(stat)));
            }
        }
        return rollExpression(expression);
    }

    public static MutableComponent rollWeaponAttack(ItemStack stack, LivingEntity entity) {
        String expression = stack.get(DataComponents.WEAPON_DATA).data().getAttackFormula();
        AttributesContainer container = getAttributesContainer(entity);
        if (container == null) {
            // Roll without stat bonuses if no attributes container
            return rollExpression(expression);
        }
        for (StrictStats stat: StrictStats.values()) {
            if (expression.contains(stat.getName())) {
                expression = expression.replace(stat.getName(), String.valueOf(container.getStrictStatValue(stat)));
            }
        }
        return rollExpression(expression);
    }


    public static MutableComponent rollAbility(ItemStack stack, LivingEntity entity) {
        Ability ability = stack.get(DataComponents.ITEM_ABILITY).ability();
        return rollAbility(ability, entity);
    }


    public static MutableComponent rollAbility(Ability ability, LivingEntity entity) {
        String expression = ability.formula();
        AttributesContainer container = getAttributesContainer(entity);
        if (container == null) {
            // Roll without stat bonuses if no attributes container
            return rollExpression(expression);
        }
        for (StrictStats stat: StrictStats.values()) {
            if (expression.contains(stat.getName())) {
                expression = expression.replace(stat.getName(), String.valueOf(container.getStrictStatValue(stat)));
            }
        }
        return rollExpression(expression);
    }


    /**
     * Rolls dice based on the provided expression and returns the result as formatted text.
     *
     * @param message the expression to evaluate (e.g., "2d6 + d4 - 3")
     * @return a MutableComponent object representing the formatted result, or null if the input is invalid
     */
    public static MutableComponent rollExpression(String message) {
        MutableComponent mutableTextResult = Component.literal("");

        MutableComponent outputMessageLeftSide = Component.literal("");
        MutableComponent outputMessageWrightSide = Component.literal("");
        message = message.replace(" ", "");
        String[] arrOperands = message.split("[+-]");
        String[] arrOperators = Arrays.stream(message.split("[^+-]")).filter(s -> !s.isEmpty()).toArray(String[]::new);

        if (arrOperators.length != arrOperands.length - 1) {
            return null;
        }

        int result = 0;
        for (int i = 0; i <= arrOperands.length - 1; i++) {
            if (i == arrOperands.length - 1) {
                outputMessageLeftSide.append(Component.literal(arrOperands[i]).withStyle(ChatFormatting.GOLD));
            } else {
                outputMessageLeftSide.append(Component.literal(arrOperands[i]).append(arrOperators[i]));
                outputMessageLeftSide.withStyle(ChatFormatting.GOLD);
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
                if (i == arrOperands.length - 1) {
                    outputMessageWrightSide.append(rollResult.getTextResult());
                } else {
                    outputMessageWrightSide.append(rollResult.getTextResult()).append(arrOperators[i]);
                }
            } else {
                if (i == arrOperands.length - 1) {
                    outputMessageWrightSide.append(Component.literal(arrOperands[i]));
                } else {
                    outputMessageWrightSide.append(Component.literal(arrOperands[i]).append(arrOperators[i]));
                }
            }
        }

        try {
            if (arrOperators.length > 0) {
                int intermediateResult = Integer.parseInt(arrOperands[0]);
                for (int i = arrOperators.length; i > 0; i--) {
                    if (arrOperators[i - 1].equals("+")) {
                        intermediateResult += Integer.parseInt(arrOperands[i]);
                    }
                    if (arrOperators[i - 1].equals("-")) {
                        intermediateResult -= Integer.parseInt(arrOperands[i]);
                    }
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

        MutableComponent mutableNumberResult = Component.literal(String.valueOf(result)).withStyle(ChatFormatting.GOLD);
        MutableComponent eq = Component.literal("=").withStyle(ChatFormatting.GOLD);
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
        MutableComponent resultText = Component.literal("");
        String leftBracket = diceCount > 10 ? "{" : "[";
        String wrightBracket = diceCount > 10 ? "}" : "]";
        MutableComponent leftBracketMutable = Component.literal(leftBracket).withStyle(ChatFormatting.GOLD);
        MutableComponent wrightBracketMutable = Component.literal(wrightBracket).withStyle(ChatFormatting.GOLD);
        MutableComponent temporaryMutable;

        int resultNumber = 0;
        resultText.append(leftBracketMutable);
        for (int i = diceCount; i > 0; i--) {
            int temporary = (int) (Math.random() * diceSide + 1);
            if (diceCount <= 10) {
                if (diceSide == temporary) {
                    temporaryMutable = Component.literal(String.valueOf(temporary)).withStyle(ChatFormatting.GREEN);
                    resultText.append(temporaryMutable);
                } else if (temporary == 1) {
                    temporaryMutable = Component.literal(String.valueOf(temporary)).withStyle(ChatFormatting.RED);
                    resultText.append(temporaryMutable);
                } else {
                    temporaryMutable = Component.literal(String.valueOf(temporary)).withStyle(ChatFormatting.GOLD);
                    resultText.append(temporaryMutable);
                }
                if (i != 1) {
                    temporaryMutable = Component.literal(",").withStyle(ChatFormatting.GOLD);
                    resultText.append(temporaryMutable);
                }
            }
            resultNumber += temporary;
        }
        if (diceCount > 10) {
            resultText.append(Component.literal(String.valueOf(resultNumber)));
        }
        resultText.append(wrightBracketMutable);

        return new DiceResultPairUtil(resultText, String.valueOf(resultNumber));
    }
}