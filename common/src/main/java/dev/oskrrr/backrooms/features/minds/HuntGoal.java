package dev.oskrrr.backrooms.features.minds;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import org.jspecify.annotations.Nullable;

final class HuntGoal extends UrgeGoal {
    private static final int TICKS_BETWEEN_BITES = 20;
    private static final float WEAK_BITE = 2.0F;

    private final Subject subject;
    private @Nullable LivingEntity prey;
    private long bitesAgainAt;

    HuntGoal(PathfinderMob mob, Subject subject) {
        super(mob, Flag.MOVE, Flag.LOOK);
        this.subject = subject;
    }

    @Override
    boolean canBegin() {
        prey = subject.nearestTo(mob, TargetingConditions.forCombat()).orElse(null);
        return prey != null;
    }

    @Override
    boolean canGoOn() {
        return prey != null && prey.level() == mob.level() && mob.canAttack(prey)
                && mob.closerThan(prey, mob.getAttributeValue(Attributes.FOLLOW_RANGE));
    }

    @Override
    public void start() {
        super.start();
        mob.setAggressive(true);
    }

    @Override
    void act() {
        mob.getLookControl().setLookAt(prey);
        if (isTimeToDecide()) {
            mob.getNavigation().moveTo(prey, walking());
        }
        if (now() >= bitesAgainAt && mob.isWithinMeleeAttackRange(prey) && mob.getSensing().hasLineOfSight(prey)) {
            bitesAgainAt = now() + TICKS_BETWEEN_BITES;
            bite((ServerLevel) mob.level(), prey);
        }
    }

    private void bite(ServerLevel level, LivingEntity victim) {
        mob.swing(InteractionHand.MAIN_HAND);
        if (mob.getAttributes().hasAttribute(Attributes.ATTACK_DAMAGE)) {
            mob.doHurtTarget(level, victim);
        } else {
            victim.hurtServer(level, mob.damageSources().mobAttack(mob), WEAK_BITE);
        }
    }

    @Override
    public void stop() {
        super.stop();
        mob.setAggressive(false);
        prey = null;
    }
}
