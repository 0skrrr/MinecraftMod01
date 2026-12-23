package dev.oskrrr.backrooms.features.dna.client;

import dev.oskrrr.backrooms.features.dna.BodyShape;
import dev.oskrrr.backrooms.features.dna.Version;
import net.minecraft.client.model.Model;
import net.minecraft.world.entity.EntityType;
import org.jspecify.annotations.Nullable;

final class DrawnCreature {
    private final EntityType<?> type;
    private final Version version;
    private final long seed;
    private @Nullable BodyShape shape;
    private Body.Pose pose = Body.Pose.UNCHANGED;

    DrawnCreature(EntityType<?> type, Version version, long seed) {
        this.type = type;
        this.version = version;
        this.seed = seed;
    }

    BodyShape shapeFirstSeenOn(Model<?> model) {
        if (shape == null) {
            shape = CreatureLooks.shapeOf(Body.of(model).anatomyOf(type), version, seed);
        }
        return shape;
    }

    void hold(Model<?> model) {
        pose = Body.takeShape(model, shapeFirstSeenOn(model));
    }

    void letGo() {
        pose.undo();
    }
}
