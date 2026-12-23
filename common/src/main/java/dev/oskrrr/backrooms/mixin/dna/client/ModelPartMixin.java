package dev.oskrrr.backrooms.mixin.dna.client;

import dev.oskrrr.backrooms.features.dna.client.ShapeablePart;
import net.minecraft.client.model.geom.ModelPart;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;

import java.util.List;
import java.util.Map;

@Mixin(ModelPart.class)
public class ModelPartMixin implements ShapeablePart {
    @Shadow
    @Final
    @Mutable
    private List<ModelPart.Cube> cubes;

    @Shadow
    @Final
    private Map<String, ModelPart> children;

    @Override
    public List<ModelPart.Cube> backrooms$cubes() {
        return cubes;
    }

    @Override
    public void backrooms$useCubes(List<ModelPart.Cube> newCubes) {
        cubes = newCubes;
    }

    @Override
    public Map<String, ModelPart> backrooms$children() {
        return children;
    }
}
