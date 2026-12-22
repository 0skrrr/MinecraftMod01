package dev.oskrrr.backrooms.features.dna;

import dev.oskrrr.backrooms.features.behaviours.Behaviour;
import dev.oskrrr.backrooms.features.behaviours.BehaviourLibrary;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.Fluid;

import java.util.Optional;
import java.util.OptionalDouble;

record FluidRules(
        OptionalDouble delay,
        OptionalDouble dropOff,
        OptionalDouble sight,
        OptionalDouble makesSources,
        Replacement<Block> sourceReaction,
        Replacement<Block> flowReaction,
        Replacement<Block> fallReaction,
        Optional<Behaviour> touch
) {
    static final FluidRules VANILLA = new FluidRules(
            OptionalDouble.empty(), OptionalDouble.empty(), OptionalDouble.empty(), OptionalDouble.empty(),
            Replacement.asUsual(), Replacement.asUsual(), Replacement.asUsual(), Optional.empty());

    static FluidRules of(Fluid fluid, Dna<Fluid> vanilla, Dna<Fluid> dna) {
        return new FluidRules(
                dna.changedFrom(vanilla, fluid, FluidGenes.DELAY),
                dna.changedFrom(vanilla, fluid, FluidGenes.DROP_OFF),
                dna.changedFrom(vanilla, fluid, FluidGenes.SIGHT),
                dna.changedFrom(vanilla, fluid, FluidGenes.MAKES_SOURCES),
                Replacement.of(fluid, FluidGenes.SOURCE_REACTION, BehaviourLibrary.leftovers(), dna),
                Replacement.of(fluid, FluidGenes.FLOW_REACTION, BehaviourLibrary.leftovers(), dna),
                Replacement.of(fluid, FluidGenes.FALL_REACTION, BehaviourLibrary.leftovers(), dna),
                FluidGenes.TOUCH.changed(fluid, vanilla, dna));
    }

    Replacement<Block> reaction(boolean isSource) {
        return isSource ? sourceReaction : flowReaction;
    }
}
