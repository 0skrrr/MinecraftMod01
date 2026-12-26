package dev.oskrrr.backrooms.features.rifts;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.oskrrr.backrooms.features.layers.Layers;

import java.util.Optional;

public record Rift(RiftSeam seam, int targetLayer, Optional<RiftSeam> otherEnd, boolean isWayBack) {
    public static final Codec<Rift> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            RiftSeam.CODEC.fieldOf("seam").forGetter(Rift::seam),
            Codec.intRange(Layers.OVERWORLD, Integer.MAX_VALUE).fieldOf("target_layer").forGetter(Rift::targetLayer),
            RiftSeam.CODEC.optionalFieldOf("other_end").forGetter(Rift::otherEnd),
            Codec.BOOL.optionalFieldOf("is_way_back", false).forGetter(Rift::isWayBack)
    ).apply(instance, Rift::new));

    public Rift(RiftSeam seam, int targetLayer) {
        this(seam, targetLayer, Optional.empty(), false);
    }

    public Rift linkedTo(RiftSeam end) {
        return new Rift(seam, targetLayer, Optional.of(end), isWayBack);
    }

    public Rift wayBackFrom(RiftSeam end, int ownLayer) {
        return new Rift(end, ownLayer, Optional.of(seam), true);
    }
}
