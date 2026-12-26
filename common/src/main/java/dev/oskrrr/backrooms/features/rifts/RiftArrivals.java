package dev.oskrrr.backrooms.features.rifts;

import dev.oskrrr.backrooms.shared.game.VanillaCreatures;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Optional;

final class RiftArrivals {
    private static final double CLEARANCE = 0.1;
    private static final double SAME_PLACE_REACH = 1.0;
    private static final double LOADED_MARGIN = 2.0;
    private static final double TOUCHING_TOLERANCE = 1.0E-5;

    private RiftArrivals() {
    }

    static void markArrived(ServerPlayer player) {
        ((RiftTraveller) player).backrooms$setLeftArrivalRift(false);
    }

    static boolean hasLeftArrivalRift(ServerPlayer player) {
        RiftTraveller traveller = (RiftTraveller) player;
        if (traveller.backrooms$hasLeftArrivalRift()) {
            return true;
        }
        if (hasSettled(player) && !isNearRift(player)) {
            traveller.backrooms$setLeftArrivalRift(true);
        }
        return false;
    }

    static Optional<Vec3> findSamePlace(ServerLevel level, ServerPlayer player, RiftSeam entered, RiftSeam exit) {
        if (entered.face() != exit.face() || entered.along() != exit.along()) {
            return Optional.empty();
        }
        Vec3 place = player.position().add(Vec3.atLowerCornerOf(exit.origin().subtract(entered.origin())));
        AABB body = player.getDimensions(player.getPose()).makeBoundingBox(place);
        return Optional.of(place)
                .filter(_ -> body.intersects(exit.strip().inflate(SAME_PLACE_REACH)) && isSafe(level, body));
    }

    static Optional<Vec3> findBeside(ServerLevel level, RiftSeam exit) {
        return exit.openBlocks().stream()
                .map(Vec3::atBottomCenterOf)
                .filter(spot -> isSafe(level, VanillaCreatures.PLAYER.getDimensions().makeBoundingBox(spot)))
                .findFirst();
    }

    static void loadChunksAround(ServerLevel level, RiftSeam seam) {
        AABB area = seam.strip().inflate(LOADED_MARGIN);
        for (int x = SectionPos.blockToSectionCoord(area.minX); x <= SectionPos.blockToSectionCoord(area.maxX); x++) {
            for (int z = SectionPos.blockToSectionCoord(area.minZ); z <= SectionPos.blockToSectionCoord(area.maxZ); z++) {
                level.getChunk(x, z);
            }
        }
    }

    private static boolean hasSettled(ServerPlayer player) {
        return player.onGround() || player.isInWater() || player.onClimbable() || player.getAbilities().flying;
    }

    private static boolean isNearRift(ServerPlayer player) {
        AABB surroundings = player.getBoundingBox().inflate(CLEARANCE);
        return RiftData.in(player.level())
                .map(index -> index.touchableAlong(surroundings))
                .orElse(List.of())
                .stream()
                .anyMatch(rift -> rift.seam().strip().intersects(surroundings));
    }

    private static boolean isSafe(ServerLevel level, AABB body) {
        AABB space = body.deflate(TOUCHING_TOLERANCE);
        return level.noCollision(space)
                && level.getBlockStates(space).noneMatch(state -> state.getFluidState().is(FluidTags.LAVA));
    }
}
