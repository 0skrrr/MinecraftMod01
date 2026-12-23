package dev.oskrrr.backrooms.features.behaviours;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

final class CreatureActions {
    private CreatureActions() {
    }

    static void throwAway(Encounter encounter, double power) {
        shove(encounter, power, 1.0);
    }

    static void pullCloser(Encounter encounter, double power) {
        shove(encounter, power, -1.0);
    }

    private static void shove(Encounter encounter, double power, double direction) {
        if (encounter.cause() instanceof Cause.OfCreature(LivingEntity creature)) {
            Vec3 towardsCreature = creature.position().subtract(encounter.entity().position()).scale(direction);
            encounter.entity().knockback(power, towardsCreature.x, towardsCreature.z);
            encounter.announceMovement();
        }
    }

    static void drain(Encounter encounter, double health) {
        if (encounter.cause() instanceof Cause.OfCreature(LivingEntity creature)) {
            creature.heal((float) health);
        }
    }

    static void disarm(Encounter encounter, double chance) {
        if (encounter.entity() instanceof ServerPlayer player && player.getRandom().nextDouble() < chance) {
            ItemStack held = player.getInventory().removeFromSelected(true);
            player.drop(held, true);
        }
    }
}
