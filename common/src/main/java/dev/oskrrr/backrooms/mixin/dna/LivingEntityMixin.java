package dev.oskrrr.backrooms.mixin.dna;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.oskrrr.backrooms.features.dna.ContactBehaviours;
import dev.oskrrr.backrooms.features.dna.CreatureBehaviours;
import dev.oskrrr.backrooms.features.dna.RestingTouch;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.storage.loot.LootTable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;

@Mixin(LivingEntity.class)
public class LivingEntityMixin implements RestingTouch {
    @Unique
    private int backrooms$touchesAgainAt;

    @Override
    public int backrooms$touchesAgainAt() {
        return backrooms$touchesAgainAt;
    }

    @Override
    public void backrooms$restTouchUntil(int tick) {
        backrooms$touchesAgainAt = tick;
    }

    @Inject(method = "<init>", at = @At("TAIL"))
    private void backrooms$shapeMutatedBody(CallbackInfo callback) {
        CreatureBehaviours.shapeNewborn((LivingEntity) (Object) this);
    }

    @ModifyExpressionValue(
            method = "dropFromLootTable(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/damagesource/DamageSource;Z)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;getLootTable()Ljava/util/Optional;")
    )
    private Optional<ResourceKey<LootTable>> backrooms$dropMutatedLoot(Optional<ResourceKey<LootTable>> vanilla) {
        return CreatureBehaviours.lootTable((LivingEntity) (Object) this, vanilla);
    }

    @Inject(method = "hurtServer", at = @At("RETURN"))
    private void backrooms$sufferMutatedHit(ServerLevel level, DamageSource source, float damage, CallbackInfoReturnable<Boolean> callback) {
        if (callback.getReturnValueZ()) {
            ContactBehaviours.onHit((LivingEntity) (Object) this, source);
        }
    }
}
