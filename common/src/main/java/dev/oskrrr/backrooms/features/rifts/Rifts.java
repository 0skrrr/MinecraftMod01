package dev.oskrrr.backrooms.features.rifts;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public final class Rifts {
    private Rifts() {
    }

    public static void open(ServerLevel level, Rift rift) {
        RiftData.add(level, rift);
        RiftSync.sendToWatchers(level, rift);
    }

    public static boolean canOpen(BlockGetter level, RiftSeam seam) {
        return seam.openBlocks().stream().allMatch(pos -> level.isInsideBuildHeight(pos) && isOpen(level.getBlockState(pos)))
                && seam.supportingBlocks().stream().allMatch(pos -> isSupport(level, seam, pos));
    }

    static boolean isOpen(BlockState state) {
        return state.isAir() || state.is(Blocks.WATER);
    }

    private static boolean isSupport(BlockGetter level, RiftSeam seam, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return state.isFaceSturdy(level, pos, seam.face());
    }
}
