package dev.oskrrr.backrooms.mixin.dna.client;

import dev.oskrrr.backrooms.features.dna.DnaSource;
import dev.oskrrr.backrooms.features.dna.LevelDna;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.chunk.RenderSectionRegion;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(RenderSectionRegion.class)
public class RenderSectionRegionMixin implements DnaSource {
    @Shadow
    @Final
    private ClientLevel level;

    @Override
    public LevelDna backrooms$dna() {
        return LevelDna.of(level);
    }
}
