package dev.oskrrr.backrooms.features.dna;

import dev.oskrrr.backrooms.features.behaviours.Action;
import dev.oskrrr.backrooms.features.behaviours.Behaviour;
import dev.oskrrr.backrooms.features.behaviours.Cause;
import dev.oskrrr.backrooms.features.behaviours.Encounter;
import dev.oskrrr.backrooms.features.behaviours.Trigger;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Optional;

public final class BlockBehaviours {
    private BlockBehaviours() {
    }

    public static boolean replacesStep(Level level, BlockPos pos, BlockState state, Entity entity) {
        Optional<Behaviour> changed = changed(Trigger.STEP, level, pos, state);
        if (changed.isPresent() && !entity.isSteppingCarefully()) {
            run(changed.get(), Trigger.STEP, pos, state, entity);
        }
        return changed.isPresent();
    }

    public static boolean replacesLanding(Level level, BlockPos pos, BlockState state, Entity entity, double fallDistance) {
        Optional<Behaviour> changed = changed(Trigger.LAND, level, pos, state);
        if (changed.isEmpty()) {
            return false;
        }
        entity.causeFallDamage(fallDistance, changed.get().fallDamageFactor(), level.damageSources().fall());
        if (changed.get().isNoticedAfter(fallDistance)) {
            run(changed.get(), Trigger.LAND, pos, state, entity);
        }
        return true;
    }

    public static boolean replacesMovementAfterLanding(Level level, BlockPos pos, Entity entity) {
        Optional<Behaviour> changed = changed(Trigger.LAND, level, pos, level.getBlockState(pos));
        changed.ifPresent(behaviour -> entity.setDeltaMovement(behaviour.movementAfterLanding(entity)));
        return changed.isPresent();
    }

    public static boolean replacesTouch(Level level, BlockPos pos, BlockState state, Entity entity) {
        Optional<Behaviour> changed = changed(Trigger.TOUCH, level, pos, state);
        changed.ifPresent(behaviour -> run(behaviour, Trigger.TOUCH, pos, state, entity));
        return changed.isPresent();
    }

    public static boolean replacesUse(Level level, BlockPos pos, BlockState state) {
        return changed(Trigger.USE, level, pos, state).isPresent();
    }

    public static Optional<InteractionResult> use(Level level, BlockPos pos, BlockState state, Player player) {
        return changed(Trigger.USE, level, pos, state).map(behaviour -> {
            if (behaviour.action() == Action.NOTHING) {
                return InteractionResult.PASS;
            }
            run(behaviour, Trigger.USE, pos, state, player);
            return InteractionResult.SUCCESS;
        });
    }

    private static Optional<Behaviour> changed(Trigger trigger, Level level, BlockPos pos, BlockState state) {
        LevelDna dna = LevelDna.of(level);
        if (trigger == Trigger.TOUCH && state.getBlock() instanceof BaseFireBlock) {
            return dna.elementsAt(pos, state).fire(state.getBlock()).touch();
        }
        return dna.behavioursAt(pos).changed(trigger, state.getBlock());
    }

    static void run(Behaviour behaviour, Trigger trigger, BlockPos pos, BlockState state, Entity entity) {
        if (entity instanceof LivingEntity living && living.isAlive()) {
            behaviour.run(new Encounter(new Cause.OfBlock(trigger, pos.immutable(), state), living));
        }
    }
}
