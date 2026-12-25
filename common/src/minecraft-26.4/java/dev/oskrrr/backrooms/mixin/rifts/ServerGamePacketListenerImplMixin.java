package dev.oskrrr.backrooms.mixin.rifts;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.oskrrr.backrooms.features.hallways.HallwayPassages;
import dev.oskrrr.backrooms.features.rifts.RiftPassage;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Slice;

@Mixin(ServerGamePacketListenerImpl.class)
public class ServerGamePacketListenerImplMixin {
    @Unique
    private static final String ACCEPTED_MOVE = "Lnet/minecraft/server/level/ServerPlayer;setOnGroundWithMovement(ZZLnet/minecraft/world/phys/Vec3;)V";

    @WrapOperation(
            method = {"handleMovePlayer", "handlePlayerPositionChange"},
            slice = @Slice(from = @At(value = "INVOKE", target = ACCEPTED_MOVE)),
            at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;updateFallDistanceAndCheckFallDamageForClientControlledEntity(Lnet/minecraft/world/phys/Vec3;Z)V", ordinal = 0)
    )
    private void backrooms$changeLayerBeforeLanding(ServerPlayer player, Vec3 movement, boolean onGround, Operation<Void> original) {
        if (!RiftPassage.tryEnter(player, movement) && !HallwayPassages.tryTake(player)) {
            original.call(player, movement, onGround);
        }
    }
}
