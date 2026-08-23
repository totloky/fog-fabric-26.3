package ru.toxic_dev.ttrpg.abilities;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

public class ManaContainer {
    private float currentMana;
    private float maxMana;
    private float concentration;

    public ManaContainer(float max) {
        this.maxMana = max;
        this.currentMana = max;
        this.concentration = 0;
    }

    @JsonCreator
    public ManaContainer(
            @JsonProperty("currentMana") float current,
            @JsonProperty("maxMana") float max,
            @JsonProperty("concentration") float concentration) {
        this.currentMana = current;
        this.maxMana = max;
        this.concentration = concentration;
    }

    public float getCurrentMana() { return currentMana; }
    public float getMaxMana() { return maxMana; }
    public float getConcentration() { return concentration; }

    public void setCurrentMana(float currentMana) { this.currentMana = Math.clamp(currentMana, 0, maxMana); }
    public void setMaxMana(float maxMana) { this.maxMana = maxMana; }
    public void setConcentration(float concentration) { this.concentration = concentration; }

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
