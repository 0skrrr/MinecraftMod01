package dev.oskrrr.backrooms.shared.game;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

public final class VanillaThings {
    public static final Block BLACK_CONCRETE = Blocks.BLACK_CONCRETE;
    public static final Block RED_CARPET = Blocks.RED_CARPET;
    public static final TagKey<Block> CONCRETE_POWDERS = BlockTags.CONCRETE_POWDER;
    public static final DataComponentType<SwingAnimation> ATTACK_ANIMATION = DataComponents.SWING_ANIMATION;

    private VanillaThings() {
    }
}
