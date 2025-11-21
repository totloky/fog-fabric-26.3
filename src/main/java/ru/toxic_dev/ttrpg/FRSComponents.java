package ru.toxic_dev.ttrpg;

import com.mojang.serialization.Codec;
import net.minecraft.component.ComponentType;
import net.minecraft.predicate.component.ComponentPredicateTypes;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import ru.toxic_dev.FRS;

import java.util.function.UnaryOperator;


public class FRSComponents {
    public static final ComponentType<Integer> PHYSIQUE = register("physique", builder -> builder.codec(Codec.INT));
    public static final ComponentType<Integer> FLAIR = register("flair", builder -> builder.codec(Codec.INT));
    public static final ComponentType<Integer> AGILITY = register("agility", builder -> builder.codec(Codec.INT));
    public static final ComponentType<Integer> CONSTITUTION = register("constitution", builder -> builder.codec(Codec.INT));
    public static final ComponentType<Integer> MIND = register("mind", builder -> builder.codec(Codec.INT));
    public static final ComponentType<Integer> SPIRIT = register("spirit", builder -> builder.codec(Codec.INT));


    private static <T> ComponentType<T> register(String name, UnaryOperator<ComponentType.Builder<T>> builderOperator) {
        return Registry.register(Registries.DATA_COMPONENT_TYPE,
                Identifier.of(FRS.MOD_ID.toLowerCase(), name),
                builderOperator.apply(ComponentType.builder()).build()
        );
    }

    public static void init() {

    }
}
