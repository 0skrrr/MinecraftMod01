package dev.oskrrr.backrooms.mixin.dna;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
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
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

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

    @Inject(method = "fall", at = @At("HEAD"))
    private static void backrooms$readVersion(
            Level level, BlockPos pos, BlockState state, CallbackInfoReturnable<FallingBlockEntity> callback, @Share("version") LocalRef<Version> version) {
        version.set(LevelDna.of(level).versionAt(pos));
    }

    @Inject(method = "fall", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z"))
    private static void backrooms$pickUpVersion(
            CallbackInfoReturnable<FallingBlockEntity> callback, @Local FallingBlockEntity entity, @Share("version") LocalRef<Version> version) {
        ((VersionCarrier) entity).backrooms$carryVersion(version.get());
    }

    @Inject(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;getChunkSource()Lnet/minecraft/server/level/ServerChunkCache;", ordinal = 0))
    private void backrooms$putDownVersion(CallbackInfo callback, @Local BlockPos pos, @Local ServerLevel level) {
        if (backrooms$version != null) {
            NoteTracker.onPlaced(level, pos, backrooms$version);
        }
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
