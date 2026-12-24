package dev.oskrrr.backrooms.features.dna;

import net.minecraft.tags.FluidTags;
import net.minecraft.world.attribute.EnvironmentAttributeMap;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public final class WorldBehaviours {
    private static final int BREATH_TO_START_RUNNING = 60;

    private WorldBehaviours() {
    }

    public static double gravity(Level level, double vanilla) {
        return vanilla * rulesOf(level).gravity();
    }

    public static double fallPower(LivingEntity faller, double fallDistance, double vanilla) {
        WorldRules rules = rulesOf(faller.level());
        double lighterFall = fallDistance * (1.0 - rules.gravity());
        return (vanilla - lighterFall) * rules.landing();
    }

    public static float exhaustion(Player player, float vanilla) {
        return (float) (vanilla * rulesOf(player.level()).appetite());
    }

    public static float healingFromFood(Player player, float vanilla) {
        return (float) (vanilla * rulesOf(player.level()).healing());
    }

    public static int airAfterHolding(LivingEntity breather, int before, int vanilla) {
        WorldRules rules = rulesOf(breather.level());
        if (rules.air() == Air.NOT_NEEDED) {
            return before;
        }
        if (vanilla >= before || before <= 0) {
            return vanilla;
        }
        double used = (before - vanilla) * rules.breath();
        int whole = (int) used;
        int chance = breather.getRandom().nextDouble() < used - whole ? 1 : 0;
        return Math.max(before - whole - chance, 0);
    }

    public static int airAfterInhaling(LivingEntity breather, int before, int vanilla) {
        return breather instanceof Player player && isPanting(player) ? before : vanilla;
    }

    public static void pant(Player player) {
        if (!player.level().isClientSide() && isPanting(player)) {
            int air = player.getAirSupply();
            player.setAirSupply(Math.max(airAfterHolding(player, air, air - 1), 0));
        }
    }

    private static boolean isPanting(Player player) {
        return isAirThinFor(player) && player.isSprinting() && !player.isEyeInFluid(FluidTags.WATER);
    }

    public static boolean canStartRunning(Player player) {
        return !isAirThinFor(player) || player.isEyeInFluid(FluidTags.WATER) || player.getAirSupply() >= BREATH_TO_START_RUNNING;
    }

    public static boolean canKeepRunning(Player player) {
        return !isAirThinFor(player) || player.isEyeInFluid(FluidTags.WATER) || player.getAirSupply() > 0;
    }

    public static float pitch(Level level, float vanilla) {
        return (float) (vanilla * rulesOf(level).pitch());
    }

    public static float earshot(Level level, float vanilla) {
        return (float) (vanilla * rulesOf(level).earshot());
    }

    public static EnvironmentAttributeMap surroundings(Level level) {
        return rulesOf(level).surroundings();
    }

    private static boolean isAirThinFor(Player player) {
        return rulesOf(player.level()).air() == Air.THIN && !player.getAbilities().invulnerable;
    }

    private static WorldRules rulesOf(Level level) {
        return LevelDna.of(level).worldRules();
    }
}
