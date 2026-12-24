package dev.oskrrr.backrooms.features.dna;

import net.minecraft.core.BlockPos;

public record Lamp(BlockPos pos, LampHabits habits) {
    boolean isTimed() {
        return habits.time() != ShiningTime.ALWAYS;
    }

    public double strength(long tick) {
        return habits.flicker().strength(tick, pos.asLong());
    }
}
