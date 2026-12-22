package dev.oskrrr.backrooms.features.dna;

import dev.oskrrr.backrooms.features.behaviours.Behaviour;
import dev.oskrrr.backrooms.features.behaviours.Trigger;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;

import java.util.Optional;
import java.util.function.BooleanSupplier;
import java.util.function.Predicate;

public final class FluidBehaviours {
    private FluidBehaviours() {
    }

    public static int delay(Fluid fluid, int vanilla) {
        return (int) active(fluid).delay().orElse(vanilla);
    }

    public static int dropOff(Fluid fluid, int vanilla) {
        return (int) active(fluid).dropOff().orElse(vanilla);
    }

    public static int sight(Fluid fluid, int vanilla) {
        return (int) active(fluid).sight().orElse(vanilla);
    }

    public static boolean makesSources(Fluid fluid, boolean vanilla) {
        return active(fluid).makesSources().orElse(vanilla ? 1.0 : 0.0) == 1.0;
    }

    public static boolean replacesTouch(Level level, BlockPos pos, FluidState fluid, Entity entity) {
        BlockState state = level.getBlockState(pos);
        Optional<Behaviour> changed = LevelDna.of(level).elementsAt(pos, state).fluid(fluid.getType()).touch();
        if (changed.isPresent() && pos.equals(entity.blockPosition())) {
            BlockBehaviours.run(changed.get(), Trigger.TOUCH, level, pos, state, entity);
        }
        return changed.isPresent();
    }

    public static boolean react(Level level, BlockPos pos, BooleanSupplier vanilla) {
        BlockState state = level.getBlockState(pos);
        LayerElements elements = LevelDna.of(level).elementsAt(pos, state);
        FluidState fluid = state.getFluidState();
        Replacement<Block> reaction = elements.fluid(fluid.getType()).reaction(fluid.isSource());
        if (reaction.isNothing() || !vanilla.getAsBoolean()) {
            return false;
        }
        reaction.piece().ifPresent(product -> level.setBlockAndUpdate(pos, product.defaultBlockState()));
        NoteTracker.onPlaced(level, pos, elements.version());
        return true;
    }

    public static boolean ignoresWater(BlockGetter level, BlockPos pos, FluidState fluid) {
        return LevelDna.of(level).elementsAt(pos, level.getBlockState(pos)).fluid(fluid.getType()).reaction(fluid.isSource()).isNothing();
    }

    public static boolean fallOntoWater(Level level, BlockPos pos, BlockState vanilla, Predicate<BlockState> place) {
        LayerElements elements = ActiveElements.orVanilla();
        Replacement<Block> reaction = elements.fluid(Fluids.LAVA).fallReaction();
        BlockState product = reaction.piece().map(Block::defaultBlockState).orElse(vanilla);
        boolean isPlaced = !reaction.isNothing() && place.test(product);
        if (isPlaced) {
            NoteTracker.onPlaced(level, pos, elements.version());
        }
        return isPlaced;
    }

    private static FluidRules active(Fluid fluid) {
        return ActiveElements.orVanilla().fluid(fluid);
    }
}
