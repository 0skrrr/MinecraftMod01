package dev.oskrrr.backrooms.mixin.dna;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.oskrrr.backrooms.features.dna.SoundBehaviours;
import dev.oskrrr.backrooms.features.dna.Utterance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Player.class)
public class PlayerSoundMixin {
    @Unique
    private static final float VOLUME = 1.0F;
    @Unique
    private static final float USUAL_PITCH = 1.0F;

    @WrapOperation(
            method = "playServerSideSound",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;playSound(Lnet/minecraft/world/entity/Entity;DDDLnet/minecraft/sounds/SoundEvent;Lnet/minecraft/sounds/SoundSource;)V")
    )
    private void backrooms$strikeWithMutatedSound(
            Level level, Entity except, double x, double y, double z, SoundEvent sound, SoundSource source, Operation<Void> vanilla) {
        SoundBehaviours.strike((Player) (Object) this, new Utterance(sound, USUAL_PITCH))
                .ifPresent(changed -> level.playSound(except, x, y, z, changed.sound(), source, VOLUME, changed.pitch()));
    }
}
