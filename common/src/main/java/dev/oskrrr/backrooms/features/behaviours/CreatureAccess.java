package dev.oskrrr.backrooms.features.behaviours;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.level.Level;

import java.util.Optional;
import java.util.function.BiFunction;

record CreatureAccess(LivingEntity creature) implements ContainerLevelAccess {
    @Override
    public <T> Optional<T> evaluate(BiFunction<Level, BlockPos, T> action) {
        return Optional.ofNullable(action.apply(creature.level(), creature.blockPosition()));
    }

    boolean isInReach(Player player, double extraReach) {
        return creature.isAlive() && creature.level() == player.level() && player.isWithinEntityInteractionRange(creature, extraReach);
    }
}
