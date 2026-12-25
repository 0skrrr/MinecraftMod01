package dev.oskrrr.backrooms.features.dna;

import dev.oskrrr.backrooms.shared.game.WorldFacts;
import net.minecraft.util.ARGB;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;

import java.util.OptionalDouble;
import java.util.OptionalInt;

public record LampHabits(OptionalInt colour, Flicker flicker, ShiningTime time) {
    static final LampHabits VANILLA = new LampHabits(OptionalInt.empty(), Flicker.STEADY, ShiningTime.ALWAYS);
    static final int COLOURLESS = 0xFFFFFF;

    private static final int STRONGEST_CHANNEL = 255;

    static LampHabits of(Block lamp, Dna<Block> vanilla, Dna<Block> dna) {
        return new LampHabits(
                colourOf(dna.changedFrom(vanilla, lamp, LampGenes.COLOUR)),
                Gene.pieceOf(Flicker.LIBRARY, dna.valueOf(lamp, LampGenes.FLICKER)).orElse(Flicker.STEADY),
                Gene.pieceOf(ShiningTime.LIBRARY, dna.valueOf(lamp, LampGenes.TIME)).orElse(ShiningTime.ALWAYS));
    }

    private static OptionalInt colourOf(OptionalDouble changed) {
        return changed.isEmpty()
                ? OptionalInt.empty()
                : OptionalInt.of(Gene.pieceOf(LampGenes.COLOURS, changed.getAsDouble()).map(LampHabits::brightest).orElse(COLOURLESS));
    }

    private static int brightest(DyeColor dye) {
        int colour = ARGB.transparent(WorldFacts.colourOf(dye));
        int strongest = Math.max(ARGB.red(colour), Math.max(ARGB.green(colour), ARGB.blue(colour)));
        return ARGB.transparent(ARGB.scaleRGB(colour, (float) STRONGEST_CHANNEL / strongest));
    }
}
