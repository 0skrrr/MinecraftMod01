package dev.oskrrr.backrooms.shared.game;

import java.util.Locale;

public enum SurfaceSound {
    BREAK,
    STEP,
    PLACE,
    HIT,
    FALL;

    public String lowerCaseName() {
        return name().toLowerCase(Locale.ROOT);
    }
}
