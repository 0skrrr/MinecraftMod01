package dev.oskrrr.backrooms.mixin.dna;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.oskrrr.backrooms.features.dna.CreatureBehaviours;
import dev.oskrrr.backrooms.features.dna.EntityVersions;
import dev.oskrrr.backrooms.features.dna.Utterance;
import dev.oskrrr.backrooms.features.dna.Version;
import dev.oskrrr.backrooms.features.dna.VersionedEntity;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public class EntityVersionMixin implements VersionedEntity {
    @Unique
    private Version backrooms$version = Version.VANILLA;

    @Override
    public Version backrooms$version() {
        return backrooms$version;
    }

    @Override
    public void backrooms$rememberVersion(Version version) {
        backrooms$version = version;
    }

    @Inject(method = "<init>", at = @At("TAIL"))
    private void backrooms$takeVersionAtBirth(CallbackInfo callback) {
        backrooms$version = EntityVersions.atBirth((Entity) (Object) this);
    }

    @Inject(method = "saveWithoutId", at = @At("TAIL"))
    private void backrooms$saveVersion(ValueOutput output, CallbackInfo callback) {
        EntityVersions.save((Entity) (Object) this, output);
    }

    @Inject(method = "load", at = @At("HEAD"))
    private void backrooms$loadVersion(ValueInput input, CallbackInfo callback) {
        EntityVersions.load((Entity) (Object) this, input);
    }

    @WrapMethod(method = "playSound(Lnet/minecraft/sounds/SoundEvent;FF)V")
    private void backrooms$useMutatedVoice(SoundEvent sound, float volume, float pitch, Operation<Void> vanilla) {
        CreatureBehaviours.say((Entity) (Object) this, new Utterance(sound, pitch))
                .ifPresent(changed -> vanilla.call(changed.sound(), volume, changed.pitch()));
    }
}
