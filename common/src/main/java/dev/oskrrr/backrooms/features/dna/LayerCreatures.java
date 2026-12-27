package dev.oskrrr.backrooms.features.dna;

import dev.oskrrr.backrooms.features.inventions.CreatureInvention;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;

import java.util.Map;
import java.util.stream.Collectors;

record LayerCreatures(Map<EntityType<?>, CreatureRules> rules) {
    static final LayerCreatures VANILLA = new LayerCreatures(Map.of());

    static LayerCreatures of(CreatureGenes genes, int layers, Dna<EntityType<?>> dna, Map<EntityType<?>, CreatureInvention> inventions) {
        Species<EntityType<?>> species = genes.species();
        Dna<EntityType<?>> vanilla = new Dna<>(species, species.vanilla());
        Map<EntityType<?>, CreatureRules> rules = species.things().stream()
                .collect(Collectors.toMap(type -> type, type -> CreatureRules.of(type, genes, new SizeRange(layers), vanilla, dna)));
        LayerCreatures known = new LayerCreatures(Map.copyOf(rules));
        inventions.forEach((slot, invention) -> rules.put(slot, InventedRules.of(slot, invention, known)));
        return new LayerCreatures(Map.copyOf(rules));
    }

    static CreatureRules rulesOf(Entity entity) {
        return LevelDna.of(entity.level()).creaturesOf(EntityVersions.of(entity)).rulesOf(entity.getType());
    }

    CreatureRules rulesOf(EntityType<?> type) {
        return rules.getOrDefault(type, CreatureRules.VANILLA);
    }
}
