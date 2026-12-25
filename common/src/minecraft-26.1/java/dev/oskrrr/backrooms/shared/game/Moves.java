package dev.oskrrr.backrooms.shared.game;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public final class Moves {
    private Moves() {
    }

    public static void knockBack(LivingEntity entity, LivingEntity attacker, double power, Vec3 towardsAttacker) {
        entity.knockback(power, towardsAttacker.x, towardsAttacker.z);
    }

    public static void swingMainHand(Mob mob) {
        mob.swing(InteractionHand.MAIN_HAND);
    }

    public static boolean teleport(LivingEntity entity, double x, double y, double z) {
        return entity.randomTeleport(x, y, z, false);
    }

    public static boolean canTeleportOnto(BlockState state) {
        return state.blocksMotion();
    }

    public static void throwItem(ServerPlayer player, ItemStack item) {
        player.drop(item, true);
    }

    public static void announceTo(LivingEntity entity) {
        entity.hurtMarked = true;
    }
}
