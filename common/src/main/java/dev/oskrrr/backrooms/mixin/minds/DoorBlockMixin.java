package dev.oskrrr.backrooms.mixin.minds;

import dev.oskrrr.backrooms.features.minds.Mind;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DoorBlock.class)
public class DoorBlockMixin {
    @Inject(method = "setOpen", at = @At("HEAD"), cancellable = true)
    private void backrooms$forgetDoors(@Nullable Entity opener, Level level, BlockState state, BlockPos pos, boolean shouldOpen, CallbackInfo callback) {
        if (opener instanceof LivingEntity creature && Mind.of(creature).forgotDoors()) {
            callback.cancel();
        }
    }
}
