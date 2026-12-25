package dev.oskrrr.backrooms.features.behaviours;

import dev.oskrrr.backrooms.shared.game.ByName;
import net.minecraft.SharedConstants;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BehaviourTest {
    private static final double EXACT = 1.0E-9;

    @BeforeAll
    static void startMinecraft() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    private static Behaviour vanilla(Block block, Trigger trigger) {
        return VanillaBehaviours.of(block, trigger).orElseThrow();
    }

    @Test
    void vanillaSettingsAreKept() {
        assertEquals(1.0, vanilla(Blocks.MAGMA_BLOCK, Trigger.STEP).setting(), EXACT);
        assertEquals(0.4, vanilla(Blocks.SLIME_BLOCK, Trigger.STEP).setting(), EXACT);
        assertEquals(0.66, vanilla(ByName.block("red_bed"), Trigger.LAND).setting(), EXACT);
        assertEquals(2.0, vanilla(Blocks.WITHER_ROSE, Trigger.TOUCH).setting(), EXACT);
    }

    @Test
    void vanillaSettingsFitTheLibrary() {
        for (Trigger trigger : Trigger.values()) {
            for (Block block : List.of(Blocks.MAGMA_BLOCK, Blocks.SLIME_BLOCK, Blocks.HAY_BLOCK, Blocks.HONEY_BLOCK, ByName.block("red_bed"), Blocks.CACTUS, Blocks.COBWEB, Blocks.WITHER_ROSE, Blocks.ENDER_CHEST)) {
                VanillaBehaviours.of(block, trigger).ifPresent(behaviour -> {
                    assertTrue(BehaviourLibrary.actionsFor(trigger).contains(behaviour.action()));
                    assertTrue(behaviour.strength() >= 0.0 && behaviour.strength() <= 1.0);
                });
            }
        }
    }

    @Test
    void librariesHaveNoDoubles() {
        for (Trigger trigger : Trigger.values()) {
            List<Action> actions = BehaviourLibrary.actionsFor(trigger);
            assertEquals(actions.size(), new HashSet<>(actions).size());
            assertFalse(actions.contains(Action.NOTHING));
        }
    }

    @Test
    void vanillaHitsFitTheLibrary() {
        for (EntityType<?> creature : BuiltInRegistries.ENTITY_TYPE) {
            VanillaBehaviours.ofHit(creature).ifPresent(behaviour -> {
                assertTrue(BehaviourLibrary.actionsOfAHit().contains(behaviour.action()));
                assertTrue(behaviour.strength() >= 0.0 && behaviour.strength() <= 1.0);
            });
        }
    }

    @Test
    void creatureLibrariesHaveNoDoubles() {
        for (List<Action> actions : List.of(
                BehaviourLibrary.actionsOfAHit(), BehaviourLibrary.actionsOfContact(), BehaviourLibrary.actionsOfUsingACreature())) {
            assertEquals(actions.size(), new HashSet<>(actions).size());
            assertFalse(actions.contains(Action.NOTHING));
        }
    }

    @Test
    void onlySomeBehavioursSoftenAFall() {
        assertEquals(1.0F, Behaviour.of(Action.NOTHING).fallDamageFactor());
        assertEquals(0.0F, vanilla(Blocks.SLIME_BLOCK, Trigger.LAND).fallDamageFactor());
        assertEquals(0.2F, vanilla(Blocks.HAY_BLOCK, Trigger.LAND).fallDamageFactor());
        assertEquals(1.0F, new Behaviour(Action.HURT, 1.0).fallDamageFactor());
    }

    @Test
    void smallHopsAreNotNoticed() {
        Behaviour behaviour = new Behaviour(Action.TELEPORT, 0.5);
        assertFalse(behaviour.isNoticedAfter(0.5));
        assertTrue(behaviour.isNoticedAfter(1.2));
    }
}
