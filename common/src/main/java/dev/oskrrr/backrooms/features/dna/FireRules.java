package dev.oskrrr.backrooms.features.dna;

import dev.oskrrr.backrooms.features.behaviours.Behaviour;
import dev.oskrrr.backrooms.features.behaviours.BehaviourLibrary;
import dev.oskrrr.backrooms.features.behaviours.Fuel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Optional;

record FireRules(
        int delay,
        double spread,
        double appetite,
        Replacement<Fuel> fuel,
        Optional<Block> leftover,
        boolean isWaterproof,
        Optional<Behaviour> touch
) {
    static final FireRules VANILLA = new FireRules(
            FireGenes.VANILLA_DELAY, 1.0, 1.0, Replacement.asUsual(), Optional.empty(), false, Optional.empty());

    static FireRules of(Block fire, Dna<Block> vanilla, Dna<Block> dna) {
        return new FireRules(
                (int) dna.changedFrom(vanilla, fire, FireGenes.DELAY).orElse(VANILLA.delay()),
                Math.pow(2.0, dna.changedFrom(vanilla, fire, FireGenes.SPREAD_DOUBLINGS).orElse(0.0)),
                Math.pow(2.0, dna.changedFrom(vanilla, fire, FireGenes.APPETITE_DOUBLINGS).orElse(0.0)),
                Replacement.of(fire, FireGenes.FUEL, BehaviourLibrary.fuels(), dna),
                Replacement.of(fire, FireGenes.LEFTOVER, BehaviourLibrary.leftovers(), dna).piece(),
                dna.valueOf(fire, FireGenes.WATERPROOF) == 1.0,
                FireGenes.TOUCH.changed(fire, vanilla, dna));
    }

    int oddsOf(BlockState state, int vanillaOdds, int fuelOdds) {
        if (fuel.isAsUsual()) {
            return vanillaOdds;
        }
        return fuel.piece().filter(present -> present.includes(state)).isPresent() ? fuelOdds : 0;
    }

    int rarityOfSpreading(int vanillaRarity) {
        return (int) Math.round(vanillaRarity / spread);
    }

    int rarityOfBurning(int vanillaRarity) {
        return (int) Math.round(vanillaRarity / appetite);
    }
}
