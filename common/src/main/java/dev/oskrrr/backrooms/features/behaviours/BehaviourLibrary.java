package dev.oskrrr.backrooms.features.behaviours;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import java.util.Arrays;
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
    private static final List<Action> MENUS = List.of(
            Action.OPEN_CRAFTING_TABLE, Action.OPEN_STONECUTTER, Action.OPEN_LOOM, Action.OPEN_CARTOGRAPHY_TABLE,
            Action.OPEN_GRINDSTONE, Action.OPEN_SMITHING_TABLE, Action.OPEN_ANVIL, Action.OPEN_ENDER_CHEST);
    private static final List<Action> ON_USE = join(join(ON_A_BODY, List.of(Action.LAUNCH)), MENUS);
    private static final List<Action> IN_A_FLUID = WHILE_MOVING.stream()
            .filter(action -> action != Action.CRUMBLE && action != Action.ECHO)
            .toList();
    private static final List<Action> BY_A_CREATURE = List.of(
            Action.IGNITE, Action.FREEZE,
            Action.POISON, Action.WITHER, Action.REGENERATION, Action.LEVITATION, Action.SLOW_FALLING,
            Action.BLINDNESS, Action.DARKNESS, Action.INVISIBILITY, Action.HUNGER, Action.GLOWING,
            Action.SLOWNESS, Action.SPEED, Action.WEAKNESS, Action.MINING_FATIGUE,
            Action.LAUNCH, Action.TELEPORT, Action.THROW_AWAY, Action.PULL_CLOSER, Action.ECHO);
    private static final List<Action> ON_HIT = join(BY_A_CREATURE, List.of(Action.DRAIN, Action.DISARM));
    private static final List<Action> ON_CONTACT = join(BY_A_CREATURE, List.of(Action.HURT));
    private static final List<Action> ON_USE_OF_A_CREATURE = join(
            join(BY_A_CREATURE, List.of(Action.HURT, Action.DISARM, Action.GIVE_MILK, Action.CARRY)), MENUS);
    private static final List<Action> ON_USE_OF_AN_ITEM = join(
            BY_A_CREATURE.stream().filter(action -> action != Action.THROW_AWAY && action != Action.PULL_CLOSER).toList(), MENUS);
    private static final List<Fuel> FUELS = Arrays.stream(Fuel.values()).toList();
    private static final List<Block> LEFTOVERS = List.of(
            Blocks.SAND, Blocks.GRAVEL, Blocks.CLAY, Blocks.MUD, Blocks.SNOW_BLOCK, Blocks.MOSS_BLOCK,
            Blocks.TUFF, Blocks.CALCITE, Blocks.DRIPSTONE_BLOCK, Blocks.SMOOTH_BASALT, Blocks.PRISMARINE);

    private BehaviourLibrary() {
    }

    public static List<Action> actionsFor(Trigger trigger) {
        return switch (trigger) {
            case STEP, TOUCH -> WHILE_MOVING;
            case LAND -> ON_LANDING;
            case USE -> ON_USE;
        };
    }

    public static List<Action> actionsInFire() {
        return WHILE_MOVING;
    }

    public static List<Action> actionsInFluid() {
        return IN_A_FLUID;
    }

    public static List<Action> actionsOfAHit() {
        return ON_HIT;
    }

    public static List<Action> actionsOfContact() {
        return ON_CONTACT;
    }

    public static List<Action> actionsOfUsingACreature() {
        return ON_USE_OF_A_CREATURE;
    }

    public static List<Action> actionsOfUsingAnItem() {
        return ON_USE_OF_AN_ITEM;
    }

    public static List<Fuel> fuels() {
        return FUELS;
    }

    public static List<Block> leftovers() {
        return LEFTOVERS;
    }

    private static List<Action> join(List<Action> first, List<Action> second) {
        return Stream.concat(first.stream(), second.stream()).toList();
    }
}
