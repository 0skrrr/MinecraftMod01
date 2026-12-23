package dev.oskrrr.backrooms.features.dna.client;

import net.minecraft.client.model.geom.ModelPart;

import java.util.List;
import java.util.Map;

public interface ShapeablePart {
    static ShapeablePart of(ModelPart part) {
        return (ShapeablePart) (Object) part;
    }

    List<ModelPart.Cube> backrooms$cubes();

    void backrooms$useCubes(List<ModelPart.Cube> cubes);

    Map<String, ModelPart> backrooms$children();
}
