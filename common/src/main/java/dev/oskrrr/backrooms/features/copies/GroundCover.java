package dev.oskrrr.backrooms.features.copies;

import dev.oskrrr.backrooms.Constants;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;
import java.util.function.Predicate;

public record GroundCover(BlockState top, BlockState filler) {
    public static final GroundCover GRASS = of(Blocks.GRASS_BLOCK, Blocks.DIRT);

    private static final List<TaggedCover> BY_BIOME = List.of(
            new TaggedCover(tag("sand"), of(Blocks.SAND, Blocks.SANDSTONE)),
            new TaggedCover(tag("red_sand"), of(Blocks.RED_SAND, Blocks.TERRACOTTA)),
            new TaggedCover(tag("snow"), of(Blocks.SNOW_BLOCK, Blocks.DIRT)),
            new TaggedCover(tag("gravel"), of(Blocks.GRAVEL, Blocks.STONE)),
            new TaggedCover(tag("stone"), of(Blocks.STONE, Blocks.STONE)),
            new TaggedCover(tag("deepslate"), of(Blocks.DEEPSLATE, Blocks.DEEPSLATE)),
            new TaggedCover(tag("moss"), of(Blocks.MOSS_BLOCK, Blocks.STONE)),
            new TaggedCover(tag("mycelium"), of(Blocks.MYCELIUM, Blocks.DIRT)),
            new TaggedCover(tag("mud"), of(Blocks.MUD, Blocks.MUD)),
            new TaggedCover(tag("podzol"), of(Blocks.PODZOL, Blocks.DIRT)));

    public static GroundCover forBiome(Predicate<TagKey<Biome>> isInTag) {
        return BY_BIOME.stream()
                .filter(tagged -> isInTag.test(tagged.tag()))
                .map(TaggedCover::cover)
                .findFirst()
                .orElse(GRASS);
    }

    public BlockState stateAt(int y, int groundY) {
        return y == groundY ? top : filler;
    }

    static TagKey<Biome> tag(String name) {
        return TagKey.create(Registries.BIOME, Constants.id("hall_ground/" + name));
    }

    private static GroundCover of(Block top, Block filler) {
        return new GroundCover(top.defaultBlockState(), filler.defaultBlockState());
    }

    private record TaggedCover(TagKey<Biome> tag, GroundCover cover) {
    }
}
