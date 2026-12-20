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

    boolean isRoomTouched(int cellX, int storey, int cellZ, CellTest isTouched) {
        CellPos cell = HallwayMap.withinRegion(cellX, cellZ);
        Room room = storeysAt(cellX, cellZ)[storey].roomAt(cell);
        if (room == null) {
            return false;
        }
        int bottom = storey - room.storeyInPiece();
        int top = room.isOpenAbove() ? storey + 1 : storey;
        return room.footprint().cells().stream().map(part -> part.minus(cell)).anyMatch(offset ->
                isTouched.matches(cellX + offset.x(), bottom, cellZ + offset.z()) || isTouched.matches(cellX + offset.x(), top, cellZ + offset.z()));
    }

    private StoreyPlan[] planRegion(CellPos region) {
        return IntStream.range(0, HallwayGrid.STOREYS)
                .mapToObj(storey -> StoreyPlanner.plan(seed, layer, region.x(), storey, region.z()))
                .toArray(StoreyPlan[]::new);
    }
}
