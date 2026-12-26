package dev.oskrrr.backrooms.features.wear;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.BiPredicate;

public final class BlockWear {
    private static final int FARTHEST_DRIFT = 2;

    private final Wear wear;
    private final Map<BlockPos, WornBlock> blocks = new HashMap<>();
    private final List<BlockPos> order;

    private BlockWear(Wear wear, Collection<StructureBlockInfo> original) {
        this.wear = wear;
        this.order = original.stream().map(StructureBlockInfo::pos).toList();
        original.forEach(block -> blocks.put(block.pos(), WornBlock.of(block)));
    }

    public static BlockWear of(Wear wear, Collection<StructureBlockInfo> original) {
        return new BlockWear(wear, original);
    }

    public BlockWear flatten(GroundLevel ground) {
        double kept = wear.buildingHeightKept();
        Map<BlockPos, TreeMap<Integer, WornBlock>> columns = new HashMap<>();
        for (BlockPos pos : order) {
            int groundY = ground.under(pos);
            if (pos.getY() > groundY) {
                columns.computeIfAbsent(pos.atY(groundY), _ -> new TreeMap<>()).put(pos.getY() - groundY - 1, blocks.remove(pos));
            }
        }
        columns.forEach((foot, column) -> column.forEach((height, block) ->
                blocks.merge(foot.above(1 + (int) Math.round(height * kept)), block, BlockWear::moreImportant)));
        List<BlockPos> lonely = blocks.entrySet().stream().filter(entry -> isLonely(entry.getKey(), entry.getValue().state())).map(Map.Entry::getKey).toList();
        lonely.forEach(blocks::remove);
        return this;
    }

    public BlockWear drift(BiPredicate<BlockPos, BlockPos> isFreeFor) {
        for (BlockPos pos : order) {
            RandomSource random = wear.randomAt(WearKind.DRIFT, pos);
            if (wear.happens(WearKind.DRIFT, random)) {
                BlockPos target = pos.offset(
                        Wear.between(FARTHEST_DRIFT, random), Wear.between(FARTHEST_DRIFT, random), Wear.between(FARTHEST_DRIFT, random));
                swap(pos, target, isFreeFor);
            }
        }
        return this;
    }

    public BlockWear spread() {
        for (BlockPos pos : order) {
            RandomSource random = wear.randomAt(WearKind.SPREAD, pos);
            if (wear.happens(WearKind.SPREAD, random)) {
                WornBlock neighbour = blocks.get(pos.relative(Direction.getRandom(random)));
                if (isPlainCube(blocks.get(pos)) && isPlainCube(neighbour)) {
                    blocks.put(pos, neighbour);
                }
            }
        }
        return this;
    }

    public BlockWear turn() {
        for (BlockPos pos : order) {
            WornBlock block = blocks.get(pos);
            if (block == null || block.state().isAir() || isTiedSideways(block.state())) {
                continue;
            }
            RandomSource random = wear.randomAt(WearKind.TURN, Partner.turnsWith(pos, block.state()));
            if (wear.happens(WearKind.TURN, random)) {
                blocks.put(pos, block.with(Turning.turn(block.state(), random)));
            }
        }
        return this;
    }

    public Map<BlockPos, WornBlock> blocks() {
        return blocks;
    }

    public List<StructureBlockInfo> placed() {
        List<StructureBlockInfo> placed = new ArrayList<>(blocks.size());
        blocks.forEach((pos, block) -> placed.add(block.at(pos)));
        return placed;
    }

    private void swap(BlockPos pos, BlockPos target, BiPredicate<BlockPos, BlockPos> isFreeFor) {
        WornBlock moving = blocks.get(pos);
        WornBlock there = blocks.get(target);
        if (!isInSameChunk(pos, target) || !canMove(moving) || (there == null ? !isFreeFor.test(pos, target) : !canMove(there))) {
            return;
        }
        blocks.put(target, moving);
        if (there == null) {
            blocks.remove(pos);
        } else {
            blocks.put(pos, there);
        }
    }

    private boolean isLonely(BlockPos pos, BlockState state) {
        return Partner.sideOf(state)
                .map(pos::relative)
                .filter(partner -> isInSameChunk(pos, partner))
                .filter(partner -> !isOtherHalf(state, blocks.get(partner)))
                .isPresent();
    }

    private static boolean isOtherHalf(BlockState state, @Nullable WornBlock partner) {
        return partner != null && partner.state().is(state.getBlock()) && !partner.state().equals(state);
    }

    private static boolean isInSameChunk(BlockPos one, BlockPos other) {
        return ChunkPos.containing(one).equals(ChunkPos.containing(other));
    }

    private static WornBlock moreImportant(WornBlock lower, WornBlock upper) {
        boolean isUpperBetter = lower.state().isAir() || (upper.nbt() != null && lower.nbt() == null);
        return isUpperBetter ? upper : lower;
    }

    private static boolean canMove(@Nullable WornBlock block) {
        return block != null && Partner.sideOf(block.state()).isEmpty()
                && !(block.state().getBlock() instanceof LiquidBlock) && !(block.state().getBlock() instanceof BaseFireBlock);
    }

    private static boolean isPlainCube(@Nullable WornBlock block) {
        return block != null && block.nbt() == null && block.state().isSolidRender();
    }

    private static boolean isTiedSideways(BlockState state) {
        return state.hasProperty(BlockStateProperties.BED_PART)
                || (state.hasProperty(BlockStateProperties.CHEST_TYPE) && state.getValue(BlockStateProperties.CHEST_TYPE) != ChestType.SINGLE);
    }

    public interface GroundLevel {
        int under(BlockPos pos);
    }
}
