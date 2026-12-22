package dev.oskrrr.backrooms.features.behaviours;

public enum Trigger {
    STEP(true),
    LAND(false),
    TOUCH(true),
    USE(false);

    private final boolean isContinuous;

    Trigger(boolean isContinuous) {
        this.isContinuous = isContinuous;
    }

    boolean isContinuous() {
        return isContinuous;
    }
}
