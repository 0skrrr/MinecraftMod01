package dev.oskrrr.backrooms.features.dna.client;

import dev.oskrrr.backrooms.Constants;
import dev.oskrrr.backrooms.features.dna.Version;
import net.minecraft.resources.Identifier;

record SkinKey(Identifier texture, Version version, long seed) {
    Identifier paintedId() {
        String layers = version.toString().replace(',', '_');
        return Constants.id("painted/" + Long.toHexString(seed) + "/" + layers + "/" + texture.getNamespace() + "/" + texture.getPath());
    }
}
