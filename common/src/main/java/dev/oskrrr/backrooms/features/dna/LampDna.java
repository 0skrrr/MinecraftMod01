package dev.oskrrr.backrooms.features.dna;

import com.google.common.base.Supplier;
import com.google.common.base.Suppliers;
import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import net.minecraft.world.level.block.Block;

import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

final class LampDna {
    private static final int REMEMBERED_VERSIONS = 256;

    private final Supplier<MutationEngine<Block>> engine;
    private final LoadingCache<Version, Map<Block, LampHabits>> habits = CacheBuilder.newBuilder()
            .maximumSize(REMEMBERED_VERSIONS)
            .build(CacheLoader.from(this::habitsOf));

    LampDna(long seed, double mutationChance) {
        this.engine = Suppliers.memoize(() -> new MutationEngine<>(LampGenes.species(), seed, mutationChance));
    }

    LampHabits of(Block lamp, Version version) {
        return version.equals(Version.VANILLA) ? LampHabits.VANILLA : habits.getUnchecked(version).getOrDefault(lamp, LampHabits.VANILLA);
    }

    private Map<Block, LampHabits> habitsOf(Version version) {
        Species<Block> species = LampGenes.species();
        Dna<Block> vanilla = new Dna<>(species, species.vanilla());
        Dna<Block> dna = engine.get().dnaOf(version);
        return species.things().stream().collect(Collectors.toUnmodifiableMap(Function.identity(), lamp -> LampHabits.of(lamp, vanilla, dna)));
    }
}
