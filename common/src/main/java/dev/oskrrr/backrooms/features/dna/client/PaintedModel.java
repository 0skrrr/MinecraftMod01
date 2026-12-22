package dev.oskrrr.backrooms.features.dna.client;

import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.util.RandomSource;

import java.util.List;

record PaintedModel(BlockStateModel model, Look look) implements BlockStateModel {
    @Override
    public void collectParts(RandomSource random, List<BlockStateModelPart> output) {
        int first = output.size();
        model.collectParts(random, output);
        for (int index = first; index < output.size(); index++) {
            output.set(index, new PaintedPart(output.get(index), look));
        }
    }

    @Override
    public Material.Baked particleMaterial() {
        return look.paint(model.particleMaterial());
    }

    @Override
    public int materialFlags() {
        return model.materialFlags();
    }
}
