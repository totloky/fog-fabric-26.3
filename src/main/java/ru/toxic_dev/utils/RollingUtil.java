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
    
    /**
     * Retrieves the attributes container for a living entity.
     * Supports both players and entities with the AttributesAccessor interface.
     *
     * @param entity the living entity to get attributes from
     * @return the attributes container, or null if the entity has no attributes
     */
    private static AttributesContainer getAttributesContainer(LivingEntity entity) {
        if (entity instanceof Player) {
            return PlayerFieldsAccessorUtil.getAttributes((Player) entity);
        } else if (entity instanceof AttributesAccessor) {
            AttributesContainer container = ((AttributesAccessor) entity).frs$getAttributes();
            return container;
        }
        return null;
    }


    /**
     * Rolls initiative for an entity: 2d6 + FLAIR stat.
     * If the entity has no attributes container, returns just the dice roll.
     *
     * @param entity the living entity to roll initiative for
     * @return the initiative value (2d6 + FLAIR, or just 2d6 if no attributes)
     */
    public static DiceResultPairUtil rollInitiative(LivingEntity entity) {
        DiceResultPairUtil rollResult = new DiceResultPairUtil();
        MutableComponent resultText = Component.literal("");
        DiceResultPairUtil diceResult = rollDice(2, 6);
        AttributesContainer attributesContainer = getAttributesContainer(entity);
        if (attributesContainer == null) {
            int resultNum = Integer.parseInt(diceResult.getResultNumberAsString());
            MutableComponent resultNumText = Component.literal("=" + resultNum).withStyle(ChatFormatting.GOLD);
            MutableComponent diceResultText = diceResult.getTextResult();
            resultText.append(diceResultText).append(resultNumText);
            rollResult.setTextResult(resultText);
            rollResult.setResultNumber(resultNum);
            return rollResult;
        }
        int statValue = attributesContainer.getStrictStatValue(StrictStats.FLAIR);
        int resultNum = Integer.parseInt(diceResult.getResultNumberAsString()) + statValue;

        MutableComponent resultNumText = Component.literal("=" + resultNum).withStyle(ChatFormatting.GOLD);
        MutableComponent statText = Component.literal("+" + statValue).withStyle(ChatFormatting.GOLD);
        MutableComponent diceResultText = diceResult.getTextResult();
        resultText.append(diceResultText).append(statText).append(resultNumText);
        rollResult.setTextResult(resultText);
        rollResult.setResultNumber(resultNum);
        return rollResult;
    }


    /**
     * Rolls a stat check: 2d6 + specified stat value.
     * Returns a formatted component showing the dice roll, stat bonus, and total result.
     * If the entity has no attributes container, returns just the dice roll.
     *
     * @param stat the stat to check (PHYSIQUE, FLAIR, AGILITY, etc.)
     * @param entity the living entity performing the stat check
     * @return a formatted component showing the roll result
     */
    public static DiceResultPairUtil rollStat(StrictStats stat, LivingEntity entity) {
        MutableComponent resultText = Component.literal("");
        DiceResultPairUtil diceResult = rollDice(2, 6);
        AttributesContainer attributesContainer = getAttributesContainer(entity);
        if (attributesContainer == null) {
            return diceResult;
        }
        int statValue = attributesContainer.getStrictStatValue(stat);
        int resultNum = diceResult.getResultNumber() + statValue;

        MutableComponent resultNumText = Component.literal("=" + resultNum).withStyle(ChatFormatting.GOLD);
        MutableComponent statText = Component.literal("+" + statValue).withStyle(ChatFormatting.GOLD);
        MutableComponent diceResultText = diceResult.getTextResult();
        resultText.append(diceResultText).append(statText).append(resultNumText);
        return new DiceResultPairUtil(resultText, resultNum);
    }


    /**
     * Rolls weapon damage using the weapon's damage formula.
     * Replaces stat names in the formula with the entity's actual stat values.
     * If the entity has no attributes container, rolls without stat bonuses.
     *
     * @param stack the item stack containing the weapon
     * @param entity the living entity using the weapon
     * @return a DiceResultPairUtil containing the damage roll result
     */
    public static DiceResultPairUtil rollWeaponDamage(ItemStack stack, LivingEntity entity) {
        String expression = stack.get(DataComponents.WEAPON_DATA).data().getDamageFormula();
        AttributesContainer container = getAttributesContainer(entity);
        if (container == null) {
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
     * Rolls weapon attack using the weapon's attack formula.
     * Replaces stat names in the formula with the entity's actual stat values.
     * If the entity has no attributes container, rolls without stat bonuses.
     *
     * @param stack the item stack containing the weapon
     * @param entity the living entity using the weapon
     * @return a DiceResultPairUtil containing the attack roll result
     */
    public static DiceResultPairUtil rollWeaponAttack(ItemStack stack, LivingEntity entity) {
        String expression = stack.get(DataComponents.WEAPON_DATA).data().getAttackFormula();
        AttributesContainer container = getAttributesContainer(entity);
        if (container == null) {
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
     * Extracts the numeric result from a roll component.
     * Parses the component to find the final numeric value after the last '=' sign.
     *
     * @param rollComponent the component containing the roll result
     * @return the numeric value of the roll, or 0 if parsing fails
     */
    public static int extractRollValue(MutableComponent rollComponent) {
        String text = rollComponent.getString();
        int lastEquals = text.lastIndexOf('=');
        if (lastEquals >= 0 && lastEquals < text.length() - 1) {
            try {
                return Integer.parseInt(text.substring(lastEquals + 1).trim());
            } catch (NumberFormatException e) {
                return 0;
            }
        }
        return 0;
    }


    /**
     * Rolls an ability from an item stack.
     * Extracts the ability from the item and delegates to the ability roll method.
     *
     * @param stack the item stack containing the ability
     * @param entity the living entity using the ability
     * @return a DiceResultPairUtil containing the ability roll result
     */
    public static DiceResultPairUtil rollAbility(ItemStack stack, LivingEntity entity) {
        Ability ability = stack.get(DataComponents.ITEM_ABILITY).ability();
        return rollAbility(ability, entity);
    }


    /**
     * Rolls an ability using its formula.
     * Replaces stat names in the formula with the entity's actual stat values.
     * If the entity has no attributes container, rolls without stat bonuses.
     *
     * @param ability the ability to roll
     * @param entity the living entity using the ability
     * @return a DiceResultPairUtil containing the ability roll result
     */
    public static DiceResultPairUtil rollAbility(Ability ability, LivingEntity entity) {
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
     * @return a DiceResultPairUtil object representing the formatted result with numeric value, or null if the input is invalid
     */
    public static DiceResultPairUtil rollExpression(String message) {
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

                arrOperands[i] = rollResult.getResultNumberAsString();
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
        MutableComponent finalTextResult = mutableTextResult.append(outputMessageLeftSide)
                .append(eq).append(outputMessageWrightSide)
                .append(eq).append(mutableNumberResult);
        return new DiceResultPairUtil(finalTextResult, result);
    }


    /**
     * Generates the result of rolling dice and returns it as a textual representation and a numeric value.
     *
     * @param diceCount the number of dice to roll
     * @param diceSide the number of sides on each die
     * @return a DiceResultPairUtil object containing the textual representation of the roll result and its numeric value
     */
    public static DiceResultPairUtil rollDice(int diceCount, int diceSide) {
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

        return new DiceResultPairUtil(resultText, resultNumber);
    }
}