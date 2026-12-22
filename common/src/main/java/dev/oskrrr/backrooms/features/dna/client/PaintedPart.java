package dev.oskrrr.backrooms.features.dna.client;

import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.Direction;
import org.jspecify.annotations.Nullable;

import java.util.List;

record PaintedPart(BlockStateModelPart part, Look look) implements BlockStateModelPart {
    @Override
    public List<BakedQuad> getQuads(@Nullable Direction direction) {
        return look.paint(part.getQuads(direction));
    }

    @Override
    public boolean useAmbientOcclusion() {
        return part.useAmbientOcclusion();
    }

    @Override
    public Material.Baked particleMaterial() {
        return look.paint(part.particleMaterial());
    }

    @Override
    public int materialFlags() {
        return part.materialFlags();
    }
}
