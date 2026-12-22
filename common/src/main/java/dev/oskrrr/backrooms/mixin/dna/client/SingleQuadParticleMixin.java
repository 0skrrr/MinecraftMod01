package dev.oskrrr.backrooms.mixin.dna.client;

import dev.oskrrr.backrooms.features.dna.client.PaintedParticle;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(SingleQuadParticle.class)
public class SingleQuadParticleMixin {
    @ModifyVariable(method = "setSprite", at = @At("HEAD"), argsOnly = true)
    private TextureAtlasSprite backrooms$paintSprite(TextureAtlasSprite sprite) {
        return this instanceof PaintedParticle particle ? particle.backrooms$paint(sprite) : sprite;
    }
}
