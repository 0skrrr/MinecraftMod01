package dev.oskrrr.backrooms.features.rifts;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.oskrrr.backrooms.features.layers.Layers;

public record Rift(RiftSeam seam, int targetLayer) {
    public static final Codec<Rift> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            RiftSeam.CODEC.fieldOf("seam").forGetter(Rift::seam),
            Codec.intRange(Layers.FIRST_LAYER, Integer.MAX_VALUE).fieldOf("target_layer").forGetter(Rift::targetLayer)
    ).apply(instance, Rift::new));
}
