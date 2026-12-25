package dev.oskrrr.backrooms.features.dna;

import com.google.common.base.Supplier;
import com.google.common.base.Suppliers;
import dev.oskrrr.backrooms.features.inventions.Inventable;
import dev.oskrrr.backrooms.shared.game.Surface;
import dev.oskrrr.backrooms.shared.game.SurfaceSound;
import dev.oskrrr.backrooms.shared.game.Surfaces;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;

import java.util.Collection;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

record BlockSoundGenes(
        Species<Block> species, Map<SurfaceSound, SoundLibrary> libraries, Map<SurfaceSound, Gene<Block>> surface, Gene<Block> noise, List<NoiseFamily> families) {
    static final Gene<Block> PITCH = Gene.decimal("block.sound.pitch", -1.0, 1.0, BlockSoundGenes::pitch).neverBorrowed();

    private static final Supplier<BlockSoundGenes> VANILLA = Suppliers.memoize(BlockSoundGenes::readVanilla);

    static BlockSoundGenes vanilla() {
        return VANILLA.get();
    }

    private static BlockSoundGenes readVanilla() {
        Map<String, Block> blocks = BuiltInRegistries.BLOCK.entrySet().stream()
                .filter(entry -> !(entry.getValue() instanceof Inventable) && !entry.getValue().defaultBlockState().isAir())
                .collect(Collectors.toMap(entry -> entry.getKey().identifier().toString(), Map.Entry::getValue));
        Map<SurfaceSound, SoundLibrary> libraries = new EnumMap<>(SurfaceSound.class);
        Map<SurfaceSound, Gene<Block>> surface = new EnumMap<>(SurfaceSound.class);
        for (SurfaceSound kind : SurfaceSound.values()) {
            SoundLibrary library = SoundLibrary.of(blocks.values().stream().flatMap(block -> surfaceOf(block).sound(kind).stream()));
            libraries.put(kind, library);
            surface.put(kind, library.gene("block.sound." + kind.lowerCaseName(), block -> surfaceOf(block).sound(kind).map(library::valueOf).orElse((double) Gene.NOTHING)));
        }
        List<NoiseFamily> families = NoiseFamily.allMatching(NoiseFamily.OF_BLOCKS);
        Gene<Block> noise = Gene.<Block>fromLibrary("block.sound.noise", families.size(), _ -> Gene.AS_USUAL, block -> Gene.codeOf(block.getClass().getName()))
                .imaginedAsNothing(SoundLibrary.CHANCE_OF_SILENCE);
        List<Gene<Block>> genes = Stream.of(surface.values(), List.of(PITCH, noise)).flatMap(Collection::stream).toList();
        return new BlockSoundGenes(new Species<>(genes, blocks, block -> List.of(block.getClass().getName())), libraries, surface, noise, families);
    }

    private static Surface surfaceOf(Block block) {
        return Surfaces.of(block.defaultBlockState());
    }

    private static double pitch(Block block) {
        return StrictMath.log(surfaceOf(block).pitch()) / StrictMath.log(2.0);
    }
}
