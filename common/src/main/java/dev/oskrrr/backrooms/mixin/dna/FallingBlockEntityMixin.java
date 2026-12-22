package dev.oskrrr.backrooms.mixin.dna;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.oskrrr.backrooms.features.dna.LevelDna;
import dev.oskrrr.backrooms.features.dna.NoteTracker;
import dev.oskrrr.backrooms.features.dna.Version;
import dev.oskrrr.backrooms.features.dna.VersionCarrier;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FallingBlockEntity.class)
public class FallingBlockEntityMixin implements VersionCarrier {
    @Unique
    private static final String BLOCK_VERSION = "backrooms:block_version";

    @Unique
    private @Nullable Version backrooms$version;

    @Override
    public void backrooms$carryVersion(Version version) {
        backrooms$version = version;
    }

    @WrapOperation(
            method = "fall",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;I)Z")
    )
    private static boolean backrooms$pickUpVersion(
            Level level, BlockPos pos, BlockState state, int flags, Operation<Boolean> original, @Local FallingBlockEntity entity) {
        ((VersionCarrier) entity).backrooms$carryVersion(LevelDna.of(level).versionAt(pos));
        return original.call(level, pos, state, flags);
    }

    @WrapOperation(
            method = "tick",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;I)Z")
    )
    private boolean backrooms$putDownVersion(Level level, BlockPos pos, BlockState state, int flags, Operation<Boolean> original) {
        boolean hasLanded = original.call(level, pos, state, flags);
        if (hasLanded && backrooms$version != null) {
            NoteTracker.onPlaced(level, pos, backrooms$version);
        }
        return hasLanded;
    }

    @WrapOperation(
            method = "tick",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/item/FallingBlockEntity;spawnAtLocation(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/level/ItemLike;)Lnet/minecraft/world/entity/item/ItemEntity;")
    )
    private @Nullable ItemEntity backrooms$dropVersion(FallingBlockEntity entity, ServerLevel level, ItemLike block, Operation<ItemEntity> original) {
        if (backrooms$version == null) {
            return original.call(entity, level, block);
        }
        return entity.spawnAtLocation(level, LevelDna.of(level).items().withVersion(new ItemStack(block), backrooms$version));
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void backrooms$saveVersion(ValueOutput output, CallbackInfo callback) {
        output.storeNullable(BLOCK_VERSION, Version.NOTE_CODEC, backrooms$version);
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void backrooms$loadVersion(ValueInput input, CallbackInfo callback) {
        backrooms$version = input.read(BLOCK_VERSION, Version.NOTE_CODEC).orElse(null);
    }
}
