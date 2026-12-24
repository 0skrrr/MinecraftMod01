package dev.oskrrr.backrooms.mixin.dna;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.oskrrr.backrooms.features.dna.SoundBehaviours;
import dev.oskrrr.backrooms.features.dna.Utterance;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(Level.class)
public class LevelSoundMixin {
    @WrapMethod(method = "playSound(Lnet/minecraft/world/entity/Entity;DDDLnet/minecraft/sounds/SoundEvent;Lnet/minecraft/sounds/SoundSource;FF)V")
    private void backrooms$useMutatedNoise(
            @Nullable Entity except, double x, double y, double z, SoundEvent sound, SoundSource source, float volume, float pitch, Operation<Void> vanilla) {
        SoundBehaviours.noise((Level) (Object) this, x, y, z, source, new Utterance(sound, pitch))
                .ifPresent(changed -> vanilla.call(except, x, y, z, changed.sound(), source, volume, changed.pitch()));
    }

    @WrapMethod(method = "playSound(Lnet/minecraft/world/entity/Entity;DDDLnet/minecraft/core/Holder;Lnet/minecraft/sounds/SoundSource;FF)V")
    private void backrooms$useMutatedNoise(
            @Nullable Entity except, double x, double y, double z, Holder<SoundEvent> sound, SoundSource source, float volume, float pitch, Operation<Void> vanilla) {
        SoundBehaviours.noise((Level) (Object) this, x, y, z, source, new Utterance(sound.value(), pitch))
                .ifPresent(changed -> vanilla.call(except, x, y, z, backrooms$holderOf(changed.sound(), sound), source, volume, changed.pitch()));
    }

    @WrapMethod(method = "playSound(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/sounds/SoundEvent;Lnet/minecraft/sounds/SoundSource;FF)V")
    private void backrooms$useMutatedNoise(
            @Nullable Entity except, Entity origin, SoundEvent sound, SoundSource source, float volume, float pitch, Operation<Void> vanilla) {
        SoundBehaviours.noise((Level) (Object) this, origin.getX(), origin.getY(), origin.getZ(), source, new Utterance(sound, pitch))
                .ifPresent(changed -> vanilla.call(except, origin, changed.sound(), source, volume, changed.pitch()));
    }

    @Unique
    private static Holder<SoundEvent> backrooms$holderOf(SoundEvent changed, Holder<SoundEvent> vanilla) {
        return changed.equals(vanilla.value()) ? vanilla : BuiltInRegistries.SOUND_EVENT.wrapAsHolder(changed);
    }
}
