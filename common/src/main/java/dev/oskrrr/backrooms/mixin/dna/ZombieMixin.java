package dev.oskrrr.backrooms.mixin.dna;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.oskrrr.backrooms.features.dna.ContactBehaviours;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.zombie.Zombie;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Zombie.class)
public class ZombieMixin {
    @WrapOperation(
            method = "doHurtTarget",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;igniteForSeconds(F)V")
    )
    private void backrooms$igniteOnlyAsUsual(Entity victim, float seconds, Operation<Void> vanilla) {
        if (ContactBehaviours.hitsAsUsual((Zombie) (Object) this)) {
            vanilla.call(victim, seconds);
        }
    }
}
