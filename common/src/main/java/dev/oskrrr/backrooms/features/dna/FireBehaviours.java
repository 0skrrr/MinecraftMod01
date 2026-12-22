package dev.oskrrr.backrooms.features.dna;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Optional;
import java.util.function.Predicate;

public final class FireBehaviours {
    private static final int CHANCE_TO_CATCH_FIRE = 30;
    private static final int CHANCE_TO_BURN_AWAY = 60;

    private FireBehaviours() {
    }

    public static int delay() {
        return active().delay();
    }

    public static int rarityOfSpreading(int vanilla) {
        return active().rarityOfSpreading(vanilla);
    }

    public static int rarityOfBurning(int vanilla) {
        return active().rarityOfBurning(vanilla);
    }

    public static int chanceToCatchFire(BlockState state, int vanilla) {
        return active().oddsOf(state, vanilla, CHANCE_TO_CATCH_FIRE);
    }

    public static int chanceToBurnAway(BlockState state, int vanilla) {
        return active().oddsOf(state, vanilla, CHANCE_TO_BURN_AWAY);
    }

    public static boolean isStoppedByRain() {
        return !active().isWaterproof();
    }

    public static boolean keepsFluidOut(BlockGetter level, BlockPos pos, BlockState state) {
        return state.getBlock() instanceof BaseFireBlock
                && LevelDna.of(level).elementsAt(pos, state).fire(state.getBlock()).isWaterproof();
    }

    public static boolean leavesSomethingBehind(Level level, BlockPos pos, Predicate<BlockState> canBurn) {
        Optional<Block> leftover = active().leftover().filter(block -> !canBurn.test(block.defaultBlockState()));
        leftover.ifPresent(block -> {
            level.setBlockAndUpdate(pos, block.defaultBlockState());
            NoteTracker.onPlaced(level, pos, ActiveElements.orVanilla().version());
        });
        return leftover.isPresent();
    }

    private static FireRules active() {
        return ActiveElements.orVanilla().fire(Blocks.FIRE);
    }
}
