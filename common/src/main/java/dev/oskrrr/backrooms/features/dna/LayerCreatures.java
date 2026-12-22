package dev.oskrrr.backrooms.features.dna;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;

import java.util.Map;
import java.util.stream.Collectors;

record LayerCreatures(Map<EntityType<?>, CreatureRules> rules) {
    static final LayerCreatures VANILLA = new LayerCreatures(Map.of());

    static LayerCreatures of(CreatureGenes genes, Dna<EntityType<?>> dna) {
        Species<EntityType<?>> species = genes.species();
        Dna<EntityType<?>> vanilla = new Dna<>(species, species.vanilla());
        return new LayerCreatures(species.things().stream()
                .collect(Collectors.toUnmodifiableMap(type -> type, type -> CreatureRules.of(type, genes, vanilla, dna))));
    }

    static CreatureRules rulesOf(Entity entity) {
        return LevelDna.of(entity.level()).creaturesOf(EntityVersions.of(entity)).rulesOf(entity.getType());
    }

    CreatureRules rulesOf(EntityType<?> type) {
        return rules.getOrDefault(type, CreatureRules.VANILLA);
    }
}
