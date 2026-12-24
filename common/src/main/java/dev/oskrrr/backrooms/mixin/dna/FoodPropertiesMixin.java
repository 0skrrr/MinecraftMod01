package dev.oskrrr.backrooms.mixin.dna;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.oskrrr.backrooms.features.dna.ItemSound;
import dev.oskrrr.backrooms.features.dna.SoundBehaviours;
import dev.oskrrr.backrooms.features.dna.Utterance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(FoodProperties.class)
public class FoodPropertiesMixin {
    @WrapOperation(
            method = "onConsume",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;playSound(Lnet/minecraft/world/entity/Entity;DDDLnet/minecraft/sounds/SoundEvent;Lnet/minecraft/sounds/SoundSource;FF)V")
    )
    private void backrooms$swallowWithMutatedSound(
            Level level, Entity except, double x, double y, double z, SoundEvent sound, SoundSource source, float volume, float pitch, Operation<Void> vanilla,
            @Local(argsOnly = true) LivingEntity user, @Local(argsOnly = true) ItemStack item, @Local(argsOnly = true) Consumable consumable) {
        if (!sound.equals(consumable.sound().value())) {
            vanilla.call(level, except, x, y, z, sound, source, volume, pitch);
            return;
        }
        SoundBehaviours.ofItem(ItemSound.CONSUME, user, item, new Utterance(sound, pitch)).ifPresent(changed -> SoundBehaviours.withoutItem(
                () -> vanilla.call(level, except, x, y, z, changed.sound(), source, volume, changed.pitch())));
    }
}
