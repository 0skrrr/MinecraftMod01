package dev.oskrrr.backrooms.features.dna;

import net.minecraft.sounds.SoundEvent;

import java.util.Locale;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public enum Cry {
    AMBIENT,
    HURT,
    DEATH;

    private static final Pattern SOUND = Pattern.compile("entity\\..+\\.(?:[a-z_]+_)?(ambient|hurt|death)(?:_[a-z_]+)?");

    static Optional<Cry> of(SoundEvent sound) {
        Matcher matcher = SOUND.matcher(sound.location().getPath());
        return matcher.matches() ? Optional.of(valueOf(matcher.group(1).toUpperCase(Locale.ROOT))) : Optional.empty();
    }

    String soundName(String creature) {
        return "entity." + creature + "." + name().toLowerCase(Locale.ROOT);
    }
}
