package dev.oskrrr.backrooms.mixin.dna;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.oskrrr.backrooms.features.dna.ContactBehaviours;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.fish.Pufferfish;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Pufferfish.class)
public class PufferfishMixin {
    @WrapOperation(
            method = "touch",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Mob;addEffect(Lnet/minecraft/world/effect/MobEffectInstance;Lnet/minecraft/world/entity/Entity;)Z")
    )
    private boolean backrooms$keepOnlyUsualVenomForMobs(Mob victim, MobEffectInstance effect, Entity attacker, Operation<Boolean> vanilla) {
        return ContactBehaviours.hitsAsUsual(attacker) && vanilla.call(victim, effect, attacker);
    }

    @WrapOperation(
            method = "playerTouch",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;addEffect(Lnet/minecraft/world/effect/MobEffectInstance;Lnet/minecraft/world/entity/Entity;)Z")
    )
    private boolean backrooms$keepOnlyUsualVenomForPlayers(Player victim, MobEffectInstance effect, Entity attacker, Operation<Boolean> vanilla) {
        return ContactBehaviours.hitsAsUsual(attacker) && vanilla.call(victim, effect, attacker);
    }
}
