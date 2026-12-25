package dev.oskrrr.backrooms.shared.game;

import net.minecraft.sounds.SoundEvent;

import java.util.Map;
import java.util.Optional;

public record Surface(float volume, float pitch, Map<SurfaceSound, SoundEvent> sounds) {
    public Optional<SoundEvent> sound(SurfaceSound kind) {
        return Optional.ofNullable(sounds.get(kind));
    }
}
