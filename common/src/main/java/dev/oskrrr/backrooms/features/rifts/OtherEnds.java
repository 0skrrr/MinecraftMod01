package dev.oskrrr.backrooms.features.rifts;

import dev.oskrrr.backrooms.features.hallways.HallwayArrival;
import dev.oskrrr.backrooms.features.layers.Layers;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public final class OtherEnds {
    private static final int TICKS_BETWEEN_ATTEMPTS = 100;
    private static final int LOADED_MARGIN = 32;

    private OtherEnds() {
    }

    public static void tick(ServerLevel level) {
        boolean isDue = level.getGameTime() % TICKS_BETWEEN_ATTEMPTS == 0 && level.tickRateManager().runsNormally();
        if (isDue && !level.players().isEmpty() && Layers.isLayer(level.dimension())) {
            attempt(level);
        }
    }

    public static boolean attempt(ServerLevel layer) {
        ServerLevel overworld = layer.getServer().overworld();
        int number = Layers.numberOf(layer);
        List<Rift> waiting = RiftData.in(overworld).map(RiftIndex::all).orElse(List.of()).stream()
                .filter(rift -> rift.targetLayer() == number && rift.otherEnd().isEmpty())
                .filter(rift -> isLoadedAround(layer, rift.seam().origin()))
                .toList();
        if (waiting.isEmpty()) {
            return false;
        }
        Rift rift = waiting.get(layer.getRandom().nextInt(waiting.size()));
        return HallwayArrival.findStandingSpot(layer, Vec3.atBottomCenterOf(rift.seam().openBlocks().getFirst()))
                .flatMap(spot -> OtherEndFinder.findNear(layer, rift.seam(), spot))
                .filter(end -> !RiftSpawner.isVisibleToAnyone(layer, end))
                .map(end -> {
                    link(overworld, rift, layer, end);
                    return true;
                })
                .orElse(false);
    }

    static void openNear(ServerLevel origin, Rift rift, ServerLevel destination, Vec3 arrival) {
        boolean canLeadBack = origin.dimension() == Level.OVERWORLD || Layers.isLayer(origin.dimension());
        if (canLeadBack && rift.otherEnd().isEmpty()) {
            OtherEndFinder.findNear(destination, rift.seam(), arrival)
                    .ifPresent(end -> link(origin, rift, destination, end));
        }
    }

    private static void link(ServerLevel origin, Rift rift, ServerLevel destination, RiftSeam end) {
        RiftData.replace(origin, rift, rift.linkedTo(end));
        Rifts.open(destination, rift.wayBackFrom(end, Layers.numberOf(origin)));
    }

    private static boolean isLoadedAround(ServerLevel level, BlockPos pos) {
        return level.hasChunksAt(pos.offset(-LOADED_MARGIN, 0, -LOADED_MARGIN), pos.offset(LOADED_MARGIN, 0, LOADED_MARGIN));
    }
}
