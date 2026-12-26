package dev.oskrrr.backrooms.features.hallways;

import dev.oskrrr.backrooms.features.copies.Site;
import dev.oskrrr.backrooms.features.copies.Terrain;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Optional;

public final class HallwayMap {
    private final HallwayPlans plans;
    private final List<Site> sites;
    private final CellTest buildHalls;

    HallwayMap(HallwayPlans plans, List<Site> sites, CellTest buildHalls) {
        this.plans = plans;
        this.sites = sites;
        this.buildHalls = buildHalls;
    }

    public static HallwayMap around(ServerLevel layer, Vec3 position) {
        HallwayGenerator generator = (HallwayGenerator) layer.getChunkSource().getGenerator();
        return generator.mapOf(layer.structureManager(), ChunkPos.containing(BlockPos.containing(position)));
    }

    public StoreyPlan planAt(int cellX, int storey, int cellZ) {
        return plans.storeysAt(cellX, cellZ)[storey];
    }

    public CellUse useOf(int cellX, int storey, int cellZ) {
        if (hallAt(cellX, storey, cellZ).isPresent()) {
            return CellUse.HALL;
        }
        if (isSealed(cellX, storey, cellZ)) {
            return CellUse.SOLID;
        }
        if (buildHalls.matches(cellX, storey, cellZ)) {
            return CellUse.HALL;
        }
        boolean isInBrokenRoom = !sites.isEmpty() && plans.isRoomTouched(cellX, storey, cellZ, this::isTaken);
        return isInBrokenRoom ? CellUse.SOLID : CellUse.HALLWAY;
    }

    public Optional<Site> hallAt(int cellX, int storey, int cellZ) {
        return sites.stream().filter(site -> site.isHall(cellX, storey, cellZ)).findFirst();
    }

    boolean isInHall(BlockPos pos) {
        return sites.stream().anyMatch(site -> site.coversColumn(pos.getX(), pos.getZ()));
    }

    public Terrain withHallGround(Terrain outside) {
        return new Terrain() {
            @Override
            public int surfaceY(int x, int z) {
                return hallGroundAt(x, z).orElseGet(() -> outside.surfaceY(x, z));
            }

            @Override
            public int groundY(int x, int z) {
                return hallGroundAt(x, z).orElseGet(() -> outside.groundY(x, z));
            }
        };
    }

    private Optional<Integer> hallGroundAt(int x, int z) {
        return sites.stream().filter(site -> site.coversColumn(x, z)).findFirst().map(site -> site.groundY(x, z));
    }

    public Boundary boundary(int cellX, int storey, int cellZ, Direction side) {
        CellUse here = useOf(cellX, storey, cellZ);
        CellUse beyond = useOf(cellX + side.getStepX(), storey, cellZ + side.getStepZ());
        if (here == beyond && here != CellUse.HALLWAY) {
            return Boundary.NONE;
        }
        if (here == CellUse.SOLID || beyond == CellUse.SOLID) {
            return Boundary.WALL;
        }
        return planAt(cellX, storey, cellZ).boundary(withinRegion(cellX, cellZ), side);
    }

    static CellPos withinRegion(int cellX, int cellZ) {
        return new CellPos(HallwayGrid.withinRegion(cellX), HallwayGrid.withinRegion(cellZ));
    }

    private boolean isTaken(int cellX, int storey, int cellZ) {
        return hallAt(cellX, storey, cellZ).isPresent() || isSealed(cellX, storey, cellZ);
    }

    private boolean isSealed(int cellX, int storey, int cellZ) {
        return sites.stream().anyMatch(site -> site.isSealed(cellX, storey, cellZ));
    }
}
