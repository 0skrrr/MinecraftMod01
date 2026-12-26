package dev.oskrrr.backrooms.features.inventions.client;

import dev.oskrrr.backrooms.features.dna.ItemVersions;
import dev.oskrrr.backrooms.features.dna.LevelDna;
import dev.oskrrr.backrooms.features.dna.Version;
import dev.oskrrr.backrooms.features.dna.client.Look;
import dev.oskrrr.backrooms.features.dna.client.Looks;
import dev.oskrrr.backrooms.features.inventions.BlockInvention;
import dev.oskrrr.backrooms.features.inventions.Inventable;
import dev.oskrrr.backrooms.features.inventions.Invention;
import dev.oskrrr.backrooms.features.wear.client.CrookedModel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.BlockStateModelSet;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Optional;

public final class InventedLooks {
    private InventedLooks() {
    }

    public static BlockStateModel modelAt(BlockStateModel usual, BlockState state, BlockGetter blocks, BlockPos pos) {
        LevelDna dna = LevelDna.of(blocks);
        return CrookedModel.at(modelOf(usual, state, dna, dna.versionAt(pos)), state, blocks, pos);
    }

    public static BlockStateModel ordinaryModelIn(BlockStateModel usual, BlockState state, BlockGetter blocks) {
        LevelDna dna = LevelDna.of(blocks);
        return modelOf(usual, state, dna, dna.ordinary());
    }

    public static BlockStateModel shapeAt(BlockStateModel usual, BlockState state, BlockGetter blocks, BlockPos pos) {
        LevelDna dna = LevelDna.of(blocks);
        return inventionOf(state, dna, dna.versionAt(pos)).map(invention -> models().get(invention.shapeOf(state))).orElse(usual);
    }

    public static Optional<TextureAtlasSprite> dustAt(BlockState state, BlockGetter blocks, BlockPos pos) {
        LevelDna dna = LevelDna.of(blocks);
        Version version = dna.versionAt(pos);
        return inventionOf(state, dna, version).map(invention -> {
            TextureAtlasSprite sprite = models().getParticleMaterial(invention.shapeOf(state)).sprite();
            return Looks.inColoursOf(invention.colours(), dna, version).paint(sprite);
        });
    }

    public static Optional<Look> of(ItemStack stack) {
        Version version = ItemVersions.of(stack);
        BlockGetter level = Minecraft.getInstance().level;
        if (level == null || !(stack.getItem() instanceof Inventable)) {
            return Looks.of(version);
        }
        LevelDna dna = LevelDna.of(level);
        return dna.inventionsOf(version).of(stack.getItem())
                .map(Invention::colours)
                .map(colours -> Looks.inColoursOf(colours, dna, version))
                .or(() -> Looks.of(version));
    }

    private static BlockStateModel modelOf(BlockStateModel usual, BlockState state, LevelDna dna, Version version) {
        return inventionOf(state, dna, version)
                .map(invention -> Looks.paint(
                        models().get(invention.shapeOf(state)), Optional.of(Looks.inColoursOf(invention.colours(), dna, version))))
                .orElseGet(() -> Looks.paint(usual, Looks.of(dna, version)));
    }

    private static Optional<BlockInvention> inventionOf(BlockState state, LevelDna dna, Version version) {
        return state.getBlock() instanceof Inventable ? dna.inventionsOf(version).of(state.getBlock()) : Optional.empty();
    }

    private static BlockStateModelSet models() {
        return Minecraft.getInstance().getModelManager().getBlockStateModelSet();
    }
}
