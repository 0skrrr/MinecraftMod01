package dev.oskrrr.backrooms.mixin.dna.client;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.oskrrr.backrooms.features.dna.SoundBehaviours;
import dev.oskrrr.backrooms.features.dna.Utterance;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(ClientLevel.class)
public class ClientLevelSoundMixin {
    @WrapMethod(method = "playLocalSound(DDDLnet/minecraft/sounds/SoundEvent;Lnet/minecraft/sounds/SoundSource;FFZ)V")
    private void backrooms$useMutatedNoise(
            double x, double y, double z, SoundEvent sound, SoundSource source, float volume, float pitch, boolean isDelayed, Operation<Void> vanilla) {
        SoundBehaviours.noise((ClientLevel) (Object) this, x, y, z, source, new Utterance(sound, pitch))
                .ifPresent(changed -> vanilla.call(x, y, z, changed.sound(), source, volume, changed.pitch(), isDelayed));
    }
}
