package ru.toxic_dev.ttrpg.abilities;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

/**
 * Container for mana values for a specific magic type.
 * Stores current mana, maximum mana, and concentration values.
 */
public class ManaContainer {
    private float currentMana;
    private float maxMana;
    private float concentration;

    /**
     * Constructs a ManaContainer with the specified maximum mana.
     * Current mana is set to the maximum, concentration to zero.
     *
     * @param max the maximum mana value
     */
    public ManaContainer(float max) {
        this.maxMana = max;
        this.currentMana = max;
        this.concentration = 0;
    }

    /**
     * Constructs a ManaContainer from JSON properties.
     *
     * @param current the current mana value
     * @param max the maximum mana value
     * @param concentration the concentration value
     */
    @JsonCreator
    public ManaContainer(
            @JsonProperty("currentMana") float current,
            @JsonProperty("maxMana") float max,
            @JsonProperty("concentration") float concentration) {
        this.currentMana = current;
        this.maxMana = max;
        this.concentration = concentration;
    }

    /**
     * Returns the current mana value.
     *
     * @return the current mana
     */
    public float getCurrentMana() { return currentMana; }
    /**
     * Returns the maximum mana value.
     *
     * @return the maximum mana
     */
    public float getMaxMana() { return maxMana; }
    /**
     * Returns the concentration value.
     *
     * @return the concentration
     */
    public float getConcentration() { return concentration; }

    /**
     * Sets the current mana value, clamped between 0 and max mana.
     *
     * @param currentMana the new current mana value
     */
    public void setCurrentMana(float currentMana) { this.currentMana = Math.clamp(currentMana, 0, maxMana); }
    /**
     * Sets the maximum mana value.
     *
     * @param maxMana the new maximum mana value
     */
    public void setMaxMana(float maxMana) { this.maxMana = maxMana; }
    /**
     * Sets the concentration value.
     *
     * @param concentration the new concentration value
     */
    public void setConcentration(float concentration) { this.concentration = concentration; }

    /**
     * StreamCodec for network transmission of ManaContainer.
     */
    public static final StreamCodec<FriendlyByteBuf, ManaContainer> STREAM_CODEC =
            StreamCodec.of(
                    (buf, container) -> {
                        buf.writeFloat(container.getCurrentMana());
                        buf.writeFloat(container.getMaxMana());
                        buf.writeFloat(container.getConcentration());
                    },
                    buf -> new ManaContainer(
                            buf.readFloat(),
                            buf.readFloat(),
                            buf.readFloat()
                    )
            );
}
