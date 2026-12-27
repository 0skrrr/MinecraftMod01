package dev.oskrrr.backrooms.features.wear.client;

import dev.oskrrr.backrooms.features.dna.LevelDna;
import dev.oskrrr.backrooms.features.dna.Version;
import dev.oskrrr.backrooms.features.layers.Layers;
import dev.oskrrr.backrooms.features.wear.Crookedness;
import dev.oskrrr.backrooms.features.wear.Wear;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.jspecify.annotations.Nullable;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

public record CrookedModel(BlockStateModel model, Crookedness crookedness, @Nullable Direction openSide) implements BlockStateModel {
    public static BlockStateModel at(BlockStateModel usual, BlockState state, BlockGetter blocks, BlockPos pos) {
        LevelDna dna = LevelDna.of(blocks);
        Version version = dna.versionAt(pos);
        boolean isSolid = state.isSolidRender();
        if (version.equals(Version.VANILLA) || state.isAir() || !(isSolid || standsFree(state))) {
            return usual;
        }
        Optional<Crookedness> crookedness = Crookedness.at(new Wear(dna.seed(), Layers.OVERWORLD, version.layers()), pos, isSolid);
        if (crookedness.isEmpty()) {
            return usual;
        }
        Optional<Direction> openSide = isSolid ? openSideOf(state, blocks, pos) : Optional.empty();
        return isSolid && openSide.isEmpty() ? usual : new CrookedModel(usual, crookedness.get(), openSide.orElse(null));
    }

    @Override
    public void collectParts(RandomSource random, List<BlockStateModelPart> output) {
        int first = output.size();
        model.collectParts(random, output);
        for (int index = first; index < output.size(); index++) {
            output.set(index, CrookedPart.of(output.get(index), crookedness, openSide));
        }
    }

    @Override
    public Material.Baked particleMaterial() {
        return model.particleMaterial();
    }

    @Override
    public int materialFlags() {
        return model.materialFlags();
    }

    private static boolean standsFree(BlockState state) {
        return !state.canOcclude() && !state.hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF) && !state.hasProperty(BlockStateProperties.BED_PART);
    }

    private static Optional<Direction> openSideOf(BlockState state, BlockGetter blocks, BlockPos pos) {
        return Arrays.stream(Direction.values())
                .filter(side -> Block.shouldRenderFace(state, blocks.getBlockState(pos.relative(side)), side))
                .findFirst();
    }
}
