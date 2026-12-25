package dev.oskrrr.backrooms.features.behaviours;

import dev.oskrrr.backrooms.shared.game.Moves;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

import java.util.function.UnaryOperator;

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
        if (encounter.cause() instanceof Cause.OfCreature(LivingEntity creature, _)) {
            Vec3 towardsCreature = creature.position().subtract(encounter.entity().position()).scale(direction);
            Moves.knockBack(encounter.entity(), creature, power, towardsCreature);
            encounter.announceMovement();
        }
    }

    static void drain(Encounter encounter, double health) {
        if (encounter.cause() instanceof Cause.OfCreature(LivingEntity creature, _)) {
            creature.heal((float) health);
        }
    }

    static void disarm(Encounter encounter, double chance) {
        if (encounter.entity() instanceof ServerPlayer player && player.getRandom().nextDouble() < chance) {
            ItemStack held = player.getInventory().removeFromSelected(true);
            Moves.throwItem(player, held);
        }
    }

    static void giveMilk(Encounter encounter) {
        if (encounter.cause() instanceof Cause.OfCreature(LivingEntity creature, UnaryOperator<ItemStack> markGoods)
                && encounter.entity() instanceof Player player
                && isHoldingBucket(player)) {
            InteractionHand hand = player.getMainHandItem().is(Items.BUCKET) ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
            ItemStack milk = markGoods.apply(Items.MILK_BUCKET.getDefaultInstance());
            player.setItemInHand(hand, ItemUtils.createFilledResult(player.getItemInHand(hand), player, milk));
            creature.playSound(SoundEvents.COW_MILK);
        }
    }

    static boolean isHoldingBucket(Player player) {
        return player.isHolding(Items.BUCKET);
    }

    static void carry(Encounter encounter) {
        if (encounter.cause() instanceof Cause.OfCreature(LivingEntity creature, _)
                && encounter.entity() instanceof Player player
                && canCarry(creature, player)) {
            player.startRiding(creature);
        }
    }

    static boolean canCarry(LivingEntity creature, Player player) {
        return !creature.isVehicle() && !player.isPassenger() && !player.isSecondaryUseActive();
    }
}
