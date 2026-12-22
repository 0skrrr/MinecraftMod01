package dev.oskrrr.backrooms.features.behaviours;

import java.util.List;
import java.util.stream.Stream;

public final class BehaviourLibrary {
    private static final List<Action> ON_A_BODY = List.of(
            Action.HURT, Action.IGNITE, Action.FREEZE,
            Action.POISON, Action.WITHER, Action.REGENERATION, Action.LEVITATION, Action.SLOW_FALLING,
            Action.BLINDNESS, Action.DARKNESS, Action.INVISIBILITY, Action.HUNGER, Action.GLOWING,
            Action.TELEPORT, Action.CRUMBLE, Action.ECHO);
    private static final List<Action> WHILE_MOVING = join(ON_A_BODY, List.of(Action.DRAG, Action.RUSH, Action.LAUNCH));
    private static final List<Action> ON_LANDING = join(ON_A_BODY, List.of(Action.BOUNCE, Action.SCALE_FALL_DAMAGE));
    private static final List<Action> ON_USE = join(ON_A_BODY, List.of(
            Action.LAUNCH,
            Action.OPEN_CRAFTING_TABLE, Action.OPEN_STONECUTTER, Action.OPEN_LOOM, Action.OPEN_CARTOGRAPHY_TABLE,
            Action.OPEN_GRINDSTONE, Action.OPEN_SMITHING_TABLE, Action.OPEN_ANVIL, Action.OPEN_ENDER_CHEST));

    private BehaviourLibrary() {
    }

    public static List<Action> actionsFor(Trigger trigger) {
        return switch (trigger) {
            case STEP, TOUCH -> WHILE_MOVING;
            case LAND -> ON_LANDING;
            case USE -> ON_USE;
        };
    }

    private static List<Action> join(List<Action> first, List<Action> second) {
        return Stream.concat(first.stream(), second.stream()).toList();
    }
}
