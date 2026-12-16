package dev.oskrrr.backrooms.features.hallways;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;

import java.util.stream.IntStream;

public final class HallwayPlans {
    private static final int REMEMBERED_REGIONS = 256;

    private final long seed;
    private final int layer;
    private final LoadingCache<CellPos, StoreyPlan[]> regions = CacheBuilder.newBuilder()
            .maximumSize(REMEMBERED_REGIONS)
            .build(CacheLoader.from(this::planRegion));

    public HallwayPlans(long seed, int layer) {
        this.seed = seed;
        this.layer = layer;
    }

    public StoreyPlan[] storeysAt(int cellX, int cellZ) {
        return regions.getUnchecked(new CellPos(HallwayGrid.regionOf(cellX), HallwayGrid.regionOf(cellZ)));
    }

    private StoreyPlan[] planRegion(CellPos region) {
        return IntStream.range(0, HallwayGrid.STOREYS)
                .mapToObj(storey -> StoreyPlanner.plan(seed, layer, region.x(), storey, region.z()))
                .toArray(StoreyPlan[]::new);
    }
}
