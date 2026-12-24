package dev.oskrrr.backrooms.features.dna.client;

import dev.oskrrr.backrooms.features.dna.Version;
import org.jspecify.annotations.Nullable;

record Paint(Version version, long seed, @Nullable Dye dye) {
}
