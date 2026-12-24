package dev.oskrrr.backrooms.features.inventions;

import com.mojang.serialization.MapCodec;
import dev.oskrrr.backrooms.features.dna.LevelDna;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.List;
import java.util.Optional;

public final class InventedBlock extends HorizontalDirectionalBlock implements Inventable {
    private static final MapCodec<InventedBlock> CODEC = simpleCodec(InventedBlock::new);

    public InventedBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<InventedBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return looseShape(state, level, pos).map(shape -> shape.getShape(level, pos, context)).orElse(Shapes.block());
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return looseShape(state, level, pos).map(shape -> shape.getCollisionShape(level, pos, context)).orElse(Shapes.block());
    }

    @Override
    protected boolean propagatesSkylightDown(BlockState state) {
        return !state.canOcclude();
    }

    @Override
    protected float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos) {
        return inventionAt(level, pos)
                .map(invention -> invention.material().defaultBlockState().getDestroyProgress(player, level, pos))
                .orElseGet(() -> super.getDestroyProgress(state, player, level, pos));
    }

    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        BlockPos pos = BlockPos.containing(params.getParameter(LootContextParams.ORIGIN));
        return List.of(LevelDna.of(params.getLevel()).inventionAt(pos, this));
    }

    @Override
    protected ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state, boolean includeData) {
        return LevelDna.of(level).inventionAt(pos, this);
    }

    private Optional<BlockState> looseShape(BlockState state, BlockGetter level, BlockPos pos) {
        return state.canOcclude() ? Optional.empty() : inventionAt(level, pos).map(invention -> invention.shapeOf(state));
    }

    private Optional<BlockInvention> inventionAt(BlockGetter level, BlockPos pos) {
        LevelDna dna = LevelDna.of(level);
        return dna.inventionsOf(dna.versionAt(pos)).of(this);
    }
}
