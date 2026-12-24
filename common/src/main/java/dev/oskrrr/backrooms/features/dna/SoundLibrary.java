package dev.oskrrr.backrooms.features.dna;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;

import java.util.Comparator;
import java.util.List;
import java.util.function.ToDoubleFunction;
import java.util.stream.Stream;

record SoundLibrary(List<SoundEvent> sounds) {
    static final double CHANCE_OF_SILENCE = 0.1;

    static SoundLibrary of(Stream<SoundEvent> sounds) {
        return new SoundLibrary(sounds
                .filter(sound -> !isSilent(sound))
                .distinct()
                .sorted(Comparator.comparing(sound -> sound.location().toString()))
                .toList());
    }

    <T> Gene<T> gene(String name, ToDoubleFunction<T> vanilla) {
        return Gene.fromLibrary(name, sounds.size(), vanilla, vanilla).imaginedAsNothing(CHANCE_OF_SILENCE);
    }

    double valueOf(SoundEvent sound) {
        return isSilent(sound) ? Gene.NOTHING : Gene.valueOfPiece(sounds.indexOf(sound));
    }

    SoundEvent soundOf(double value) {
        return Gene.pieceOf(sounds, value).orElse(SoundEvents.EMPTY);
    }

    static boolean isSilent(SoundEvent sound) {
        return sound.equals(SoundEvents.EMPTY);
    }
}
