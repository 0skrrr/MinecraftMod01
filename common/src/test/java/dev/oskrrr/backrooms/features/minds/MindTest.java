package dev.oskrrr.backrooms.features.minds;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.entity.ai.behavior.AnimalPanic;
import net.minecraft.world.entity.ai.behavior.MoveToTargetSink;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.SitWhenOrderedToGoal;
import net.minecraft.world.entity.ai.goal.SwellGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NonTameRandomTargetGoal;
import net.minecraft.world.entity.schedule.Activity;
import net.minecraft.world.level.pathfinder.PathType;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MindTest {
    private static final int VANILLA_DROP = 3;

    @BeforeAll
    static void startMinecraft() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    private static Mind without(Drive... drives) {
        return Mind.of(Set.of(drives), Map.of(), Map.of(), 0);
    }

    private static Mind towards(Terrain terrain, Attitude attitude) {
        return Mind.of(Set.of(), Map.of(), Map.of(terrain, attitude), 0);
    }

    @Test
    void goalsBelongToTheDriveBehindThem() {
        assertEquals(Optional.of(Drive.FEAR), Drive.behind(AvoidEntityGoal.class));
        assertEquals(Optional.of(Drive.WANDERING), Drive.behind(WaterAvoidingRandomStrollGoal.class));
        assertEquals(Optional.of(Drive.HUNT), Drive.behind(NonTameRandomTargetGoal.class));
        assertEquals(Optional.of(Drive.REVENGE), Drive.behind(HurtByTargetGoal.class));
    }

    @Test
    void lostDriveTakesOnlyItsOwnGoalsAway() {
        Mind fearless = without(Drive.FEAR);
        assertFalse(fearless.stillDoes(PanicGoal.class));
        assertFalse(fearless.stillDoes(AnimalPanic.class));
        assertFalse(fearless.stillDoes(Activity.PANIC));
        assertTrue(fearless.stillDoes(NearestAttackableTargetGoal.class));
        assertTrue(fearless.stillDoes(Activity.FIGHT));
    }

    @Test
    void whatKeepsAMobWorkingIsNeverLost() {
        Mind empty = without(Drive.values());
        List.of(FloatGoal.class, SitWhenOrderedToGoal.class, SwellGoal.class, MeleeAttackGoal.class, MoveToTargetSink.class)
                .forEach(action -> assertTrue(empty.stillDoes(action), action.toString()));
        assertTrue(empty.stillDoes(Activity.CORE));
        assertTrue(empty.stillDoes(Activity.IDLE));
    }

    @Test
    void attitudesChangeOnlyTheirOwnTerrain() {
        Mind fireproof = towards(Terrain.FIRE, Attitude.IGNORES);
        assertEquals(0.0F, fireproof.costOf(PathType.FIRE, -1.0F));
        assertEquals(0.0F, fireproof.costOf(PathType.FIRE_IN_NEIGHBOR, 16.0F));
        assertEquals(-1.0F, fireproof.costOf(PathType.LAVA, -1.0F));
        assertEquals(-1.0F, towards(Terrain.WATER, Attitude.REFUSES).costOf(PathType.WATER, 0.0F));
        assertEquals(16.0F, towards(Terrain.WALLS, Attitude.AVOIDS).costOf(PathType.BLOCKED, -1.0F));
    }

    @Test
    void doorsAreForgottenOpenedOrRefused() {
        assertTrue(towards(Terrain.DOORS, Attitude.IGNORES).forgotDoors());
        assertEquals(0.0F, towards(Terrain.DOORS, Attitude.IGNORES).costOf(PathType.DOOR_WOOD_CLOSED, -1.0F));
        assertTrue(towards(Terrain.DOORS, Attitude.OPENS).opensDoors());
        assertEquals(-1.0F, towards(Terrain.DOORS, Attitude.OPENS).costOf(PathType.DOOR_IRON_CLOSED, -1.0F));
        assertEquals(-1.0F, towards(Terrain.DOORS, Attitude.REFUSES).costOf(PathType.DOOR_OPEN, 0.0F));
        assertFalse(Mind.VANILLA.opensDoors() || Mind.VANILLA.forgotDoors());
    }

    @Test
    void everyPathTypeHasAtMostOneTerrain() {
        long all = Arrays.stream(Terrain.values()).mapToLong(terrain -> terrain.pathTypes().size()).sum();
        long different = Arrays.stream(Terrain.values()).flatMap(terrain -> terrain.pathTypes().stream()).distinct().count();
        assertEquals(different, all);
    }

    @Test
    void dropsNeverBecomeNegative() {
        assertEquals(VANILLA_DROP, Mind.VANILLA.deepestDrop(VANILLA_DROP));
        assertEquals(0, Mind.of(Set.of(), Map.of(), Map.of(), -5).deepestDrop(VANILLA_DROP));
        assertEquals(16, Mind.of(Set.of(), Map.of(), Map.of(), 13).deepestDrop(VANILLA_DROP));
    }
}
