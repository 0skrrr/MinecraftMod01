package dev.oskrrr.backrooms.features.behaviours;

import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;

public enum Action {
    NOTHING(Pace.NEVER, 0.0, 0.0, (_, _) -> { }),

    HURT(Pace.PULSE, 0.5, 3.0, BodyActions::hurt),
    IGNITE(Pace.PULSE, 1.0, 6.0, BodyActions::ignite),
    FREEZE(Pace.PULSE, 60.0, 200.0, BodyActions::freeze),
    POISON(MobEffects.POISON),
    WITHER(MobEffects.WITHER),
    REGENERATION(MobEffects.REGENERATION),
    LEVITATION(MobEffects.LEVITATION),
    SLOW_FALLING(MobEffects.SLOW_FALLING),
    BLINDNESS(MobEffects.BLINDNESS),
    DARKNESS(MobEffects.DARKNESS),
    INVISIBILITY(MobEffects.INVISIBILITY),
    HUNGER(MobEffects.HUNGER),
    GLOWING(MobEffects.GLOWING),
    SLOWNESS(MobEffects.SLOWNESS),
    SPEED(MobEffects.SPEED),
    WEAKNESS(MobEffects.WEAKNESS),
    MINING_FATIGUE(MobEffects.MINING_FATIGUE),

    DRAG(Pace.EVERY_TICK, 0.2, 0.9, MovementActions::drag),
    RUSH(Pace.EVERY_TICK, 1.1, 1.6, MovementActions::rush),
    LAUNCH(Pace.EVERY_TICK, 0.35, 0.9, MovementActions::launch),
    TELEPORT(Pace.PULSE, 2.0, 12.0, MovementActions::teleport),
    BOUNCE(Pace.NEVER, 0.3, 1.0, (_, _) -> { }),
    SCALE_FALL_DAMAGE(Pace.NEVER, 0.0, 2.5, (_, _) -> { }),

    THROW_AWAY(Pace.PULSE, 0.5, 2.0, CreatureActions::throwAway),
    PULL_CLOSER(Pace.PULSE, 0.5, 1.5, CreatureActions::pullCloser),
    DRAIN(Pace.PULSE, 1.0, 6.0, CreatureActions::drain),
    DISARM(Pace.PULSE, 0.1, 0.5, CreatureActions::disarm),

    GIVE_MILK(Pace.PULSE, 0.0, 0.0, (encounter, _) -> CreatureActions.giveMilk(encounter)),
    CARRY(Pace.PULSE, 0.0, 0.0, (encounter, _) -> CreatureActions.carry(encounter)),

    CRUMBLE(Pace.PULSE, 0.1, 1.0, BlockActions::crumble),
    ECHO(Pace.PULSE, 3.0, 12.0, BlockActions::echo),

    OPEN_CRAFTING_TABLE(BorrowedMenus.CRAFTING_TABLE),
    OPEN_STONECUTTER(BorrowedMenus.STONECUTTER),
    OPEN_LOOM(BorrowedMenus.LOOM),
    OPEN_CARTOGRAPHY_TABLE(BorrowedMenus.CARTOGRAPHY_TABLE),
    OPEN_GRINDSTONE(BorrowedMenus.GRINDSTONE),
    OPEN_SMITHING_TABLE(BorrowedMenus.SMITHING_TABLE),
    OPEN_ANVIL(BorrowedMenus.ANVIL),
    OPEN_ENDER_CHEST(BorrowedMenus.ENDER_CHEST);

    private static final double SHORTEST_EFFECT_SECONDS = 2.0;
    private static final double LONGEST_EFFECT_SECONDS = 12.0;

    private final Pace pace;
    private final double weakest;
    private final double strongest;
    private final Work work;

    Action(Pace pace, double weakest, double strongest, Work work) {
        this.pace = pace;
        this.weakest = weakest;
        this.strongest = strongest;
        this.work = work;
    }

    Action(Holder<MobEffect> effect) {
        this(Pace.PULSE, Action.SHORTEST_EFFECT_SECONDS, Action.LONGEST_EFFECT_SECONDS, BodyActions.effect(effect));
    }

    Action(BorrowedMenus menu) {
        this(Pace.PULSE, 0.0, 0.0, MenuActions.open(menu));
    }

    public boolean hasSetting() {
        return strongest > weakest;
    }

    double settingOf(double strength) {
        return weakest + strength * (strongest - weakest);
    }

    double strengthOf(double setting) {
        return (setting - weakest) / (strongest - weakest);
    }

    void run(Encounter encounter, double setting) {
        boolean isDue = switch (pace) {
            case NEVER -> false;
            case EVERY_TICK -> true;
            case PULSE -> !encounter.level().isClientSide() && encounter.isPulse();
        };
        if (isDue) {
            work.run(encounter, setting);
        }
    }

    private enum Pace {
        NEVER,
        EVERY_TICK,
        PULSE
    }

    interface Work {
        void run(Encounter encounter, double setting);
    }
}
