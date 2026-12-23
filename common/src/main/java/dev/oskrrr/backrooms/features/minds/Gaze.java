package dev.oskrrr.backrooms.features.minds;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;

final class Gaze {
    private static final double HALF_THE_VIEW = 0.5;

    private Gaze() {
    }

    static boolean isOn(Mob mob) {
        double sight = mob.getAttributeValue(Attributes.FOLLOW_RANGE);
        return ((ServerLevel) mob.level()).players().stream()
                .filter(player -> !player.isSpectator() && player.closerThan(mob, sight))
                .anyMatch(player -> mob.isLookingAtMe(player, HALF_THE_VIEW, false, true, mob.getEyeY(), mob.getY(HALF_THE_VIEW)));
    }
}
