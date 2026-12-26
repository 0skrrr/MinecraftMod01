package dev.oskrrr.backrooms.features.copies;

import dev.oskrrr.backrooms.mixin.copies.WorldGenRegionAccessor;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.levelgen.Heightmap;

public final class CopyRegion extends WorldGenRegion {
    private final Terrain terrain;

    private CopyRegion(WorldGenRegion region, WorldGenRegionAccessor internals, Terrain terrain) {
        super(region.getLevel(), ((NeighbourChunks) region).backrooms$neighbours(), internals.backrooms$generatingStep(), internals.backrooms$center());
        this.terrain = terrain;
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
    public boolean addFreshEntity(Entity entity) {
        return false;
    }
}
