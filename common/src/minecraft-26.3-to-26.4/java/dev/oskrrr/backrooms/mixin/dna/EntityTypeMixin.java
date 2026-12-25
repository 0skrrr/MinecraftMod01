package dev.oskrrr.backrooms.mixin.dna;

import com.llamalad7.mixinextras.sugar.Local;
import dev.oskrrr.backrooms.features.dna.EntityVersions;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PostSpawnProcessor;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(EntityType.class)
public class EntityTypeMixin {
    @ModifyVariable(method = "appendDefaultStackConfig", at = @At("HEAD"), argsOnly = true)
    private static <T extends Entity> PostSpawnProcessor<T> backrooms$giveVersionOfItem(PostSpawnProcessor<T> config, @Local(argsOnly = true) ItemStack item) {
        PostSpawnProcessor<T> versioned = entity -> EntityVersions.giveFromItem(entity, item);
        return versioned.andThen(config);
    }
}
