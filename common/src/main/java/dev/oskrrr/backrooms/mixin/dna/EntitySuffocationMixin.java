package dev.oskrrr.backrooms.mixin.dna;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.oskrrr.backrooms.features.dna.CreatureBehaviours;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Entity.class)
public class EntitySuffocationMixin {
    @ModifyExpressionValue(
            method = "isInWall",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/EntityDimensions;width()F")
    )
    private float backrooms$breatheWithTheUsualWidth(float width) {
        return (float) (width / CreatureBehaviours.growthOf((Entity) (Object) this));
    }

    @ModifyExpressionValue(
            method = "isInWall",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;getEyePosition()Lnet/minecraft/world/phys/Vec3;")
    )
    private Vec3 backrooms$breatheAtTheUsualHeight(Vec3 eyes) {
        Entity creature = (Entity) (Object) this;
        double usualHeight = creature.getEyeHeight() / CreatureBehaviours.growthOf(creature);
        return new Vec3(eyes.x, creature.getY() + usualHeight, eyes.z);
    }
}
