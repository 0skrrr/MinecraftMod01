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

    HallwayMap(HallwayPlans plans, List<Site> sites) {
        this.plans = plans;
        this.sites = sites;
    }

    public static HallwayMap around(ServerLevel layer, Vec3 position) {
        HallwayGenerator generator = (HallwayGenerator) layer.getChunkSource().getGenerator();
        return generator.mapOf(layer.structureManager(), ChunkPos.containing(BlockPos.containing(position)));
    }

    public StoreyPlan planAt(int cellX, int storey, int cellZ) {
        return plans.storeysAt(cellX, cellZ)[storey];
    }

    public CellUse useOf(int cellX, int storey, int cellZ) {
        if (sites.isEmpty()) {
            return CellUse.HALLWAY;
        }
        if (hallAt(cellX, storey, cellZ).isPresent()) {
            return CellUse.HALL;
        }
        return isSealed(cellX, storey, cellZ) || isInBrokenRoom(cellX, storey, cellZ) ? CellUse.SOLID : CellUse.HALLWAY;
    }

    public Optional<Site> hallAt(int cellX, int storey, int cellZ) {
        return sites.stream().filter(site -> site.isHall(cellX, storey, cellZ)).findFirst();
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

    private boolean isInBrokenRoom(int cellX, int storey, int cellZ) {
        CellPos cell = withinRegion(cellX, cellZ);
        Room room = planAt(cellX, storey, cellZ).roomAt(cell);
        if (room == null) {
            return false;
        }
        int bottom = storey - room.storeyInPiece();
        int top = room.isOpenAbove() ? storey + 1 : storey;
        return room.footprint().cells().stream().map(part -> part.minus(cell)).anyMatch(offset ->
                isTaken(cellX + offset.x(), bottom, cellZ + offset.z()) || isTaken(cellX + offset.x(), top, cellZ + offset.z()));
    }

    private boolean isTaken(int cellX, int storey, int cellZ) {
        return hallAt(cellX, storey, cellZ).isPresent() || isSealed(cellX, storey, cellZ);
    }

    private boolean isSealed(int cellX, int storey, int cellZ) {
        return sites.stream().anyMatch(site -> site.isSealed(cellX, storey, cellZ));
    }
}
