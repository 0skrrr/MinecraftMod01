package dev.oskrrr.backrooms.features.builds;

import dev.oskrrr.backrooms.Constants;
import dev.oskrrr.backrooms.features.dna.CopiedData;
import dev.oskrrr.backrooms.features.hallways.HallwayGrid;
import dev.oskrrr.backrooms.features.layers.Layers;
import dev.oskrrr.backrooms.features.wear.BlockWear;
import dev.oskrrr.backrooms.features.wear.Wear;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.chunk.storage.SerializableChunkData;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;

import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;
import java.util.stream.Stream;

public final class BuildReader {
    private final WorldBuilds builds;

    public BuildReader(WorldBuilds builds) {
        this.builds = builds;
    }

    public FoundBuild readFor(ServerLevel layer, ChunkPos chunk, BlockWear.GroundLevel ground) {
        int number = Layers.numberOf(layer);
        BuildSpace space = new BuildSpace(builds, number);
        if (!space.isNear(chunk)) {
            return FoundBuild.NONE;
        }
        PlacedBlocks placed = builds.sourceFor(number, chunk).map(WorldBuilds.Source::placed).orElseGet(PlacedBlocks::new);
        SourceWorld above = new SourceWorld(layer, builds.sourceLayerFor(number, chunk).orElse(Layers.OVERWORLD));
        boolean mayHoldCopies = placed.size() > 0 || above.number() != Layers.OVERWORLD;
        Optional<SerializableChunkData> saved = mayHoldCopies
                ? orSkip("chunk", above, chunk, () -> above.chunkAt(chunk), Optional.empty())
                : Optional.empty();
        Wear wear = new Wear(layer.getSeed(), above.number(), number);
        List<StructureBlockInfo> original =
                orSkip("blocks", above, chunk, () -> saved.map(data -> blocksOf(data, placed, above)).orElse(List.of()), List.of());
        return FoundBuild.of(
                BlockWear.of(wear, original).flatten(ground).drift(BuildReader::staysInRoom).spread().turn(),
                orSkip("mobs", above, chunk, () -> mobsOf(saved, space, above, chunk), List.of()));
    }

    private static <T> T orSkip(String part, SourceWorld above, ChunkPos chunk, Supplier<T> reading, T nothing) {
        try {
            return reading.get();
        } catch (RuntimeException exception) {
            Constants.LOG.error("Could not copy the {} of the builds in chunk {} from layer {}", part, chunk, above.number(), exception);
            return nothing;
        }
    }

    private static List<StructureBlockInfo> blocksOf(SerializableChunkData saved, PlacedBlocks placed, SourceWorld above) {
        ServerLevel layer = above.layer();
        SavedChunkBlocks blocks = new SavedChunkBlocks(saved);
        return placed.positionsIn(saved.chunkPos()).stream()
                .filter(pos -> pos.getY() > layer.getMinY() && pos.getY() < layer.getMaxY())
                .map(pos -> new StructureBlockInfo(pos, withoutPistonHead(blocks.stateAt(pos)),
                        CopiedData.mutateIn(blocks.blockEntityAt(pos), layer, above.number())))
                .filter(block -> isCopied(block, placed))
                .toList();
    }

    private static List<CompoundTag> mobsOf(Optional<SerializableChunkData> saved, BuildSpace space, SourceWorld above, ChunkPos chunk) {
        Stream<CompoundTag> notAwakeYet = saved.stream().flatMap(data -> data.entities().stream());
        return new MobCopier(space, above).copy(Stream.concat(notAwakeYet, above.entitiesIn(chunk).stream()));
    }

    private static BlockState withoutPistonHead(BlockState state) {
        boolean isPiston = state.is(Blocks.PISTON) || state.is(Blocks.STICKY_PISTON);
        return isPiston ? state.setValue(BlockStateProperties.EXTENDED, false) : state;
    }

    static boolean staysInRoom(BlockPos pos, BlockPos target) {
        int floorY = HallwayGrid.floorY(HallwayGrid.storeyAt(pos.getY()));
        int height = target.getY() - floorY;
        return target.getY() == pos.getY() || (height > 0 && height < HallwayGrid.ROOM_HEIGHT);
    }

    static boolean isCopied(StructureBlockInfo block, PlacedBlocks placed) {
        BlockState state = block.state();
        if (!PlacementTracker.canStayPlaced(state) || state.is(Blocks.MOVING_PISTON)) {
            return false;
        }
        return !(state.getBlock() instanceof BaseFireBlock) || standsOnPlacedBlock(block.pos(), placed);
    }

    private static boolean standsOnPlacedBlock(BlockPos pos, PlacedBlocks placed) {
        BlockPos below = pos.below();
        return placed.isPlaced(below.getX(), below.getY(), below.getZ());
    }
}
