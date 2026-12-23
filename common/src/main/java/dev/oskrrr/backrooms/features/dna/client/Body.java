package dev.oskrrr.backrooms.features.dna.client;

import com.google.common.collect.MapMaker;
import dev.oskrrr.backrooms.features.dna.Anatomy;
import dev.oskrrr.backrooms.features.dna.BodyShape;
import dev.oskrrr.backrooms.features.dna.PartShape;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

public final class Body {
    private static final Map<Model<?>, Body> KNOWN = new MapMaker().weakKeys().makeMap();
    private static final String ROOT = "root";

    private final Map<String, Limb> limbs = new TreeMap<>();
    private final Map<EntityType<?>, Anatomy> anatomies = new HashMap<>();

    private Body(ModelPart root) {
        add(ROOT, root);
    }

    static Body of(Model<?> model) {
        return KNOWN.computeIfAbsent(model, unknown -> new Body(unknown.root()));
    }

    public static Pose takeShape(Model<?> model, BodyShape shape) {
        return shape.changedParts().isEmpty() ? Pose.UNCHANGED : of(model).take(shape);
    }

    private void add(String name, ModelPart part) {
        ShapeablePart shapeable = ShapeablePart.of(part);
        limbs.putIfAbsent(name, new Limb(part, shapeable.backrooms$cubes()));
        new TreeMap<>(shapeable.backrooms$children()).forEach(this::add);
    }

    Anatomy anatomyOf(EntityType<?> type) {
        return anatomies.computeIfAbsent(type, this::readAnatomy);
    }

    private Anatomy readAnatomy(EntityType<?> type) {
        return Anatomy.of(BuiltInRegistries.ENTITY_TYPE.getKey(type).toString(), limbs.entrySet().stream()
                .filter(limb -> !limb.getValue().cubes().isEmpty())
                .collect(Collectors.toMap(Map.Entry::getKey, limb -> limb.getValue().volume())));
    }

    private Pose take(BodyShape shape) {
        List<LimbPose> before = new ArrayList<>();
        shape.changedParts().forEach((name, change) -> {
            Limb limb = limbs.get(name);
            if (limb != null) {
                before.add(LimbPose.of(limb));
                bend(limb, change);
            }
        });
        return new Pose(before);
    }

    private void bend(Limb limb, PartShape change) {
        ModelPart part = limb.part();
        part.xScale *= (float) change.width();
        part.yScale *= (float) change.height();
        part.zScale *= (float) change.depth();
        part.xRot += (float) change.lean();
        part.yRot += (float) change.turn();
        part.zRot += (float) change.roll();
        part.skipDraw |= change.isGone();
        change.looksLike().ifPresent(other -> ShapeablePart.of(part).backrooms$useCubes(cubesOf(other)));
    }

    private List<ModelPart.Cube> cubesOf(String name) {
        Limb limb = limbs.get(name);
        return limb == null ? List.of() : limb.cubes();
    }

    public record Pose(List<LimbPose> limbs) {
        public static final Pose UNCHANGED = new Pose(List.of());

        public void undo() {
            limbs.forEach(LimbPose::undo);
        }
    }

    private record Limb(ModelPart part, List<ModelPart.Cube> cubes) {
        private double volume() {
            return cubes.stream()
                    .mapToDouble(cube -> (cube.maxX - cube.minX) * (cube.maxY - cube.minY) * (cube.maxZ - cube.minZ))
                    .sum();
        }
    }

    private record LimbPose(Limb limb, PartPose pose, boolean isSkipped) {
        private static LimbPose of(Limb limb) {
            ModelPart part = limb.part();
            PartPose pose = new PartPose(part.x, part.y, part.z, part.xRot, part.yRot, part.zRot, part.xScale, part.yScale, part.zScale);
            return new LimbPose(limb, pose, part.skipDraw);
        }

        private void undo() {
            ModelPart part = limb.part();
            part.loadPose(pose);
            part.skipDraw = isSkipped;
            ShapeablePart.of(part).backrooms$useCubes(limb.cubes());
        }
    }
}
