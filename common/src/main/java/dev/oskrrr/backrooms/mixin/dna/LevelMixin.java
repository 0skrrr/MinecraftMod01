package dev.oskrrr.backrooms.mixin.dna;

import dev.oskrrr.backrooms.features.dna.DnaSource;
import dev.oskrrr.backrooms.features.dna.LevelDna;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.BiomeManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Level.class)
public abstract class LevelMixin implements DnaSource {
    @Unique
    private volatile LevelDna backrooms$dna = LevelDna.VANILLA;

    @Shadow
    public abstract ResourceKey<Level> dimension();

    @Shadow
    public abstract BiomeManager getBiomeManager();

    @Shadow
    public abstract RegistryAccess registryAccess();

    @Inject(method = "<init>", at = @At("TAIL"))
    private void backrooms$chooseDna(CallbackInfo callback) {
        long seed = ((BiomeManagerAccessor) getBiomeManager()).backrooms$hashedWorldSeed();
        backrooms$dna = LevelDna.create(dimension(), seed, registryAccess());
    }

    @Override
    public LevelDna backrooms$dna() {
        return backrooms$dna;
    }
}
