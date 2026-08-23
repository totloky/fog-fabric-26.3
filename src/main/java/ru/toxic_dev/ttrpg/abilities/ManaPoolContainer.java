package ru.toxic_dev.ttrpg.abilities;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

import java.util.EnumMap;

public class ManaPoolContainer {
    private EnumMap<MagicTypes, ManaContainer> manaMap =  new EnumMap<>(MagicTypes.class);

    public ManaPoolContainer() {
    }

    public ManaPoolContainer(EnumMap<MagicTypes, ManaContainer> manaMap) {
        this.manaMap = manaMap;
    }

    public EnumMap<MagicTypes, ManaContainer> getManaMap() {
        return manaMap;
    }

    public ManaContainer getSpecifiedMana(MagicTypes manaType) {
        for (MagicTypes magicType : MagicTypes.values()) {
            if (magicType.equals(manaType)) {
                return manaMap.get(magicType);
            }
        }
        return null;
    }

    public void setSpecifiedMana(MagicTypes manaType, ManaContainer manaContainer) {
        for (MagicTypes magicType : MagicTypes.values()) {
            if (magicType.equals(manaType)) {
                manaMap.put(manaType, manaContainer);
            }
        }
    }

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
