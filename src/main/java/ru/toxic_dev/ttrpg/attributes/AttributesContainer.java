package ru.toxic_dev.ttrpg.attributes;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import ru.toxic_dev.network.common.payloads.server.PlayerAttributesPayloadS2C;
import ru.toxic_dev.ttrpg.ActionTypes;
import ru.toxic_dev.ttrpg.abilities.*;

import java.util.Optional;
import java.util.UUID;

/**
 * Container for entity attributes including stats, health, mana, weight, and encounter data.
 * Supports serialization via StreamCodec for network transmission.
 */
public class AttributesContainer {
    private int physique;
    private int flair;
    private int agility;
    private int constitution;
    private int mind;
    private int spirit;

    private float health;
    private float maxHealth;
    private ManaPoolContainer mana;
    private float weight;
    private float maxWeight;
    private int blocksSpeed;
    private EncounterData encounterData;

    /**
     * Creates a new builder for constructing an AttributesContainer.
     *
     * @return a new Builder instance
     */
    public static AttributesContainer.Builder builder() {
        return new AttributesContainer.Builder();
    }

    /**
     * Constructs an AttributesContainer from a builder.
     *
     * @param builder the builder containing attribute values
     */
    public AttributesContainer(Builder builder) {
        this.physique = builder.physique;
        this.flair = builder.flair;
        this.agility = builder.agility;
        this.constitution = builder.constitution;
        this.mind = builder.mind;
        this.spirit = builder.spirit;

        this.health = builder.health;
        this.maxHealth = builder.maxHealth;
        this.weight = builder.weight;
        this.maxWeight = builder.maxWeight;
        this.mana = builder.mana;

        this.blocksSpeed = builder.blocksSpeed;

        this.encounterData = builder.encounterData;
    }

    /**
     * Constructs an AttributesContainer with default values.
     */
    public AttributesContainer() {
        setDefaultValues();
    }

    /**
     * Sets all stats to zero and clears encounter data.
     */
    private void setDefaultValues() {
        this.physique = 0;
        this.flair = 0;
        this.agility = 0;
        this.constitution = 0;
        this.mind = 0;
        this.spirit = 0;
        this.encounterData = new EncounterData();
    }

    /**
     * Returns the physique stat value.
     *
     * @return the physique value
     */
    public int getPhysique() {
        return physique;
    }
    /**
     * Sets the physique stat value.
     *
     * @param value the new physique value
     */
    public void setPhysique(int value) {
        this.physique = value;
    }

    /**
     * Returns the flair stat value.
     *
     * @return the flair value
     */
    public int getFlair() {
        return flair;
    }
    /**
     * Sets the flair stat value.
     *
     * @param value the new flair value
     */
    public void setFlair(int value) { this.flair = value; }

    /**
     * Returns the agility stat value.
     *
     * @return the agility value
     */
    public int getAgility() {
        return agility;
    }
    /**
     * Sets the agility stat value.
     *
     * @param value the new agility value
     */
    public void setAgility(int value) {
        this.agility = value;
    }

    /**
     * Returns the constitution stat value.
     *
     * @return the constitution value
     */
    public int getConstitution() {
        return constitution;
    }
    /**
     * Sets the constitution stat value.
     *
     * @param value the new constitution value
     */
    public void setConstitution(int value) {
        this.constitution = value;
    }

    /**
     * Returns the mind stat value.
     *
     * @return the mind value
     */
    public int getMind() {
        return mind;
    }
    /**
     * Sets the mind stat value.
     *
     * @param value the new mind value
     */
    public void setMind(int value) {
        this.mind = value;
    }

    /**
     * Returns the spirit stat value.
     *
     * @return the spirit value
     */
    public int getSpirit() {
        return spirit;
    }
    /**
     * Sets the spirit stat value.
     *
     * @param value the new spirit value
     */
    public void setSpirit(int value) {
        this.spirit = value;
    }

    /**
     * Returns the current health value.
     *
     * @return the current health
     */
    public float getHealth() {
        return health;
    }
    /**
     * Sets the current health value.
     *
     * @param health the new health value
     */
    public void setHealth(int health) {
        this.health = health;
    }

    /**
     * Returns the maximum health value.
     *
     * @return the maximum health
     */
    public float getMaxHealth() {
        return maxHealth;
    }
    /**
     * Sets the maximum health value.
     *
     * @param maxHealth the new maximum health value
     */
    public void setMaxHealth(int maxHealth) {
        this.maxHealth = maxHealth;
    }

    /**
     * Returns the mana pool container.
     *
     * @return the ManaPoolContainer
     */
    public ManaPoolContainer getMana() {
        return mana;
    }

    /**
     * Sets the mana pool container.
     *
     * @param mana the new ManaPoolContainer
     */
    public void setMana(ManaPoolContainer mana) {
        this.mana = mana;
    }

    /**
     * Returns the current weight value.
     *
     * @return the current weight
     */
    public float getWeight() {
        return weight;
    }
    /**
     * Sets the current weight value.
     *
     * @param weight the new weight value
     */
    public void setWeight(int weight) {
        this.weight = weight;
    }

    /**
     * Returns the maximum weight value.
     *
     * @return the maximum weight
     */
    public float getMaxWeight() {
        return maxWeight;
    }
    /**
     * Sets the maximum weight value.
     *
     * @param maxWeight the new maximum weight value
     */
    public void setMaxWeight(int maxWeight) {
        this.maxWeight = maxWeight;
    }

    /**
     * Returns the mana pool container.
     *
     * @return the ManaPoolContainer
     */
    public ManaPoolContainer getManaContainer() {
        return mana;
    }
    /**
     * Sets the mana pool container.
     *
     * @param mana the new ManaPoolContainer
     */
    public void setManaContainer(ManaPoolContainer mana) {
        this.mana = mana;
    }

    /**
     * Returns the movement speed in blocks per action point.
     *
     * @return the blocks per action point
     */
    public int getBlocksSpeed() {
        return blocksSpeed;
    }
    /**
     * Sets the movement speed in blocks per action point.
     *
     * @param blocksSpeed the new blocks per action point value
     */
    public void setBlocksSpeed(int blocksSpeed) {
        this.blocksSpeed = blocksSpeed;
    }

    /**
     * Returns the encounter data for this entity.
     *
     * @return the EncounterData, or null if not in an encounter
     */
    public EncounterData getEncounterData() {
        return encounterData;
    }
    /**
     * Sets the encounter data for this entity.
     *
     * @param encounterData the new EncounterData
     */
    public void setEncounterData(EncounterData encounterData) {
        this.encounterData = encounterData;
    }

    /**
     * Sets the value of a specific strict stat.
     *
     * @param stat the stat to set
     * @param value the new value
     */
    public void setStrictStatValue(StrictStats stat, int value) {
        switch (stat) {
            case PHYSIQUE -> this.physique = value;
            case FLAIR -> this.flair = value;
            case AGILITY -> this.agility = value;
            case CONSTITUTION -> this.constitution = value;
            case MIND -> this.mind = value;
            case SPIRIT -> this.spirit = value;
        }
    }

    /**
     * Returns the value of a specific strict stat.
     *
     * @param stat the stat to retrieve
     * @return the stat value
     */
    public int getStrictStatValue(StrictStats stat) {
        return switch (stat) {
            case PHYSIQUE -> this.physique;
            case FLAIR -> this.flair;
            case AGILITY -> this.agility;
            case CONSTITUTION -> this.constitution;
            case MIND -> this.mind;
            case SPIRIT -> this.spirit;
        };
    }

    /**
     * Sets the value of a specific bounded stat.
     *
     * @param stat the stat to set
     * @param value the new value
     */
    public void setBoundedStatValue(BoundedStats stat, float value) {
        switch (stat) {
            case HEALTH -> this.health = value;
            case MAX_HEALTH -> this.maxHealth = value;
            case WEIGHT -> this.weight = value;
            case MAX_WEIGHT -> this.maxWeight = value;
            case ACTIONS -> this.encounterData.setActions(value);
        }
    }

    /**
     * Returns the value of a specific bounded stat.
     *
     * @param stat the stat to retrieve
     * @return the stat value
     */
    public float getBoundedStatValue(BoundedStats stat) {
        return switch (stat) {
            case HEALTH -> this.health;
            case MAX_HEALTH -> this.maxHealth;
            case WEIGHT -> this.weight;
            case MAX_WEIGHT -> this.maxWeight;
            case ACTIONS -> this.encounterData.getActions();
        };
    }

    /**
     * Builder class for constructing AttributesContainer instances.
     */
    public static class Builder {
        private int physique;
        private int flair;
        private int agility;
        private int constitution;
        private int mind;
        private int spirit;
        private float health;

        private float maxHealth;
        private ManaPoolContainer mana;
        private float weight;
        private float maxWeight;

        private EncounterData encounterData;
        private int blocksSpeed;

        /**
         * Creates a new Builder with default values.
         */
        public Builder() {

        }

        /**
         * Sets all strict stats at once.
         *
         * @param physique the physique value
         * @param flair the flair value
         * @param agility the agility value
         * @param constitution the constitution value
         * @param mind the mind value
         * @param spirit the spirit value
         * @return this builder
         */
        public AttributesContainer.Builder stats(int physique, int flair, int agility, int constitution, int mind, int spirit) {
            this.physique = physique;
            this.flair = flair;
            this.agility = agility;
            this.constitution = constitution;
            this.mind = mind;
            this.spirit = spirit;
            return this;
        }

        /**
         * Sets health values.
         *
         * @param health the current health
         * @param maxHealth the maximum health
         * @return this builder
         */
        public AttributesContainer.Builder health(float health, float maxHealth) {
            this.health = health;
            this.maxHealth = maxHealth;
            return this;
        }

        /**
         * Sets weight values.
         *
         * @param weight the current weight
         * @param maxWeight the maximum weight
         * @return this builder
         */
        public AttributesContainer.Builder weight(float weight, float maxWeight) {
            this.weight = weight;
            this.maxWeight = maxWeight;
            return this;
        }

        /**
         * Sets the mana pool container.
         *
         * @param mana the ManaPoolContainer
         * @return this builder
         */
        public AttributesContainer.Builder mana(ManaPoolContainer mana) {
            this.mana = mana;
            return this;
        }

        /**
         * Sets the movement speed.
         *
         * @param blocksPerActionPoint blocks per action point
         * @return this builder
         */
        public AttributesContainer.Builder movement(int blocksPerActionPoint) {
            this.blocksSpeed = blocksPerActionPoint;
            return this;
        }

        /**
         * Sets the encounter data.
         *
         * @param encounterData the EncounterData
         * @return this builder
         */
        public AttributesContainer.Builder encounterData(EncounterData encounterData) {
            this.encounterData = encounterData;
            return this;
        }

        /**
         * Builds the AttributesContainer.
         *
         * @return the constructed AttributesContainer
         */
        public AttributesContainer build() {
            return new AttributesContainer(this);
        }
    }

    public static final StreamCodec<RegistryFriendlyByteBuf, AttributesContainer> ATTRIBUTES_CONTAINER_STREAM_CODEC =
            StreamCodec.of(
                    (buf, container) -> {
                        // Strict stats
                        buf.writeInt(container.getPhysique());
                        buf.writeInt(container.getFlair());
                        buf.writeInt(container.getAgility());
                        buf.writeInt(container.getConstitution());
                        buf.writeInt(container.getMind());
                        buf.writeInt(container.getSpirit());

                        // Bounded stats
                        buf.writeFloat(container.getHealth());
                        buf.writeFloat(container.getMaxHealth());
                        buf.writeFloat(container.getWeight());
                        buf.writeFloat(container.getMaxWeight());
                        buf.writeInt(container.getBlocksSpeed());

                        // Mana (nullable)
                        ManaPoolContainer mana = container.getManaContainer();
                        buf.writeBoolean(mana != null);
                        if (mana != null) {
                            ManaPoolContainer.STREAM_CODEC.encode(buf, mana);
                        }

                        // Encounter data (nullable)
                        EncounterData ed = container.getEncounterData();
                        buf.writeBoolean(ed != null);
                        if (ed != null) {
                            buf.writeFloat(ed.getActions());
                            buf.writeInt(ed.getMovementPoints());
                            buf.writeInt(ed.getLastX());
                            buf.writeInt(ed.getLastY());
                            buf.writeInt(ed.getLastZ());
                            buf.writeBoolean(ed.isEncounterInProgress());
                            Optional<UUID> encounter = Optional.ofNullable(ed.getEncounter());
                            buf.writeBoolean(encounter.isPresent());
                            encounter.ifPresent(buf::writeUUID);
                        }
                    },
                    buf -> {
                        // Strict stats
                        int physique = buf.readInt();
                        int flair = buf.readInt();
                        int agility = buf.readInt();
                        int constitution = buf.readInt();
                        int mind = buf.readInt();
                        int spirit = buf.readInt();

                        // Bounded stats
                        float health = buf.readFloat();
                        float maxHealth = buf.readFloat();
                        float weight = buf.readFloat();
                        float maxWeight = buf.readFloat();
                        int blocksSpeed = buf.readInt();

                        // Mana (nullable)
                        ManaPoolContainer mana = buf.readBoolean()
                                ? ManaPoolContainer.STREAM_CODEC.decode(buf)
                                : null;

                        // Encounter data (nullable)
                        EncounterData encounterData = null;
                        if (buf.readBoolean()) {
                            float actions = buf.readFloat();
                            int movementPoints = buf.readInt();
                            int lastX = buf.readInt();
                            int lastY = buf.readInt();
                            int lastZ = buf.readInt();
                            boolean encounterInProgress = buf.readBoolean();
                            UUID encounter = buf.readBoolean() ? buf.readUUID() : null;
                            encounterData = new EncounterData(
                                    movementPoints, lastX, lastY, lastZ,
                                    actions, encounter, encounterInProgress);
                        }

                        AttributesContainer container = AttributesContainer.builder()
                                .stats(physique, flair, agility, constitution, mind, spirit)
                                .health(health, maxHealth)
                                .weight(weight, maxWeight)
                                .movement(blocksSpeed)
                                .mana(mana)
                                .encounterData(encounterData)
                                .build();

                        return container;
                    }
            );
}
