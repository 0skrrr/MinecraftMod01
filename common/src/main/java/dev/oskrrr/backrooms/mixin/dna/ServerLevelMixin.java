package dev.oskrrr.backrooms.mixin.dna;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.oskrrr.backrooms.features.dna.EntityVersions;
import dev.oskrrr.backrooms.features.dna.LevelDna;
import dev.oskrrr.backrooms.features.dna.WorldNotes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerLevel.class)
public class ServerLevelMixin {
    @Inject(method = "<init>", at = @At("TAIL"))
    private void backrooms$loadBlockVersions(CallbackInfo callback) {
        ServerLevel level = (ServerLevel) (Object) this;
        LevelDna.of(level).keepNotesIn(WorldNotes.of(level.getServer()).in(level.dimension()));
    }

    @WrapOperation(method = "tickNonPassenger", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;tick()V"))
    private void backrooms$tickAsVersion(Entity entity, Operation<Void> vanilla) {
        EntityVersions.tick(entity, () -> vanilla.call(entity));
    }

    @WrapOperation(method = "tickPassenger", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;rideTick()V"))
    private void backrooms$rideAsVersion(Entity entity, Operation<Void> vanilla) {
        EntityVersions.tick(entity, () -> vanilla.call(entity));
    }
}
