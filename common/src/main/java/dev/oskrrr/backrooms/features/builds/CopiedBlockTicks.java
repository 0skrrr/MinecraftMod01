package dev.oskrrr.backrooms.features.builds;

import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;
import net.minecraft.world.ticks.ScheduledTick;

import java.util.List;

public final class CopiedBlockTicks {
    private static final long RIGHT_AWAY = 0;

    private CopiedBlockTicks() {
    }

    public static void schedule(ChunkAccess chunk, List<StructureBlockInfo> copiedBlocks) {
        for (StructureBlockInfo block : copiedBlocks) {
            BlockState state = block.state();
            if (!state.getFluidState().isEmpty()) {
                chunk.getFluidTicks().schedule(new ScheduledTick<>(state.getFluidState().getType(), block.pos(), RIGHT_AWAY, RIGHT_AWAY));
            }
            if (state.getBlock() instanceof BaseFireBlock) {
                chunk.getBlockTicks().schedule(new ScheduledTick<>(state.getBlock(), block.pos(), RIGHT_AWAY, RIGHT_AWAY));
            }
        }
    }
}
