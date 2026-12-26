package dev.oskrrr.backrooms.features.wear;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;
import org.jspecify.annotations.Nullable;

public record WornBlock(BlockPos origin, BlockState state, @Nullable CompoundTag nbt) {
    boolean isFrom(int x, int y, int z) {
        return origin.getX() == x && origin.getY() == y && origin.getZ() == z;
    }

    boolean looksLike(@Nullable WornBlock other) {
        return other != null && nbt == null && other.nbt == null && state == other.state;
    }

    WornBlock with(BlockState changed) {
        return new WornBlock(origin, changed, nbt);
    }

    public StructureBlockInfo at(BlockPos pos) {
        if (nbt == null || pos.equals(origin)) {
            return new StructureBlockInfo(pos, state, nbt);
        }
        CompoundTag moved = nbt.copy();
        moved.putInt("x", pos.getX());
        moved.putInt("y", pos.getY());
        moved.putInt("z", pos.getZ());
        return new StructureBlockInfo(pos, state, moved);
    }
}
