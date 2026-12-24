package dev.oskrrr.backrooms.features.dna;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;

import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;

record BlockSounds(Map<SurfaceSound, SoundEvent> surface, double pitch, Replacement<NoiseFamily> noise) {
    static final BlockSounds VANILLA = new BlockSounds(Map.of(), 1.0, Replacement.asUsual());

    static BlockSounds of(Block block, BlockSoundGenes genes, Dna<Block> vanilla, Dna<Block> dna) {
        Map<SurfaceSound, SoundEvent> surface = new EnumMap<>(SurfaceSound.class);
        genes.surface().forEach((kind, gene) -> dna.changedFrom(vanilla, block, gene)
                .ifPresent(value -> surface.put(kind, genes.libraries().get(kind).soundOf(value))));
        double pitch = dna.changedFrom(vanilla, block, BlockSoundGenes.PITCH).stream()
                .map(octaves -> Math.pow(2.0, octaves - vanilla.valueOf(block, BlockSoundGenes.PITCH)))
                .findAny().orElse(VANILLA.pitch());
        return new BlockSounds(surface, pitch, Replacement.of(block, genes.noise(), genes.families(), dna));
    }

    SoundType surface(SoundType vanilla) {
        if (surface.isEmpty() && pitch == VANILLA.pitch()) {
            return vanilla;
        }
        return new SoundType(
                vanilla.getVolume(), (float) (vanilla.getPitch() * pitch),
                soundOf(SurfaceSound.BREAK, vanilla), soundOf(SurfaceSound.STEP, vanilla), soundOf(SurfaceSound.PLACE, vanilla),
                soundOf(SurfaceSound.HIT, vanilla), soundOf(SurfaceSound.FALL, vanilla));
    }

    private SoundEvent soundOf(SurfaceSound kind, SoundType vanilla) {
        return surface.getOrDefault(kind, kind.of(vanilla));
    }

    Optional<Utterance> noise(String kind, Utterance vanilla) {
        if (noise.isNothing()) {
            return Optional.empty();
        }
        SoundEvent sound = noise.piece().map(family -> family.counterpartOf(kind)).orElse(vanilla.sound());
        return Optional.of(new Utterance(sound, (float) (vanilla.pitch() * pitch)));
    }
}
