package dev.oskrrr.backrooms.features.dna;

import dev.oskrrr.backrooms.features.behaviours.Action;
import dev.oskrrr.backrooms.features.behaviours.Behaviour;
import dev.oskrrr.backrooms.features.behaviours.BehaviourLibrary;
import dev.oskrrr.backrooms.shared.game.VanillaCreatures;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.entity.EntityType;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ContactTest {
    private static final double ALWAYS = 1.0;
    private static final double STRONG = 0.9;

    @BeforeAll
    static void startMinecraft() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    private static Contact with(EntityType<?> type, Gene<EntityType<?>> gene, double value) {
        CreatureGenes genes = CreatureGenes.vanilla();
        Species<EntityType<?>> species = genes.species();
        double[] values = species.vanilla().clone();
        values[species.slot(species.indexOf(type), species.indexOf(gene))] = value;
        return LayerCreatures.of(genes, 1, new Dna<>(species, values), Map.of()).rulesOf(type).contact();
    }

    private static Collection<CreatureRules> mutated(int layer, double chance) {
        CreatureGenes genes = CreatureGenes.vanilla();
        return LayerCreatures.of(genes, layer, new MutationEngine<>(genes.species(), 7L, chance).dnaOf(Version.ordinary(layer)), Map.of()).rules().values();
    }

    private static double valueOf(List<Action> library, Action action) {
        return Gene.NOTHING + 1 + library.indexOf(action);
    }

    private static Set<Action> found(Function<Contact, Optional<Behaviour>> part) {
        return IntStream.rangeClosed(1, 40).boxed()
                .flatMap(layer -> mutated(layer, ALWAYS).stream())
                .flatMap(rules -> part.apply(rules.contact()).stream())
                .map(Behaviour::action)
                .collect(Collectors.toSet());
    }

    private static Set<Action> withNothing(List<Action> library) {
        return Stream.concat(library.stream(), Stream.of(Action.NOTHING)).collect(Collectors.toSet());
    }

    @Test
    void creaturesGetActionsTheyNeverHad() {
        Contact cow = with(VanillaCreatures.COW, ContactGenes.TOUCH.action(), valueOf(BehaviourLibrary.actionsOfContact(), Action.TELEPORT));
        assertEquals(Action.TELEPORT, cow.touch().orElseThrow().action());
        assertTrue(cow.hit().isEmpty());
        Contact zombie = with(VanillaCreatures.ZOMBIE, ContactGenes.HIT.action(), valueOf(BehaviourLibrary.actionsOfAHit(), Action.DISARM));
        assertEquals(Action.DISARM, zombie.hit().orElseThrow().action());
        assertTrue(zombie.touch().isEmpty());
        Contact creeper = with(VanillaCreatures.CREEPER, ContactGenes.USE.action(), valueOf(BehaviourLibrary.actionsOfUsingACreature(), Action.GIVE_MILK));
        assertEquals(Action.GIVE_MILK, creeper.use().orElseThrow().action());
        assertTrue(creeper.hit().isEmpty());
    }

    @Test
    void usingACreatureCanBeLost() {
        assertEquals(Action.NOTHING, with(VanillaCreatures.COW, ContactGenes.USE.action(), Gene.NOTHING).use().orElseThrow().action());
    }

    @Test
    void poisonCanBeLostOrTuned() {
        assertEquals(Action.NOTHING, with(VanillaCreatures.CAVE_SPIDER, ContactGenes.HIT.action(), Gene.NOTHING).hit().orElseThrow().action());
        assertEquals(
                Optional.of(new Behaviour(Action.POISON, STRONG)),
                with(VanillaCreatures.CAVE_SPIDER, ContactGenes.HIT.strength(), STRONG).hit());
    }

    @Test
    void strengthSleepsWithoutAnAction() {
        assertEquals(Contact.VANILLA, with(VanillaCreatures.COW, ContactGenes.HIT.strength(), STRONG));
        assertEquals(Contact.VANILLA, with(VanillaCreatures.SLIME, ContactGenes.TOUCH.strength(), STRONG));
        assertEquals(Contact.VANILLA, with(VanillaCreatures.VILLAGER, ContactGenes.USE.strength(), STRONG));
    }

    @Test
    void everyActionIsReachable() {
        assertEquals(withNothing(BehaviourLibrary.actionsOfAHit()), found(Contact::hit));
        assertEquals(withNothing(BehaviourLibrary.actionsOfContact()), found(Contact::touch));
        assertEquals(withNothing(BehaviourLibrary.actionsOfUsingACreature()), found(Contact::use));
    }

    @Test
    void onlyUsingACreatureOpensMenus() {
        Set<Action> actions = new HashSet<>(BehaviourLibrary.actionsOfAHit());
        actions.addAll(BehaviourLibrary.actionsOfContact());
        assertFalse(actions.contains(Action.CRUMBLE));
        assertFalse(BehaviourLibrary.actionsOfUsingACreature().contains(Action.CRUMBLE));
        assertTrue(BehaviourLibrary.actionsOfUsingACreature().contains(Action.OPEN_ANVIL));
        assertTrue(actions.stream().noneMatch(action -> action.name().startsWith("OPEN_")));
    }

    @Test
    void hitsNeverHurtAgain() {
        assertFalse(BehaviourLibrary.actionsOfAHit().contains(Action.HURT));
    }
}
