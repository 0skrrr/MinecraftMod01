package dev.oskrrr.backrooms.mixin.dna;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.oskrrr.backrooms.features.dna.ElementSpreading;
import dev.oskrrr.backrooms.features.dna.LevelDna;
import dev.oskrrr.backrooms.features.dna.Version;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.BucketPickup;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BucketItem.class)
public class BucketItemMixin {
    @WrapMethod(method = "use")
    private InteractionResult backrooms$pourFluidOfSameVersion(Level level, Player player, InteractionHand hand, Operation<InteractionResult> vanilla) {
        return ElementSpreading.from(level, player.getItemInHand(hand), () -> vanilla.call(level, player, hand));
    }

    @WrapOperation(
            method = "use",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/BucketPickup;pickupBlock(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/level/LevelAccessor;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)Lnet/minecraft/world/item/ItemStack;")
    )
    private ItemStack backrooms$scoopVersion(
            BucketPickup block, LivingEntity user, LevelAccessor accessor, BlockPos pos, BlockState state, Operation<ItemStack> vanilla) {
        LevelDna dna = LevelDna.of(accessor);
        Version version = dna.contentVersionAt(pos, state);
        return dna.items().withVersion(vanilla.call(block, user, accessor, pos, state), version);
    }
}
