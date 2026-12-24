package dev.oskrrr.backrooms.features.dna.client;

import dev.oskrrr.backrooms.features.dna.Palette;
import net.minecraft.world.level.block.Block;

record Dye(Block source, Palette palette) {
    @Override
    public boolean equals(Object other) {
        return other instanceof Dye dye && dye.source == source;
    }

    @Override
    public int hashCode() {
        return source.hashCode();
    }
}
