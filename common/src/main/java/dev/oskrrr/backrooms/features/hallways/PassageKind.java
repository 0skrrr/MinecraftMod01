package dev.oskrrr.backrooms.features.hallways;

public enum PassageKind {
    STAIRS_WITHIN_LAYER(true, true),
    STAIRS_DOWN(true, false),
    STAIRS_UP(false, true),
    DROP(true, false),
    LANDING(false, true);

    private final boolean opensAbove;
    private final boolean opensBelow;

    PassageKind(boolean opensAbove, boolean opensBelow) {
        this.opensAbove = opensAbove;
        this.opensBelow = opensBelow;
    }

    public boolean opensAbove() {
        return opensAbove;
    }

    public boolean opensBelow() {
        return opensBelow;
    }

    public boolean isShaft() {
        return this == DROP || this == LANDING;
    }
}
