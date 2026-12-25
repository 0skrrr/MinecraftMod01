package dev.oskrrr.backrooms.mixin.dna.client;

import dev.oskrrr.backrooms.features.dna.BodyShape;
import dev.oskrrr.backrooms.features.dna.client.ShapedSubmit;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(ModelFeatureRenderer.Submit.class)
public class ModelSubmitMixin implements ShapedSubmit {
    @Unique
    private @Nullable BodyShape backrooms$shape;

    @Override
    public BodyShape backrooms$shape() {
        return backrooms$shape == null ? BodyShape.VANILLA : backrooms$shape;
    }

    @Override
    public void backrooms$useShape(BodyShape shape) {
        backrooms$shape = shape;
    }
}
