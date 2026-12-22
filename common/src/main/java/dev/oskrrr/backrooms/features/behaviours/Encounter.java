package dev.oskrrr.backrooms.features.behaviours;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public record Encounter(Trigger trigger, Level level, BlockPos pos, BlockState state, LivingEntity entity) {
    private static final int TICKS_BETWEEN_PULSES = 20;

    boolean isPulse() {
        return !trigger.isContinuous() || (level.getGameTime() + entity.getId()) % TICKS_BETWEEN_PULSES == 0;
    }
}
