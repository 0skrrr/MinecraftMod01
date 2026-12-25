package dev.oskrrr.backrooms.mixin.dna;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.oskrrr.backrooms.features.dna.ItemSound;
import dev.oskrrr.backrooms.features.dna.SoundBehaviours;
import dev.oskrrr.backrooms.features.dna.Utterance;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Optional;
import java.util.function.Consumer;

@Mixin(FoodProperties.class)
public class FoodPropertiesMixin {
    @Unique
    private static final float VOLUME = 1.0F;
    @Unique
    private static final float USUAL_PITCH = 1.0F;
    @Unique
    private static final float PITCH_SPREAD = 0.4F;

    @WrapOperation(method = "onConsume", at = @At(value = "INVOKE", target = "Ljava/util/Optional;ifPresent(Ljava/util/function/Consumer;)V"))
    private void backrooms$swallowWithMutatedSound(
            Optional<Holder<SoundEvent>> sound, Consumer<Holder<SoundEvent>> play, Operation<Void> vanilla,
            @Local(argsOnly = true) LivingEntity user, @Local(argsOnly = true) ItemStack item) {
        Optional<Utterance> usual = sound.map(swallow -> new Utterance(swallow.value(), USUAL_PITCH));
        Optional<Utterance> changed = usual.flatMap(swallow -> SoundBehaviours.ofItem(ItemSound.CONSUME, user, item, swallow));
        if (changed.equals(usual)) {
            SoundBehaviours.withoutItem(() -> vanilla.call(sound, play));
            return;
        }
        float pitch = user.getRandom().triangle(USUAL_PITCH, PITCH_SPREAD);
        changed.ifPresent(swallow -> SoundBehaviours.withoutItem(() -> user.playSound(swallow.sound(), VOLUME, swallow.pitch() * pitch)));
    }
}
