package dev.oskrrr.backrooms.features.dna;

import dev.oskrrr.backrooms.shared.game.Surface;
import dev.oskrrr.backrooms.shared.game.SurfaceSound;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.block.Block;

import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;

record BlockSounds(Map<SurfaceSound, Optional<SoundEvent>> surface, double pitch, Replacement<NoiseFamily> noise) {
    static final BlockSounds VANILLA = new BlockSounds(Map.of(), 1.0, Replacement.asUsual());

    static BlockSounds of(Block block, BlockSoundGenes genes, Dna<Block> vanilla, Dna<Block> dna) {
        Map<SurfaceSound, Optional<SoundEvent>> surface = new EnumMap<>(SurfaceSound.class);
        genes.surface().forEach((kind, gene) -> dna.changedFrom(vanilla, block, gene)
                .ifPresent(value -> surface.put(kind, genes.libraries().get(kind).soundOf(value))));
        double pitch = dna.changedFrom(vanilla, block, BlockSoundGenes.PITCH).stream()
                .map(octaves -> Math.pow(2.0, octaves - vanilla.valueOf(block, BlockSoundGenes.PITCH)))
                .findAny().orElse(VANILLA.pitch());
        return new BlockSounds(surface, pitch, Replacement.of(block, genes.noise(), genes.families(), dna));
    }

    boolean isUsualSurface() {
        return surface.isEmpty() && pitch == VANILLA.pitch();
    }

    Surface surface(Surface vanilla) {
        Map<SurfaceSound, SoundEvent> sounds = new EnumMap<>(SurfaceSound.class);
        for (SurfaceSound kind : SurfaceSound.values()) {
            surface.getOrDefault(kind, vanilla.sound(kind)).ifPresent(sound -> sounds.put(kind, sound));
        }
        return new Surface(vanilla.volume(), (float) (vanilla.pitch() * pitch), sounds);
    }

    Optional<Utterance> noise(String kind, Utterance vanilla) {
        if (noise.isNothing()) {
            return Optional.empty();
        }
        SoundEvent sound = noise.piece().map(family -> family.counterpartOf(kind)).orElse(vanilla.sound());
        return Optional.of(new Utterance(sound, (float) (vanilla.pitch() * pitch)));
    }
}
