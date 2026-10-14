package ru.toxic_dev.ttrpg.abilities;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

import java.util.EnumMap;

/**
 * Container for mana pools across different magic types.
 * Manages separate ManaContainer instances for each MagicTypes.
 */
public class ManaPoolContainer {
    private EnumMap<MagicTypes, ManaContainer> manaMap =  new EnumMap<>(MagicTypes.class);

    /**
     * Constructs a ManaPoolContainer with empty mana pools.
     */
    public ManaPoolContainer() {
    }

    /**
     * Constructs a ManaPoolContainer with the specified mana map.
     *
     * @param manaMap the mana map by magic type
     */
    public ManaPoolContainer(EnumMap<MagicTypes, ManaContainer> manaMap) {
        this.manaMap = manaMap;
    }

    /**
     * Returns the mana map containing all mana pools.
     *
     * @return the mana map
     */
    public EnumMap<MagicTypes, ManaContainer> getManaMap() {
        return manaMap;
    }

    /**
     * Returns the mana container for a specific magic type.
     *
     * @param manaType the magic type to retrieve
     * @return the ManaContainer, or null if not found
     */
    public ManaContainer getSpecifiedMana(MagicTypes manaType) {
        for (MagicTypes magicType : MagicTypes.values()) {
            if (magicType.equals(manaType)) {
                return manaMap.get(magicType);
            }
        }
        return null;
    }

    /**
     * Sets the mana container for a specific magic type.
     *
     * @param manaType the magic type to set
     * @param manaContainer the mana container to assign
     */
    public void setSpecifiedMana(MagicTypes manaType, ManaContainer manaContainer) {
        for (MagicTypes magicType : MagicTypes.values()) {
            if (magicType.equals(manaType)) {
                manaMap.put(manaType, manaContainer);
            }
        }
    }

    /**
     * StreamCodec for network transmission of ManaPoolContainer.
     */
    public static final StreamCodec<FriendlyByteBuf, ManaPoolContainer> STREAM_CODEC =
            StreamCodec.of(
                    (buf, container) -> {
                        EnumMap<MagicTypes, ManaContainer> manaMap = container.getManaMap();
                        buf.writeVarInt(manaMap.size());
                        manaMap.forEach((type, value) -> {
                            buf.writeEnum(type);
                            ManaContainer.STREAM_CODEC.encode(buf, manaMap.get(type));
                        });
                    },
                    buf -> {
                        ManaPoolContainer container = new ManaPoolContainer();
                        int size = buf.readVarInt();
                        for (int i = 0; i < size; i++) {
                            container.getManaMap().put(
                                    buf.readEnum(MagicTypes.class),
                                    ManaContainer.STREAM_CODEC.decode(buf)
                            );
                        }
                        return container;
                    }
            );
}
