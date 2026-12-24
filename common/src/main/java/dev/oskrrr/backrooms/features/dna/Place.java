package dev.oskrrr.backrooms.features.dna;

import dev.oskrrr.backrooms.Constants;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.attribute.EnvironmentAttribute;
import net.minecraft.world.attribute.EnvironmentAttributeMap;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.dimension.BuiltinDimensionTypes;
import net.minecraft.world.level.dimension.DimensionType;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

record Place(EnvironmentAttributeMap dimension, EnvironmentAttributeMap biome, List<String> traits) {
    static final String LAYER = Constants.id("void").toString();

    private static final ResourceKey<DimensionType> LAYER_TYPE = ResourceKey.create(Registries.DIMENSION_TYPE, Constants.id("void"));

    static Map<String, Place> allIn(HolderLookup.Provider registries) {
        Optional<? extends HolderLookup.RegistryLookup<Biome>> biomes = registries.lookup(Registries.BIOME);
        Optional<? extends HolderLookup.RegistryLookup<DimensionType>> dimensions = registries.lookup(Registries.DIMENSION_TYPE);
        if (biomes.isEmpty() || dimensions.isEmpty()) {
            return Map.of();
        }
        return biomes.get().listElements()
                .filter(biome -> dimensions.get().get(dimensionOf(biome)).isPresent())
                .collect(Collectors.toMap(
                        biome -> biome.key().identifier().toString(),
                        biome -> of(dimensions.get().getOrThrow(dimensionOf(biome)).value(), biome.value())));
    }

    private static ResourceKey<DimensionType> dimensionOf(Holder.Reference<Biome> biome) {
        if (biome.key().identifier().toString().equals(LAYER)) {
            return LAYER_TYPE;
        }
        if (biome.is(BiomeTags.IS_NETHER)) {
            return BuiltinDimensionTypes.NETHER;
        }
        return biome.is(BiomeTags.IS_END) ? BuiltinDimensionTypes.END : BuiltinDimensionTypes.OVERWORLD;
    }

    static Place of(DimensionType dimension, Biome biome) {
        return new Place(dimension.attributes(), biome.getAttributes(), List.of(
                "sky:" + dimension.skybox().getSerializedName(),
                "skylight:" + dimension.hasSkyLight(),
                "ceiling:" + dimension.hasCeiling(),
                "fixed_time:" + dimension.hasFixedTime()));
    }

    <V> V valueOf(EnvironmentAttribute<V> attribute) {
        return biome.applyModifier(attribute, dimension.applyModifier(attribute, attribute.defaultValue()));
    }
}
