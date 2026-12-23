package dev.oskrrr.backrooms.mixin.dna;

import dev.oskrrr.backrooms.features.dna.CreatureUse;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.cow.AbstractCow;
import net.minecraft.world.entity.animal.cow.MushroomCow;
import net.minecraft.world.entity.animal.goat.Goat;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin({AbstractCow.class, Goat.class, MushroomCow.class})
public class MilkedMobMixin {
    @ModifyArg(
            method = "mobInteract",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemUtils;createFilledResult"),
            index = 2
    )
    private ItemStack backrooms$giveVersionToMilk(ItemStack milk) {
        return CreatureUse.markGoods((LivingEntity) (Object) this, milk);
    }
}
