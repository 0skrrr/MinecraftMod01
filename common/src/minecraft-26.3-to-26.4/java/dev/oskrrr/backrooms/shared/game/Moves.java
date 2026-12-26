package dev.oskrrr.backrooms.shared.game;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Prediction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public final class Moves {
    private Moves() {
    }

    public static void knockBack(LivingEntity entity, LivingEntity attacker, double power, Vec3 towardsAttacker) {
        entity.knockback(power, towardsAttacker.x, towardsAttacker.z, entity.damageSources().mobAttack(attacker), 0.0F);
    }

    public static void swingMainHand(Mob mob) {
        mob.swing(InteractionHand.MAIN_HAND, SwingAnimation.DEFAULT);
    }

    public static boolean teleport(LivingEntity entity, double x, double y, double z) {
        return entity.randomTeleport(x, y, z, false, _ -> false);
    }

    public static boolean canTeleportOnto(BlockState state) {
        return state.is(BlockTags.ENTITIES_CAN_TELEPORT_TO);
    }

    public static void throwItem(ServerPlayer player, ItemStack item) {
        player.drop(item, true, Prediction.SERVER_ONLY);
    }

    public static void announceTo(LivingEntity entity) {
        entity.syncVelocity = true;
    }
}
