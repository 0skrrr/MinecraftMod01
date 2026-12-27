package dev.oskrrr.backrooms.features.wear.client;

import dev.oskrrr.backrooms.features.wear.Crookedness;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.Direction;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.stream.Stream;

record CrookedPart(BlockStateModelPart part, List<BakedQuad> quads, @Nullable Direction openSide) implements BlockStateModelPart {
    static CrookedPart of(BlockStateModelPart part, Crookedness crookedness, @Nullable Direction openSide) {
        List<BakedQuad> quads = Stream.concat(Stream.of(Direction.values()).flatMap(side -> part.getQuads(side).stream()), part.getQuads(null).stream())
                .map(quad -> bend(quad, crookedness))
                .toList();
        return new CrookedPart(part, quads, openSide);
    }

    @Override
    public List<BakedQuad> getQuads(@Nullable Direction direction) {
        return direction == openSide ? quads : List.of();
    }

    @Override
    public boolean useAmbientOcclusion() {
        return false;
    }

    @Override
    public Material.Baked particleMaterial() {
        return part.particleMaterial();
    }

    @Override
    public int materialFlags() {
        return part.materialFlags();
    }

    private static BakedQuad bend(BakedQuad quad, Crookedness crookedness) {
        return new BakedQuad(
                crookedness.bend(quad.position0()), crookedness.bend(quad.position1()), crookedness.bend(quad.position2()), crookedness.bend(quad.position3()),
                quad.packedUV0(), quad.packedUV1(), quad.packedUV2(), quad.packedUV3(), quad.direction(), quad.materialInfo());
    }
}
