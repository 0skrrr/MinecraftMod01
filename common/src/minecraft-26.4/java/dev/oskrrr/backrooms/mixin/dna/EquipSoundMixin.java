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
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Optional;
import java.util.function.Consumer;

@Mixin(LivingEntity.class)
public class EquipSoundMixin {
    @Unique
    private static final float VOLUME = 1.0F;
    @Unique
    private static final float USUAL_PITCH = 1.0F;

    @WrapOperation(method = "onEquipItem", at = @At(value = "INVOKE", target = "Ljava/util/Optional;ifPresent(Ljava/util/function/Consumer;)V"))
    private void backrooms$putOnWithMutatedSound(
            Optional<Holder<SoundEvent>> sound, Consumer<Holder<SoundEvent>> play, Operation<Void> vanilla,
            @Local(argsOnly = true, ordinal = 1) ItemStack item) {
        LivingEntity wearer = (LivingEntity) (Object) this;
        Optional<Utterance> usual = sound.map(equip -> new Utterance(equip.value(), USUAL_PITCH));
        Optional<Utterance> changed = usual.flatMap(equip -> SoundBehaviours.ofItem(ItemSound.EQUIP, wearer, item, equip));
        if (changed.equals(usual)) {
            vanilla.call(sound, play);
            return;
        }
        changed.ifPresent(equip -> wearer.level().playSound(
                null, wearer.getX(), wearer.getY(), wearer.getZ(), equip.sound(), wearer.getSoundSource(), VOLUME, equip.pitch()));
    }
}
