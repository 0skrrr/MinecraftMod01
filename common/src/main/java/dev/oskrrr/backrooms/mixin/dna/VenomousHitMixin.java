package dev.oskrrr.backrooms.mixin.dna;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.oskrrr.backrooms.features.dna.ContactBehaviours;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.bee.Bee;
import net.minecraft.world.entity.monster.skeleton.WitherSkeleton;
import net.minecraft.world.entity.monster.spider.CaveSpider;
import net.minecraft.world.entity.monster.zombie.Husk;
import net.minecraft.world.entity.projectile.ShulkerBullet;
import net.minecraft.world.entity.projectile.hurtingprojectile.WitherSkull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({Bee.class, CaveSpider.class, Husk.class, WitherSkeleton.class, ShulkerBullet.class, WitherSkull.class})
public class VenomousHitMixin {
    @WrapOperation(
            method = {"doHurtTarget", "onHitEntity"},
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;addEffect(Lnet/minecraft/world/effect/MobEffectInstance;Lnet/minecraft/world/entity/Entity;)Z")
    )
    private boolean backrooms$keepOnlyUsualVenom(LivingEntity victim, MobEffectInstance effect, Entity attacker, Operation<Boolean> vanilla) {
        return ContactBehaviours.hitsAsUsual(attacker) && vanilla.call(victim, effect, attacker);
    }
}
