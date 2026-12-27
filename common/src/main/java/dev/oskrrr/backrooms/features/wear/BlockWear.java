package dev.oskrrr.backrooms.features.wear;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.AttachedStemBlock;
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
    private static final Direction[] SIDES_THAT_HOLD = Direction.values();

    private final Wear wear;
    private final BlockPos corner;
    private final List<BlockPos> order;
    private WornGrid blocks;

    private BlockWear(Wear wear, BlockPos corner, List<BlockPos> order, WornGrid blocks) {
        this.wear = wear;
        this.corner = corner;
        this.order = order;
        this.blocks = blocks;
    }

    public static BlockWear of(Wear wear, Collection<StructureBlockInfo> original) {
        WornPiece piece = WornPiece.withMargin(original, FARTHEST_DRIFT);
        return new BlockWear(wear, BlockPos.ZERO, piece.order(), piece.blocks());
    }

    public static BlockWear at(BlockPos corner, WornPiece piece, Wear wear) {
        return new BlockWear(wear, corner, piece.order(), piece.blocks().copy());
    }

    public BlockWear flatten(GroundLevel ground) {
        double kept = wear.buildingHeightKept();
        Map<BlockPos, WornBlock> flat = new HashMap<>();
        Map<BlockPos, TreeMap<Integer, WornBlock>> columns = new HashMap<>();
        for (BlockPos pos : order) {
            int groundY = ground.under(pos);
            if (pos.getY() > groundY) {
                columns.computeIfAbsent(pos.atY(groundY), _ -> new TreeMap<>()).put(pos.getY() - groundY - 1, blocks.get(pos));
            } else {
                flat.put(pos, blocks.get(pos));
            }
        }
        columns.forEach((foot, column) -> column.forEach((height, block) ->
                flat.merge(foot.above(1 + (int) Math.round(height * kept)), block, BlockWear::moreImportant)));
        List<BlockPos> covered = new ArrayList<>(order);
        covered.addAll(flat.keySet());
        blocks = WornGrid.covering(covered, FARTHEST_DRIFT);
        flat.entrySet().stream()
                .filter(entry -> !isLonely(entry.getKey(), entry.getValue().state(), flat))
                .forEach(entry -> blocks.set(entry.getKey(), entry.getValue()));
        return this;
    }

    public BlockWear drift(BiPredicate<BlockPos, BlockPos> isFreeFor) {
        for (BlockPos pos : order) {
            long place = placeOf(pos);
            if (wear.happens(WearKind.DRIFT, place)) {
                RandomSource random = wear.randomAt(WearKind.DRIFT, place);
                BlockPos target = pos.offset(
                        Wear.between(FARTHEST_DRIFT, random), Wear.between(FARTHEST_DRIFT, random), Wear.between(FARTHEST_DRIFT, random));
                swap(pos, target, isFreeFor);
            }
        }
        return this;
    }

    public BlockWear spread() {
        for (BlockPos pos : order) {
            long place = placeOf(pos);
            if (wear.happens(WearKind.SPREAD, place) && isPlainCube(blocks.get(pos))) {
                WornBlock neighbour = neighbourOf(pos, Direction.getRandom(wear.randomAt(WearKind.SPREAD, place)));
                if (isPlainCube(neighbour)) {
                    blocks.set(pos, neighbour);
                }
            }
        }
        return this;
    }

    public BlockWear turn() {
        for (BlockPos pos : order) {
            WornBlock block = blocks.get(pos);
            if (block == null || block.state().getProperties().isEmpty() || isTiedSideways(block.state()) || Support.isOnAWall(block.state())) {
                continue;
            }
            long place = placeOf(Partner.turnsWith(pos, block.state()));
            if (wear.happens(WearKind.TURN, place)) {
                blocks.set(pos, block.with(Turning.turn(block.state(), wear.randomAt(WearKind.TURN, place))));
            }
        }
        return this;
    }

    public Map<BlockPos, WornBlock> blocks() {
        Map<BlockPos, WornBlock> present = HashMap.newHashMap(order.size());
        blocks.forEach(present::put);
        return present;
    }

    public List<StructureBlockInfo> placed() {
        List<StructureBlockInfo> placed = new ArrayList<>(order.size());
        blocks.forEach((pos, block) -> placed.add(block.at(pos)));
        return placed;
    }

    private long placeOf(BlockPos pos) {
        return BlockPos.asLong(corner.getX() + pos.getX(), corner.getY() + pos.getY(), corner.getZ() + pos.getZ());
    }

    private void swap(BlockPos pos, BlockPos target, BiPredicate<BlockPos, BlockPos> isFreeFor) {
        WornBlock moving = blocks.get(pos);
        WornBlock there = blocks.get(target);
        if (moving == null || moving.looksLike(there) || !isInSameChunk(pos, target) || !canMove(pos, moving) || (there == null ? !isFreeFor.test(pos, target) : !canMove(target, there))) {
            return;
        }
        blocks.set(target, moving);
        blocks.set(pos, there);
    }

    private @Nullable WornBlock neighbourOf(BlockPos pos, Direction side) {
        return blocks.get(pos.getX() + side.getStepX(), pos.getY() + side.getStepY(), pos.getZ() + side.getStepZ());
    }

    private static boolean isLonely(BlockPos pos, BlockState state, Map<BlockPos, WornBlock> blocks) {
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

    private boolean canMove(BlockPos pos, WornBlock block) {
        return Partner.sideOf(block.state()).isEmpty() && !Support.isNeededBy(block.state()) && !holdsSomething(pos)
                && !(block.state().getBlock() instanceof LiquidBlock) && !(block.state().getBlock() instanceof BaseFireBlock);
    }

    private boolean holdsSomething(BlockPos pos) {
        for (Direction side : SIDES_THAT_HOLD) {
            WornBlock held = neighbourOf(pos, side);
            if (held != null && Support.isGivenFrom(side.getOpposite(), held.state())) {
                return true;
            }
        }
        return false;
    }

    private static boolean isPlainCube(@Nullable WornBlock block) {
        return block != null && block.nbt() == null && block.state().isSolidRender();
    }

    private static boolean isTiedSideways(BlockState state) {
        return state.hasProperty(BlockStateProperties.BED_PART)
                || state.getBlock() instanceof AttachedStemBlock
                || (state.hasProperty(BlockStateProperties.CHEST_TYPE) && state.getValue(BlockStateProperties.CHEST_TYPE) != ChestType.SINGLE);
    }

    public interface GroundLevel {
        int under(BlockPos pos);
    }
}
