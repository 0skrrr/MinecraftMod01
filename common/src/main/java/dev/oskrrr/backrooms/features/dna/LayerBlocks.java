package dev.oskrrr.backrooms.features.dna;

import dev.oskrrr.backrooms.features.inventions.BlockInvention;
import it.unimi.dsi.fastutil.objects.Reference2ObjectMap;
import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Map;
import java.util.Optional;

public final class LayerBlocks {
    static final LayerBlocks VANILLA = new LayerBlocks(new Reference2ObjectOpenHashMap<>());

    private final Reference2ObjectMap<Block, ChangedFacts> changed;

    private LayerBlocks(Reference2ObjectMap<Block, ChangedFacts> changed) {
        this.changed = changed;
    }

    static LayerBlocks of(Species<Block> species, Dna<Block> dna, Map<Block, BlockInvention> inventions) {
        Dna<Block> vanilla = new Dna<>(species, species.vanilla());
        Reference2ObjectMap<Block, ChangedFacts> changed = new Reference2ObjectOpenHashMap<>();
        for (Block block : species.things()) {
            ChangedFacts facts = ChangedFacts.between(block, vanilla, dna);
            if (!facts.equals(ChangedFacts.NONE)) {
                changed.put(block, facts);
            }
        }
        inventions.forEach((slot, invention) -> changed.put(slot, ChangedFacts.takenFrom(invention.material(), dna)));
        return new LayerBlocks(changed);
    }

    public float hardness(BlockState state, float vanilla) {
        ChangedFacts facts = changed.get(state.getBlock());
        return facts == null ? vanilla : facts.hardness().orElse(vanilla);
    }

    public Optional<Float> changedExplosionResistance(BlockState state) {
        ChangedFacts facts = changed.get(state.getBlock());
        return facts == null ? Optional.empty() : facts.explosionResistance();
    }

    public float friction(Block block, float vanilla) {
        ChangedFacts facts = changed.get(block);
        return facts == null ? vanilla : facts.friction().orElse(vanilla);
    }

    public float speedFactor(Block block, float vanilla) {
        ChangedFacts facts = changed.get(block);
        return facts == null ? vanilla : facts.speedFactor().orElse(vanilla);
    }

    public float jumpFactor(Block block, float vanilla) {
        ChangedFacts facts = changed.get(block);
        return facts == null ? vanilla : facts.jumpFactor().orElse(vanilla);
    }

    public int lightEmission(BlockState state, int vanilla) {
        ChangedFacts facts = changed.get(state.getBlock());
        return facts == null || facts.light().isEmpty() ? vanilla : facts.light().get().emissionOf(vanilla);
    }

    private record ChangedFacts(
            Optional<Float> hardness,
            Optional<Float> explosionResistance,
            Optional<Float> friction,
            Optional<Float> speedFactor,
            Optional<Float> jumpFactor,
            Optional<Light> light
    ) {
        private static final ChangedFacts NONE = new ChangedFacts(
                Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty());

        private static ChangedFacts between(Block block, Dna<Block> vanilla, Dna<Block> dna) {
            return new ChangedFacts(
                    changed(block, BlockGenes.HARDNESS, vanilla, dna),
                    changed(block, BlockGenes.EXPLOSION_RESISTANCE, vanilla, dna),
                    changed(block, BlockGenes.FRICTION, vanilla, dna),
                    changed(block, BlockGenes.SPEED_FACTOR, vanilla, dna),
                    changed(block, BlockGenes.JUMP_FACTOR, vanilla, dna),
                    changed(block, BlockGenes.LIGHT_EMISSION, vanilla, dna)
                            .map(brightest -> new Light(BlockGenes.brightestLight(block), brightest.intValue())));
        }

        private static ChangedFacts takenFrom(Block material, Dna<Block> dna) {
            return new ChangedFacts(
                    left(material, BlockGenes.HARDNESS, dna),
                    left(material, BlockGenes.EXPLOSION_RESISTANCE, dna),
                    left(material, BlockGenes.FRICTION, dna),
                    left(material, BlockGenes.SPEED_FACTOR, dna),
                    left(material, BlockGenes.JUMP_FACTOR, dna),
                    left(material, BlockGenes.LIGHT_EMISSION, dna).map(brightest -> new Light(0, brightest.intValue())));
        }

        private static Optional<Float> left(Block material, Gene<Block> gene, Dna<Block> dna) {
            double value = dna.valueOf(material, gene);
            return Double.isNaN(value) ? Optional.empty() : Optional.of((float) value);
        }

        private static Optional<Float> changed(Block block, Gene<Block> gene, Dna<Block> vanilla, Dna<Block> dna) {
            double value = dna.valueOf(block, gene);
            return Double.compare(value, vanilla.valueOf(block, gene)) == 0 ? Optional.empty() : Optional.of((float) value);
        }
    }

    private record Light(int vanillaBrightest, int brightest) {
        private int emissionOf(int vanillaEmission) {
            return vanillaBrightest == 0 ? brightest : Math.round((float) vanillaEmission * brightest / vanillaBrightest);
        }
    }
}
