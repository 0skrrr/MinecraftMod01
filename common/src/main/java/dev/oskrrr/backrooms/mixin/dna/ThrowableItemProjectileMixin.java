package dev.oskrrr.backrooms.mixin.dna;

import dev.oskrrr.backrooms.features.dna.EntityVersions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ThrowableItemProjectile.class)
public class ThrowableItemProjectileMixin {
    @Inject(
            method = "<init>(Lnet/minecraft/world/entity/EntityType;DDDLnet/minecraft/world/level/Level;Lnet/minecraft/world/item/ItemStack;)V",
            at = @At("TAIL")
    )
    private void backrooms$takeVersionOfItem(
            EntityType<? extends ThrowableItemProjectile> type, double x, double y, double z, Level level, ItemStack item, CallbackInfo callback) {
        EntityVersions.giveFromItem((ThrowableItemProjectile) (Object) this, item);
    }
}
