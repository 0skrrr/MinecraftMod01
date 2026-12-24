package dev.oskrrr.backrooms.features.behaviours;

import net.minecraft.core.BlockPos;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;

import java.util.function.UnaryOperator;

public sealed interface Cause {
    boolean isPulseFor(LivingEntity affected);

    boolean isPredictedByClients();

    SoundType footsteps();

    DamageSource damage(LivingEntity affected);

    record OfBlock(Trigger trigger, BlockPos pos, BlockState state) implements Cause {
        private static final int TICKS_BETWEEN_PULSES = 20;

        @Override
        public boolean isPulseFor(LivingEntity affected) {
            return !trigger.isContinuous() || (affected.level().getGameTime() + affected.getId()) % TICKS_BETWEEN_PULSES == 0;
        }

        @Override
        public boolean isPredictedByClients() {
            return true;
        }

        @Override
        public SoundType footsteps() {
            return state.getSoundType();
        }

        @Override
        public DamageSource damage(LivingEntity affected) {
            return affected.damageSources().generic();
        }
    }

    record OfCreature(LivingEntity creature, UnaryOperator<ItemStack> markGoods) implements Cause {
        public OfCreature(LivingEntity creature) {
            this(creature, UnaryOperator.identity());
        }

        @Override
        public boolean isPulseFor(LivingEntity affected) {
            return true;
        }

        @Override
        public boolean isPredictedByClients() {
            return false;
        }

        @Override
        public SoundType footsteps() {
            return creature.getBlockStateOn().getSoundType();
        }

        @Override
        public DamageSource damage(LivingEntity affected) {
            return affected.damageSources().mobAttack(creature);
        }
    }

    record OfItem(LivingEntity user) implements Cause {
        @Override
        public boolean isPulseFor(LivingEntity affected) {
            return true;
        }

        @Override
        public boolean isPredictedByClients() {
            return false;
        }

        @Override
        public SoundType footsteps() {
            return user.getBlockStateOn().getSoundType();
        }

        @Override
        public DamageSource damage(LivingEntity affected) {
            return affected.damageSources().generic();
        }
    }
}
