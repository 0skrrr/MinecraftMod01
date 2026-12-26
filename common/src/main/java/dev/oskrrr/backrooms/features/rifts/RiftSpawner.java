package dev.oskrrr.backrooms.features.rifts;

import dev.oskrrr.backrooms.features.layers.BackroomsWorldType;
import dev.oskrrr.backrooms.features.layers.Layers;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public final class RiftSpawner {
    private static final int TICKS_BETWEEN_ATTEMPTS = 3_000;
    private static final int TICKS_BETWEEN_ATTEMPTS_IN_LAYERS = 12_000;
    private static final int MIN_PLAYER_DISTANCE = 24;
    private static final int MAX_PLAYER_DISTANCE = 96;
    private static final int MAX_HEIGHT_DIFFERENCE = 32;
    private static final int EMPTY_CHUNKS_AROUND_RIFT = 8;
    private static final double VIEW_POINT_DISTANCE = 0.1;

    private RiftSpawner() {
    }

    public static void tick(ServerLevel level) {
        int ticksBetweenAttempts = Layers.isLayer(level.dimension()) ? TICKS_BETWEEN_ATTEMPTS_IN_LAYERS : TICKS_BETWEEN_ATTEMPTS;
        boolean isDue = level.getGameTime() % ticksBetweenAttempts == 0 && level.tickRateManager().runsNormally();
        if (isDue && !level.players().isEmpty() && canHostRifts(level)) {
            attempt(level);
        }
    }

    public static boolean attempt(ServerLevel level) {
        RandomSource random = level.getRandom();
        ServerPlayer player = level.players().get(random.nextInt(level.players().size()));
        return RiftSiteFinder.findNear(level, randomPositionAround(player, random), random)
                .filter(seam -> isFarFromOtherRifts(level, seam))
                .filter(seam -> !isVisibleToAnyone(level, seam))
                .map(seam -> new Rift(seam, TargetLayerPicker.pick(random, Layers.numberOf(level))))
                .map(rift -> {
                    Rifts.open(level, rift);
                    return true;
                })
                .orElse(false);
    }

    private static boolean canHostRifts(ServerLevel level) {
        return Layers.isLayer(level.dimension()) || level.dimension() == Level.OVERWORLD && hasBackrooms(level);
    }

    private static boolean hasBackrooms(ServerLevel overworld) {
        return BackroomsWorldType.isChosenIn(overworld.getServer()) || RiftData.in(overworld).isPresent();
    }

    private static BlockPos randomPositionAround(ServerPlayer player, RandomSource random) {
        double angle = random.nextDouble() * Mth.TWO_PI;
        double distance = Mth.nextDouble(random, MIN_PLAYER_DISTANCE, MAX_PLAYER_DISTANCE);
        int heightDifference = random.nextIntBetweenInclusive(-MAX_HEIGHT_DIFFERENCE, MAX_HEIGHT_DIFFERENCE);
        return BlockPos.containing(player.position().add(Math.cos(angle) * distance, heightDifference, Math.sin(angle) * distance));
    }

    private static boolean isFarFromOtherRifts(ServerLevel level, RiftSeam seam) {
        return RiftData.in(level)
                .map(index -> !index.hasRiftWithin(seam.origin(), EMPTY_CHUNKS_AROUND_RIFT))
                .orElse(true);
    }

    private static boolean isVisibleToAnyone(ServerLevel level, RiftSeam seam) {
        return level.getChunkSource().chunkMap.getPlayers(ChunkPos.containing(seam.origin()), false).stream()
                .anyMatch(player -> seam.viewPoints(VIEW_POINT_DISTANCE).stream().anyMatch(point -> hasClearView(level, player, point)));
    }

    private static boolean hasClearView(ServerLevel level, ServerPlayer player, Vec3 point) {
        ClipContext sightLine = new ClipContext(
                player.getEyePosition(), point, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, player);
        return level.clip(sightLine).getType() == HitResult.Type.MISS;
    }
}
