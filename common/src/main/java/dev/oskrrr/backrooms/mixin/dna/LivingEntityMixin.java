package dev.oskrrr.backrooms.mixin.dna;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.oskrrr.backrooms.features.dna.CreatureBehaviours;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.storage.loot.LootTable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Optional;

@Mixin(LivingEntity.class)
public class LivingEntityMixin {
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
}
