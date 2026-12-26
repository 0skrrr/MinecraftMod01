package dev.oskrrr.backrooms.mixin.copies;

import dev.oskrrr.backrooms.features.copies.StructureMobs;
import dev.oskrrr.backrooms.features.copies.StructureResident;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Mob.class)
public class MobMixin implements StructureResident {
    @Unique
    private @Nullable BlockPos backrooms$home;

    @Override
    public @Nullable BlockPos backrooms$home() {
        return backrooms$home;
    }

    @Override
    public void backrooms$settleAt(@Nullable BlockPos home) {
        backrooms$home = home;
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void backrooms$saveHome(ValueOutput output, CallbackInfo callback) {
        output.storeNullable(StructureMobs.HOME, BlockPos.CODEC, backrooms$home);
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void backrooms$loadHome(ValueInput input, CallbackInfo callback) {
        backrooms$home = input.read(StructureMobs.HOME, BlockPos.CODEC).orElse(null);
    }
}
