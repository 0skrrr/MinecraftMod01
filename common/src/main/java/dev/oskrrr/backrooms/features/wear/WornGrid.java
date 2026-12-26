package dev.oskrrr.backrooms.features.wear;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import org.jspecify.annotations.Nullable;

import java.util.Collection;
import java.util.function.BiConsumer;

public final class WornGrid {
    private final BoundingBox box;
    private final WornBlock[] blocks;

    private WornGrid(BoundingBox box, WornBlock[] blocks) {
        this.box = box;
        this.blocks = blocks;
    }

    static WornGrid covering(Collection<BlockPos> positions, int margin) {
        BoundingBox box = BoundingBox.encapsulatingPositions(positions).orElseGet(() -> new BoundingBox(BlockPos.ZERO));
        BoundingBox covered = box.inflatedBy(margin);
        return new WornGrid(covered, new WornBlock[covered.getXSpan() * covered.getYSpan() * covered.getZSpan()]);
    }

    WornGrid copy() {
        return new WornGrid(box, blocks.clone());
    }

    @Nullable WornBlock get(BlockPos pos) {
        return get(pos.getX(), pos.getY(), pos.getZ());
    }

    @Nullable WornBlock get(int x, int y, int z) {
        boolean isCovered = x >= box.minX() && x <= box.maxX() && y >= box.minY() && y <= box.maxY() && z >= box.minZ() && z <= box.maxZ();
        return isCovered ? blocks[indexOf(x, y, z)] : null;
    }

    void set(BlockPos pos, @Nullable WornBlock block) {
        blocks[indexOf(pos.getX(), pos.getY(), pos.getZ())] = block;
    }

    void forEach(BiConsumer<BlockPos, WornBlock> visitor) {
        int index = 0;
        for (int y = box.minY(); y <= box.maxY(); y++) {
            for (int z = box.minZ(); z <= box.maxZ(); z++) {
                for (int x = box.minX(); x <= box.maxX(); x++) {
                    WornBlock block = blocks[index++];
                    if (block != null) {
                        visitor.accept(block.isFrom(x, y, z) ? block.origin() : new BlockPos(x, y, z), block);
                    }
                }
            }
        }
    }

    private int indexOf(int x, int y, int z) {
        return ((y - box.minY()) * box.getZSpan() + z - box.minZ()) * box.getXSpan() + x - box.minX();
    }
}
