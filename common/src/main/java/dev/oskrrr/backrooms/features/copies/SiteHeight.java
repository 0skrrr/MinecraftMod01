package dev.oskrrr.backrooms.features.copies;

import dev.oskrrr.backrooms.features.hallways.HallwayGrid;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.StructureType;

import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.IntStream;

record SiteHeight(int lowestStorey, int entranceStorey, int highestStorey, boolean isUnderground, int centreGroundY) {
    private static final Set<StructureType<?>> FIND_THEIR_HEIGHT_WHILE_PLACED = Set.of(
            StructureType.SHIPWRECK, StructureType.OCEAN_RUIN, StructureType.IGLOO,
            StructureType.SWAMP_HUT, StructureType.JUNGLE_TEMPLE, StructureType.DESERT_PYRAMID);
    private static final int SPACE_ABOVE = 3;
    private static final int GROUND_SAMPLE_STEP = 4;
    private static final int DEEPEST_GROUND_IN_GAP = HallwayGrid.GAP_HEIGHT - 2;

    static SiteHeight of(StructureStart start, List<PieceGround> pieceGrounds, Terrain terrain) {
        BoundingBox box = BoundingBox.encapsulatingBoxes(start.getPieces().stream().map(StructurePiece::getBoundingBox).toList()).orElseThrow();
        int terrainY = terrain.groundY(box.getCenter().getX(), box.getCenter().getZ());
        if (FIND_THEIR_HEIGHT_WHILE_PLACED.contains(start.getStructure().type())) {
            return onTerrain(start, terrain, terrainY);
        }
        boolean isUnderground = terrainY > box.maxY();
        int centreGroundY = isUnderground ? pieceGrounds.stream().findFirst().map(PieceGround::y).orElse(box.minY()) : terrainY;
        int deepestPieceGround = pieceGrounds.stream().mapToInt(PieceGround::y).min().orElse(centreGroundY);
        return between(Math.min(centreGroundY, deepestPieceGround), centreGroundY, box.maxY(), isUnderground);
    }

    int lowestGroundY() {
        return HallwayGrid.floorY(lowestStorey) - DEEPEST_GROUND_IN_GAP;
    }

    int ceilingY() {
        return HallwayGrid.floorY(highestStorey) + HallwayGrid.ROOM_HEIGHT - 1;
    }

    private static SiteHeight onTerrain(StructureStart start, Terrain terrain, int centreGroundY) {
        int bottom = centreGroundY;
        int top = centreGroundY;
        for (StructurePiece piece : start.getPieces()) {
            BlockPos centre = piece.getBoundingBox().getCenter();
            bottom = Math.min(bottom, lowestGroundUnder(piece.getBoundingBox(), terrain));
            top = Math.max(top, terrain.surfaceY(centre.getX(), centre.getZ()) + piece.getBoundingBox().getYSpan());
        }
        return between(bottom, centreGroundY, top, false);
    }

    private static int lowestGroundUnder(BoundingBox box, Terrain terrain) {
        int lowest = Integer.MAX_VALUE;
        for (int x = box.minX(); x <= box.maxX(); x = nextSample(x, box.maxX())) {
            for (int z = box.minZ(); z <= box.maxZ(); z = nextSample(z, box.maxZ())) {
                lowest = Math.min(lowest, terrain.groundY(x, z));
            }
        }
        return lowest;
    }

    private static int nextSample(int current, int last) {
        return current == last ? last + 1 : Math.min(current + GROUND_SAMPLE_STEP, last);
    }

    private static SiteHeight between(int bottomY, int centreGroundY, int topY, boolean isUnderground) {
        int last = HallwayGrid.STOREYS - 1;
        int entrance = IntStream.rangeClosed(0, last).boxed()
                .min(Comparator.comparingInt(storey -> Math.abs(HallwayGrid.floorY(storey) - centreGroundY)))
                .orElseThrow();
        int lowest = entrance;
        while (lowest > 0 && HallwayGrid.floorY(lowest) - DEEPEST_GROUND_IN_GAP > bottomY) {
            lowest--;
        }
        int highest = entrance;
        while (highest < last && HallwayGrid.floorY(highest) + HallwayGrid.ROOM_HEIGHT - SPACE_ABOVE < topY) {
            highest++;
        }
        return new SiteHeight(lowest, entrance, highest, isUnderground, centreGroundY);
    }
}
