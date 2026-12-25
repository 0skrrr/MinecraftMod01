package dev.oskrrr.backrooms.mixin.dna;

import com.google.common.base.Supplier;
import com.google.common.base.Suppliers;
import dev.oskrrr.backrooms.features.dna.DnaSource;
import dev.oskrrr.backrooms.features.dna.LevelDna;
import dev.oskrrr.backrooms.features.dna.WorldSeed;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

@Mixin(Level.class)
public abstract class LevelMixin implements DnaSource {
    @Unique
    private final Supplier<LevelDna> backrooms$dna = Suppliers.memoize(this::backrooms$createDna);

    @Shadow
    public abstract ResourceKey<Level> dimension();

    @Shadow
    public abstract RegistryAccess registryAccess();

    @Override
    public LevelDna backrooms$dna() {
        return backrooms$dna.get();
    }

    @Unique
    private LevelDna backrooms$createDna() {
        return LevelDna.create(dimension(), WorldSeed.hashedSeedOf((Level) (Object) this), registryAccess());
    }
}
