package dev.oskrrr.backrooms.mixin.dna.client;

import dev.oskrrr.backrooms.features.dna.client.Looks;
import dev.oskrrr.backrooms.features.dna.client.PaintedParticle;
import dev.oskrrr.backrooms.features.inventions.client.InventedLooks;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.particle.TerrainParticle;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TerrainParticle.class)
public abstract class TerrainParticleMixin extends SingleQuadParticle implements PaintedParticle {
    @Shadow
    @Final
    private BlockPos pos;

    protected TerrainParticleMixin(ClientLevel level, double x, double y, double z, TextureAtlasSprite sprite) {
        super(level, x, y, z, sprite);
    }

    @Inject(
            method = "<init>(Lnet/minecraft/client/multiplayer/ClientLevel;DDDDDDLnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;)V",
            at = @At("TAIL")
    )
    private void backrooms$paintDust(
            ClientLevel level, double x, double y, double z, double xa, double ya, double za, BlockState state, BlockPos pos, CallbackInfo callback) {
        setSprite(InventedLooks.dustAt(state, level, pos).orElse(sprite));
    }

    @Override
    public TextureAtlasSprite backrooms$paint(TextureAtlasSprite vanilla) {
        return Looks.at(level, pos).map(look -> look.paint(vanilla)).orElse(vanilla);
    }
}
