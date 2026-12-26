package dev.oskrrr.backrooms.features.dna;

import dev.oskrrr.backrooms.Constants;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.DefaultAttributes;

import java.util.List;
import java.util.Optional;
import java.util.function.DoubleBinaryOperator;
import java.util.function.ToDoubleFunction;

record BodyGene(Gene<EntityType<?>> gene, List<Holder<Attribute>> attributes, AttributeModifier.Operation operation, DoubleBinaryOperator amount) {
    private static final Identifier MODIFIER = Constants.id("mutated");
    private static final double SMALLEST_MEASURE = 0.01;
    private static final double LARGEST_MEASURE = 20.0;
    private static final double LARGEST_CHANGE = 2.0;

    static BodyGene scaled(String name, ToDoubleFunction<EntityType<?>> measure, List<Holder<Attribute>> attributes) {
        return new BodyGene(
                Gene.decimal(name, SMALLEST_MEASURE, LARGEST_MEASURE, measure),
                attributes, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL,
                (vanilla, mutated) -> Math.clamp(mutated / vanilla, 1.0 / LARGEST_CHANGE, LARGEST_CHANGE) - 1.0);
    }

    static BodyGene sized(String name, ToDoubleFunction<EntityType<?>> measure, List<Holder<Attribute>> attributes) {
        return new BodyGene(
                Gene.decimal(name, SMALLEST_MEASURE, LARGEST_MEASURE, measure).mirrored(),
                attributes, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL, (vanilla, mutated) -> mutated / vanilla - 1.0);
    }

    static BodyGene proportional(String name, double min, double max, Holder<Attribute> attribute) {
        return new BodyGene(
                Gene.decimal(name, min, max, type -> vanillaValue(type, attribute)),
                List.of(attribute), AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL, (vanilla, mutated) -> mutated / vanilla - 1.0);
    }

    static BodyGene invented(String name, double min, double max, Holder<Attribute> attribute) {
        BodyGene borrowed = added(name, min, max, attribute);
        return new BodyGene(borrowed.gene().neverBorrowed(), borrowed.attributes(), borrowed.operation(), borrowed.amount());
    }

    static BodyGene added(String name, double min, double max, Holder<Attribute> attribute) {
        return new BodyGene(
                Gene.decimal(name, min, max, type -> vanillaValue(type, attribute)),
                List.of(attribute), AttributeModifier.Operation.ADD_VALUE, (vanilla, mutated) -> mutated - vanilla);
    }

    Optional<AttributeModifier> modifier(EntityType<?> type, Dna<EntityType<?>> vanilla, Dna<EntityType<?>> dna) {
        return dna.changedFrom(vanilla, type, gene).stream()
                .mapToObj(mutated -> new AttributeModifier(MODIFIER, amount.applyAsDouble(vanilla.valueOf(type, gene), mutated), operation))
                .findFirst();
    }

    @SuppressWarnings("unchecked")
    static double vanillaValue(EntityType<?> type, Holder<Attribute> attribute) {
        AttributeSupplier attributes = DefaultAttributes.getSupplier((EntityType<? extends LivingEntity>) type);
        return attributes.hasAttribute(attribute) ? attributes.getBaseValue(attribute) : Gene.ABSENT;
    }
}
