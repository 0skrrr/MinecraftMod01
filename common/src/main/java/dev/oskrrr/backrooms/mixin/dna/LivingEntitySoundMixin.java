package dev.oskrrr.backrooms.mixin.dna;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.oskrrr.backrooms.features.dna.ItemSound;
import dev.oskrrr.backrooms.features.dna.SoundBehaviours;
import dev.oskrrr.backrooms.features.dna.Utterance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LivingEntity.class)
public class LivingEntitySoundMixin {
    @WrapOperation(
            method = "breakItem",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;playLocalSound(DDDLnet/minecraft/sounds/SoundEvent;Lnet/minecraft/sounds/SoundSource;FFZ)V")
    )
    private void backrooms$breakWithMutatedSound(
            Level level, double x, double y, double z, SoundEvent sound, SoundSource source, float volume, float pitch, boolean isDelayed,
            Operation<Void> vanilla, @Local(argsOnly = true) ItemStack item) {
        SoundBehaviours.ofItem(ItemSound.BREAK, (LivingEntity) (Object) this, item, new Utterance(sound, pitch))
                .ifPresent(changed -> vanilla.call(level, x, y, z, changed.sound(), source, volume, changed.pitch(), isDelayed));
    }
}
