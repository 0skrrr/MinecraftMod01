package dev.oskrrr.backrooms.features.behaviours;

import dev.oskrrr.backrooms.shared.game.VanillaThings;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public enum Fuel {
    WOOL(BlockTags.WOOL),
    LEAVES(BlockTags.LEAVES),
    LOGS(BlockTags.LOGS),
    CROPS(BlockTags.CROPS),
    GLASS(BlockTags.IMPERMEABLE),
    TERRACOTTA(BlockTags.TERRACOTTA),
    ICE(BlockTags.ICE),
    STONE_BRICKS(BlockTags.STONE_BRICKS),
    CONCRETE_POWDER(VanillaThings.CONCRETE_POWDERS),
    WALLS(BlockTags.WALLS),
    COPPER(BlockTags.COPPER);

    private final TagKey<Block> blocks;

    Fuel(TagKey<Block> blocks) {
        this.blocks = blocks;
    }

    public boolean includes(BlockState state) {
        return state.is(blocks) && state.getFluidState().isEmpty();
    }
}
