package dev.oskrrr.backrooms.features.copies;

import dev.oskrrr.backrooms.features.wear.BlockWear;
import dev.oskrrr.backrooms.features.wear.Wear;
import dev.oskrrr.backrooms.features.wear.WornBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;
import org.jspecify.annotations.Nullable;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public record StructureWear(ChunkAccess chunk, CopyRegion region, Wear wear) {
    public void apply(BlockWear.GroundLevel ground) {
        List<StructureBlockInfo> original = region.placed().stream().map(this::blockAt).toList();
        Set<BlockPos> touched = new HashSet<>(region.placed());
        Map<BlockPos, WornBlock> worn = BlockWear.of(wear, original)
                .flatten(ground)
                .drift((_, target) -> touched.contains(target) || region.getBlockState(target).isAir())
                .spread()
                .turn()
                .blocks();
        touched.addAll(worn.keySet());
        touched.forEach(pos -> replace(pos, worn.get(pos)));
    }

    private StructureBlockInfo blockAt(BlockPos pos) {
        BlockState state = chunk.getBlockState(pos);
        CompoundTag blockEntity = state.hasBlockEntity() ? chunk.getBlockEntityNbtForSaving(pos, region.registryAccess()) : null;
        return new StructureBlockInfo(pos, state, blockEntity);
    }

    private void replace(BlockPos pos, @Nullable WornBlock block) {
        BlockState state = block == null ? Blocks.AIR.defaultBlockState() : block.state();
        boolean isUnmoved = block != null && block.origin().equals(pos);
        if (chunk.getBlockState(pos) == state && (isUnmoved || !state.hasBlockEntity())) {
            return;
        }
        chunk.removeBlockEntity(pos);
        region.setBlock(pos, state, Block.UPDATE_CLIENTS);
        if (block != null && block.nbt() != null) {
            chunk.setBlockEntityNbt(block.at(pos).nbt());
        }
    }
}
