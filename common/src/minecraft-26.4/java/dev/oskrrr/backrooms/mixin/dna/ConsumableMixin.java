package dev.oskrrr.backrooms.mixin.dna;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.oskrrr.backrooms.features.dna.ItemSound;
import dev.oskrrr.backrooms.features.dna.SoundBehaviours;
import dev.oskrrr.backrooms.features.dna.Utterance;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.component.Consumable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Optional;
import java.util.function.Consumer;

@Mixin(Consumable.class)
public class ConsumableMixin {
    @Unique
    private static final float LOUD = 1.0F;
    @Unique
    private static final float QUIET = 0.5F;
    @Unique
    private static final float USUAL_PITCH = 1.0F;
    @Unique
    private static final float LOWEST_DRINKING_PITCH = 0.9F;
    @Unique
    private static final float EATING_PITCH_SPREAD = 0.2F;

    @Shadow
    @Final
    private ItemUseAnimation animation;

    @WrapOperation(method = "emitParticlesAndSounds", at = @At(value = "INVOKE", target = "Ljava/util/Optional;ifPresent(Ljava/util/function/Consumer;)V"))
    private void backrooms$eatWithMutatedSound(
            Optional<Holder<SoundEvent>> sound, Consumer<Holder<SoundEvent>> play, Operation<Void> vanilla,
            @Local(argsOnly = true) RandomSource random, @Local(argsOnly = true) LivingEntity user, @Local(argsOnly = true) ItemStack item) {
        Optional<Utterance> usual = sound.map(bite -> new Utterance(bite.value(), USUAL_PITCH));
        Optional<Utterance> changed = usual.flatMap(bite -> SoundBehaviours.ofItem(ItemSound.CONSUME, user, item, bite));
        if (changed.equals(usual)) {
            SoundBehaviours.withoutItem(() -> vanilla.call(sound, play));
            return;
        }
        boolean isDrink = animation == ItemUseAnimation.DRINK;
        float volume = isDrink || random.nextBoolean() ? QUIET : LOUD;
        float pitch = isDrink ? Mth.randomBetween(random, LOWEST_DRINKING_PITCH, USUAL_PITCH) : random.triangle(USUAL_PITCH, EATING_PITCH_SPREAD);
        changed.ifPresent(bite -> SoundBehaviours.withoutItem(() -> user.playSound(bite.sound(), volume, bite.pitch() * pitch)));
    }
}
