package dev.oskrrr.backrooms.features.dna;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import java.util.function.Supplier;

public final class ElementSpreading {
    private ElementSpreading() {
    }

    public static <R> R from(BlockGetter level, BlockPos pos, BlockState state, Supplier<R> work) {
        return ActiveElements.during(LevelDna.of(level).elementsAt(pos, state), work);
    }

    public static <R> R from(Level level, ItemStack item, Supplier<R> work) {
        return ActiveElements.during(LevelDna.of(level).elementsOf(ItemVersions.of(item)), work);
    }
}
