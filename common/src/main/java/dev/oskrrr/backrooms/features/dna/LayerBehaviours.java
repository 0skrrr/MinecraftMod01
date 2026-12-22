package dev.oskrrr.backrooms.features.dna;

import dev.oskrrr.backrooms.features.behaviours.Behaviour;
import dev.oskrrr.backrooms.features.behaviours.Trigger;
import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;
import net.minecraft.world.level.block.Block;

import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;

final class LayerBehaviours {
    static final LayerBehaviours VANILLA = new LayerBehaviours(Map.of());

    private final Map<Trigger, Map<Block, Optional<Behaviour>>> changed;

    private LayerBehaviours(Map<Trigger, Map<Block, Optional<Behaviour>>> changed) {
        this.changed = changed;
    }

    static LayerBehaviours of(Species<Block> species, Dna<Block> dna) {
        Dna<Block> vanilla = new Dna<>(species, species.vanilla());
        Map<Trigger, Map<Block, Optional<Behaviour>>> changed = new EnumMap<>(Trigger.class);
        for (BehaviourGenes genes : BehaviourGenes.ALL) {
            Map<Block, Optional<Behaviour>> blocks = new Reference2ObjectOpenHashMap<>();
            for (Block block : species.things()) {
                Optional<Behaviour> behaviour = genes.genes().changed(block, vanilla, dna);
                if (behaviour.isPresent()) {
                    blocks.put(block, behaviour);
                }
            }
            changed.put(genes.trigger(), blocks);
        }
        return new LayerBehaviours(changed);
    }

    Optional<Behaviour> changed(Trigger trigger, Block block) {
        return changed.getOrDefault(trigger, Map.of()).getOrDefault(block, Optional.empty());
    }
}
