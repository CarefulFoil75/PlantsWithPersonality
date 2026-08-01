package net.carefulfoil75.core;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import java.util.List;

public record GrowingConditions(List<Integer> light, List<Integer> moisture, List<Integer> soil) {
    public static final Codec<GrowingConditions> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.INT.listOf().fieldOf("light").forGetter(GrowingConditions::light),
            Codec.INT.listOf().fieldOf("moisture").forGetter(GrowingConditions::moisture),
            Codec.INT.listOf().fieldOf("soil").forGetter(GrowingConditions::soil)
    ).apply(instance, GrowingConditions::new));
}