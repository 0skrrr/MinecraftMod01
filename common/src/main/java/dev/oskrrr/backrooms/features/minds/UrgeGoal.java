package dev.oskrrr.backrooms.features.minds;

import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.util.GoalUtils;
import net.minecraft.world.entity.npc.villager.AbstractVillager;

import java.util.EnumSet;
import java.util.List;


abstract class UrgeGoal extends Goal {
    private static final int TICKS_BETWEEN_LOOKS = 20;
    private static final int LONGEST_TICKS = 600;
    private static final int RESTING_TICKS = 100;
    private static final int TICKS_BETWEEN_DECISIONS = 10;
    private static final double BRISK_WALK = 0.3;
    private static final double RUNNING = 1.5;

    protected final PathfinderMob mob;
    private long looksAgainAt;
    private long endsAt;
    private long decidesAt;

    UrgeGoal(PathfinderMob mob, Flag... flags) {
        this.mob = mob;
        setFlags(EnumSet.copyOf(List.of(flags)));
    }

    abstract boolean canBegin();

    abstract boolean canGoOn();

    abstract void act();

    @Override
    public final boolean canUse() {
        if (now() < looksAgainAt || isHeldBack()) {
            return false;
        }
        looksAgainAt = now() + TICKS_BETWEEN_LOOKS + mob.getRandom().nextInt(TICKS_BETWEEN_LOOKS);
        return canBegin();
    }

    @Override
    public final boolean canContinueToUse() {
        return now() < endsAt && !isHeldBack() && canGoOn();
    }

    @Override
    public void start() {
        endsAt = now() + LONGEST_TICKS;
        decidesAt = 0L;
    }

    @Override
    public void stop() {
        looksAgainAt = now() + restingTicks();
        if (isMoving()) {
            mob.getNavigation().stop();
        }
    }

    @Override
    public final boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public final void tick() {
        if (isMoving()) {
            mob.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
            mob.getBrain().eraseMemory(MemoryModuleType.LOOK_TARGET);
        }
        act();
    }

    int restingTicks() {
        return RESTING_TICKS;
    }

    protected final long now() {
        return mob.level().getGameTime();
    }

    protected final double walking() {
        double usual = mob.getAttributeBaseValue(Attributes.MOVEMENT_SPEED);
        return GoalUtils.hasGroundPathNavigation(mob) && usual > BRISK_WALK ? BRISK_WALK / usual : 1.0;
    }

    protected final double running() {
        return walking() * RUNNING;
    }

    protected final boolean isTimeToDecide() {
        if (now() < decidesAt) {
            return false;
        }
        decidesAt = now() + TICKS_BETWEEN_DECISIONS + mob.getRandom().nextInt(TICKS_BETWEEN_DECISIONS);
        return true;
    }

    private boolean isMoving() {
        return getFlags().contains(Flag.MOVE);
    }

    private boolean isHeldBack() {
        return mob.isSleeping()
                || mob instanceof TamableAnimal pet && pet.isOrderedToSit()
                || mob instanceof AbstractVillager villager && villager.isTrading();
    }
}
