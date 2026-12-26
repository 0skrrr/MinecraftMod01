package dev.oskrrr.backrooms.mixin.layers;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.oskrrr.backrooms.features.layers.BackroomsWorldType;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.dimension.LevelStem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Map;
import java.util.Set;

@Mixin(MinecraftServer.class)
public class MinecraftServerMixin {
    @ModifyExpressionValue(
            method = "createLevels",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/core/Registry;entrySet()Ljava/util/Set;")
    )
    private Set<Map.Entry<ResourceKey<LevelStem>, LevelStem>> backrooms$skipMarker(Set<Map.Entry<ResourceKey<LevelStem>, LevelStem>> dimensions) {
        return BackroomsWorldType.withoutMarker(dimensions);
    }
}
