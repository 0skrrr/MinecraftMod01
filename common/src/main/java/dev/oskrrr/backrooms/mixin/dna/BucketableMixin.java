package dev.oskrrr.backrooms.mixin.dna;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.oskrrr.backrooms.features.dna.EntityVersions;
import dev.oskrrr.backrooms.features.dna.LevelDna;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Bucketable;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Bucketable.class)
public interface BucketableMixin {
    @WrapOperation(
            method = "bucketMobPickup",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/animal/Bucketable;saveToBucketTag(Lnet/minecraft/world/item/ItemStack;)V")
    )
    private static void backrooms$keepVersionInBucket(Bucketable creature, ItemStack bucket, Operation<Void> vanilla) {
        vanilla.call(creature, bucket);
        LivingEntity entity = (LivingEntity) creature;
        LevelDna.of(entity.level()).items().withVersion(bucket, EntityVersions.of(entity));
    }
}
