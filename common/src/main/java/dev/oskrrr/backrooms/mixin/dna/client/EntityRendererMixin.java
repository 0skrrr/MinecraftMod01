package dev.oskrrr.backrooms.mixin.dna.client;

import dev.oskrrr.backrooms.features.dna.EntityVersions;
import dev.oskrrr.backrooms.features.dna.VersionedEntity;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityRenderer.class)
public class EntityRendererMixin {
    @Inject(method = "extractRenderState", at = @At("HEAD"))
    private void backrooms$rememberVersion(Entity entity, EntityRenderState state, float partialTicks, CallbackInfo callback) {
        ((VersionedEntity) state).backrooms$rememberVersion(EntityVersions.of(entity));
    }
}
