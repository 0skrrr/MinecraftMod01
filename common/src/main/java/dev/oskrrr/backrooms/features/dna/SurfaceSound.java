package dev.oskrrr.backrooms.features.dna;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.block.SoundType;

import java.util.Locale;
import java.util.function.Function;

enum SurfaceSound {
    BREAK(SoundType::getBreakSound),
    STEP(SoundType::getStepSound),
    PLACE(SoundType::getPlaceSound),
    HIT(SoundType::getHitSound),
    FALL(SoundType::getFallSound);

    private final Function<SoundType, SoundEvent> sound;

    SurfaceSound(Function<SoundType, SoundEvent> sound) {
        this.sound = sound;
    }

    SoundEvent of(SoundType surface) {
        return sound.apply(surface);
    }

    String lowerCaseName() {
        return name().toLowerCase(Locale.ROOT);
    }
}
