package dev.oskrrr.backrooms.mixin.dna;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.oskrrr.backrooms.features.dna.ItemSound;
import dev.oskrrr.backrooms.features.dna.SoundBehaviours;
import dev.oskrrr.backrooms.features.dna.Utterance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.Consumable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Consumable.class)
public class ConsumableMixin {
    @WrapOperation(
            method = "emitParticlesAndSounds",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;playSound(Lnet/minecraft/sounds/SoundEvent;FF)V")
    )
    private void backrooms$eatWithMutatedSound(
            LivingEntity user, SoundEvent sound, float volume, float pitch, Operation<Void> vanilla, @Local(argsOnly = true) ItemStack item) {
        SoundBehaviours.ofItem(ItemSound.CONSUME, user, item, new Utterance(sound, pitch))
                .ifPresent(changed -> SoundBehaviours.withoutItem(() -> vanilla.call(user, changed.sound(), volume, changed.pitch())));
    }
}
