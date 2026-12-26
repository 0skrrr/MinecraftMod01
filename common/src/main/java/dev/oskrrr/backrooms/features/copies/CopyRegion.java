package dev.oskrrr.backrooms.features.copies;

import dev.oskrrr.backrooms.mixin.copies.WorldGenRegionAccessor;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public final class CopyRegion extends WorldGenRegion {
    private final Terrain terrain;
    private final StructureMobs residents;
    private final ChunkPos chunk;
    private final Set<BlockPos> placed = new LinkedHashSet<>();

    private CopyRegion(WorldGenRegion region, WorldGenRegionAccessor internals, Terrain terrain) {
        super(region.getLevel(), ((NeighbourChunks) region).backrooms$neighbours(), internals.backrooms$generatingStep(), internals.backrooms$center());
        this.terrain = terrain;
        this.residents = StructureMobs.besidesThoseIn(internals.backrooms$center());
        this.chunk = region.getCenter();
    }

    public static CopyRegion of(WorldGenRegion region, Terrain terrain) {
        return new CopyRegion(region, (WorldGenRegionAccessor) region, terrain);
    }

    @Override
    public int getHeight(Heightmap.Types type, int x, int z) {
        boolean ignoresWater = type == Heightmap.Types.OCEAN_FLOOR || type == Heightmap.Types.OCEAN_FLOOR_WG;
        return 1 + (ignoresWater ? terrain.groundY(x, z) : terrain.surfaceY(x, z));
    }

    @Override
    public boolean setBlock(BlockPos pos, BlockState state, int updateFlags, int updateLimit) {
        if (chunk.equals(ChunkPos.containing(pos))) {
            placed.add(pos.immutable());
        }
        return super.setBlock(pos, state, updateFlags, updateLimit);
    }

    public List<BlockPos> placed() {
        return List.copyOf(placed);
    }

    @Override
    public boolean addFreshEntity(Entity entity) {
        return residents.add(getChunk(entity.blockPosition()), entity, getLevel(), () -> super.addFreshEntity(entity));
    }
}
