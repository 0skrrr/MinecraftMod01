package dev.oskrrr.backrooms.features.hallways;

import dev.oskrrr.backrooms.features.layers.LayerTravel;
import dev.oskrrr.backrooms.features.layers.Layers;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import java.util.Optional;
import java.util.stream.Stream;

public final class HallwayPassages {
    private static final double NOT_FALLING = 0.0;

    private HallwayPassages() {
    }

    public static boolean tryTake(ServerPlayer player) {
        if (!LayerTravel.canTravel(player) || !Layers.isLayer(player.level().dimension())) {
            return false;
        }
        return findAt(player.level(), player.position())
                .filter(passage -> passage.leadsAwayFrom(player.getY()))
                .filter(passage -> isIntact(player.level(), player.position(), passage))
                .filter(passage -> take(player, passage))
                .isPresent();
    }

    public static Optional<Passage> findAt(ServerLevel layer, Vec3 position) {
        int cellX = HallwayGrid.cellAt(Mth.floor(position.x));
        int cellZ = HallwayGrid.cellAt(Mth.floor(position.z));
        int storey = HallwayGrid.storeyAt(position.y);
        CellPos cell = new CellPos(HallwayGrid.withinRegion(cellX), HallwayGrid.withinRegion(cellZ));
        return Stream.of(storey - 1, storey)
                .filter(lowerStorey -> lowerStorey >= 0 && lowerStorey < HallwayGrid.STOREYS - 1)
                .map(lowerStorey -> Passage.plan(layer.getSeed(), Layers.numberOf(layer),
                        HallwayGrid.regionOf(cellX), lowerStorey, HallwayGrid.regionOf(cellZ)))
                .filter(passage -> passage.pose().footprint().cells().contains(cell))
                .findFirst();
    }

    private static boolean isIntact(ServerLevel layer, Vec3 position, Passage passage) {
        int cellX = HallwayGrid.cellAt(Mth.floor(position.x));
        int cellZ = HallwayGrid.cellAt(Mth.floor(position.z));
        return HallwayMap.around(layer, position).useOf(cellX, passage.lowerStorey(), cellZ) == CellUse.HALLWAY;
    }

    private static boolean take(ServerPlayer player, Passage passage) {
        double fallDistance = passage.kind() == PassageKind.DROP ? NOT_FALLING : player.fallDistance;
        return LayerTravel.travel(player, passage.destinationLayer(), player.getKnownMovement(), fallDistance);
    }
}
