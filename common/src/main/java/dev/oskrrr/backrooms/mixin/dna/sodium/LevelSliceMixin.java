package dev.oskrrr.backrooms.mixin.dna.sodium;

import dev.oskrrr.backrooms.features.dna.DnaSource;
import dev.oskrrr.backrooms.features.dna.LevelDna;
import net.caffeinemc.mods.sodium.client.world.LevelSlice;
import net.minecraft.client.multiplayer.ClientLevel;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

@Pseudo
@Mixin(LevelSlice.class)
public class LevelSliceMixin implements DnaSource {
    @Shadow
    @Final
    private ClientLevel level;

    @Override
    public LevelDna backrooms$dna() {
        return LevelDna.of(level);
    }
}
