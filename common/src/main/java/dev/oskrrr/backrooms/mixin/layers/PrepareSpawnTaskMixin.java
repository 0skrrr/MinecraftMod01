package dev.oskrrr.backrooms.mixin.layers;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.oskrrr.backrooms.features.layers.Layers;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.config.PrepareSpawnTask;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Optional;

@Mixin(PrepareSpawnTask.class)
public class PrepareSpawnTaskMixin {
    @Shadow
    @Final
    private MinecraftServer server;

    @ModifyExpressionValue(
            method = "start",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer$SavedPosition;dimension()Ljava/util/Optional;")
    )
    private Optional<ResourceKey<Level>> backrooms$loadSavedLayer(Optional<ResourceKey<Level>> savedDimension) {
        savedDimension.ifPresent(dimension -> Layers.loadIfLayer(this.server, dimension));
        return savedDimension;
    }
}
