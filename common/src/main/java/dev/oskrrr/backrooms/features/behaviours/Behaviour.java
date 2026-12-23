package dev.oskrrr.backrooms.features.behaviours;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public record Behaviour(Action action, double strength) {
    private static final double SLOWEST_BOUNCING_FALL = 0.1;
    private static final double SHORTEST_NOTICED_FALL = 1.0;

    static Behaviour withSetting(Action action, double setting) {
        return new Behaviour(action, action.strengthOf(setting));
    }

    static Behaviour of(Action action) {
        return new Behaviour(action, 0.0);
    }

    double setting() {
        return action.settingOf(strength);
    }

    public void run(Encounter encounter) {
        action.run(encounter, setting());
    }

    public boolean answers(LivingEntity creature, Player player) {
        return switch (action) {
            case NOTHING -> false;
            case GIVE_MILK -> CreatureActions.isHoldingBucket(player);
            case CARRY -> CreatureActions.canCarry(creature, player);
            default -> true;
        };
    }

    public float fallDamageFactor() {
        return switch (action) {
            case NOTHING, BOUNCE -> 0.0F;
            case SCALE_FALL_DAMAGE -> (float) setting();
            default -> 1.0F;
        };
    }

    public boolean isNoticedAfter(double fallDistance) {
        return fallDistance >= SHORTEST_NOTICED_FALL;
    }

    public Vec3 movementAfterLanding(Entity entity) {
        Vec3 movement = entity.getDeltaMovement();
        boolean isBouncing = action == Action.BOUNCE && !entity.isSuppressingBounce() && movement.y < -SLOWEST_BOUNCING_FALL;
        return new Vec3(movement.x, isBouncing ? -movement.y * setting() : 0.0, movement.z);
    }
}
