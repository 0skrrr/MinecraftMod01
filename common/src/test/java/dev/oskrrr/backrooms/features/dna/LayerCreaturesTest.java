package dev.oskrrr.backrooms.features.dna;

import dev.oskrrr.backrooms.features.inventions.CreatureInvention;
import dev.oskrrr.backrooms.features.minds.Attitude;
import dev.oskrrr.backrooms.features.minds.Drive;
import dev.oskrrr.backrooms.features.minds.Mind;
import dev.oskrrr.backrooms.features.minds.Terrain;
import dev.oskrrr.backrooms.features.minds.Urge;
import dev.oskrrr.backrooms.shared.game.VanillaCreatures;
import net.minecraft.SharedConstants;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.Bootstrap;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.DefaultAttributes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.loot.LootTable;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LayerCreaturesTest {
    private static final double EXACT = 1.0E-6;
    private static final double ALWAYS = 1.0;
    private static final float PITCH = 1.0F;

    @BeforeAll
    static void startMinecraft() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    private static double cowHeight() {
        return VanillaCreatures.COW.getHeight();
    }

    private static CreatureRules with(EntityType<?> type, Gene<EntityType<?>> gene, double value) {
        CreatureGenes genes = CreatureGenes.vanilla();
        Species<EntityType<?>> species = genes.species();
        double[] values = species.vanilla().clone();
        values[species.slot(species.indexOf(type), species.indexOf(gene))] = value;
        return LayerCreatures.of(genes, 1, new Dna<>(species, values), Map.of()).rulesOf(type);
    }

    private static Map<EntityType<?>, CreatureRules> mutated(int layer, double chance) {
        CreatureGenes genes = CreatureGenes.vanilla();
        return LayerCreatures.of(genes, layer, new MutationEngine<>(genes.species(), 7L, chance).dnaOf(Version.ordinary(layer)), Map.of()).rules();
    }

    private static double valueWith(CreatureRules rules, EntityType<? extends LivingEntity> type, Holder<Attribute> attribute) {
        AttributeMap attributes = new AttributeMap(DefaultAttributes.getSupplier(type));
        attributes.addTransientAttributeModifiers(rules.body());
        return attributes.getValue(attribute);
    }

    private static int voiceOf(EntityType<?> type) {
        Voice voice = Voice.of(BuiltInRegistries.ENTITY_TYPE.getKey(type)).orElseThrow();
        return Gene.NOTHING + 1 + CreatureGenes.vanilla().voices().indexOf(voice);
    }

    private static Optional<Utterance> say(CreatureRules rules, SoundEvent sound) {
        return rules.say(new Utterance(sound, PITCH));
    }

    @Test
    void untouchedCreaturesFollowTheGame() {
        CreatureGenes genes = CreatureGenes.vanilla();
        LayerCreatures.of(genes, 1, new Dna<>(genes.species(), genes.species().vanilla()), Map.of()).rules()
                .forEach((type, rules) -> assertEquals(CreatureRules.VANILLA, rules, type.toString()));
    }

    @Test
    void playersAndTheDragonNeverMutate() {
        Map<EntityType<?>, CreatureRules> rules = mutated(1, ALWAYS);
        assertFalse(rules.containsKey(VanillaCreatures.PLAYER));
        assertFalse(rules.containsKey(VanillaCreatures.ENDER_DRAGON));
        assertTrue(rules.containsKey(VanillaCreatures.COW));
    }

    @Test
    void sizeAndSpeedDoubleOrHalve() {
        assertEquals(2.0, valueWith(with(VanillaCreatures.COW, CreatureGenes.SIZE.gene(), cowHeight() * 2.0), VanillaCreatures.COW, Attributes.SCALE), EXACT);
        assertEquals(0.5, valueWith(with(VanillaCreatures.COW, CreatureGenes.SIZE.gene(), cowHeight() / 9.0), VanillaCreatures.COW, Attributes.SCALE), EXACT);
        assertEquals(2.0, with(VanillaCreatures.COW, CreatureGenes.SIZE.gene(), cowHeight() * 3.0).size(), EXACT);
        assertEquals(1.0, CreatureRules.VANILLA.size(), EXACT);
        CreatureRules fastBee = with(VanillaCreatures.BEE, CreatureGenes.SPEED.gene(), 0.6);
        assertEquals(0.6, valueWith(fastBee, VanillaCreatures.BEE, Attributes.MOVEMENT_SPEED), EXACT);
        assertEquals(1.2, valueWith(fastBee, VanillaCreatures.BEE, Attributes.FLYING_SPEED), EXACT);
    }

    private static double takenOver(Gene<EntityType<?>> gene, EntityType<?> lost, EntityType<?> mostAlike) {
        Species<EntityType<?>> species = CreatureGenes.vanilla().species();
        int slot = species.slot(species.indexOf(lost), species.indexOf(gene));
        int source = species.slot(species.indexOf(mostAlike), species.indexOf(gene));
        return species.takenOverBy(slot, species.understood(source, species.vanilla()[source]));
    }

    @Test
    void creaturesAreMistakenForEachOther() {
        CreatureGenes genes = CreatureGenes.vanilla();
        assertEquals(voiceOf(VanillaCreatures.SHEEP), takenOver(genes.voice(), VanillaCreatures.COW, VanillaCreatures.SHEEP));
        Gene<EntityType<?>> hunt = MindGenes.DRIVES.get(Drive.HUNT);
        assertEquals(Gene.NOTHING, takenOver(hunt, VanillaCreatures.ZOMBIE, VanillaCreatures.COW));
        assertEquals(Gene.valueOfPiece(Urge.HUNT_PLAYERS.ordinal()), takenOver(hunt, VanillaCreatures.COW, VanillaCreatures.ZOMBIE));
        assertEquals(Gene.AS_USUAL, takenOver(hunt, VanillaCreatures.COW, VanillaCreatures.SHEEP));
        Gene<EntityType<?>> use = ContactGenes.USE.action();
        assertEquals(Gene.AS_USUAL, takenOver(use, VanillaCreatures.COW, VanillaCreatures.MOOSHROOM));
        assertEquals(Gene.NOTHING, takenOver(use, VanillaCreatures.COW, VanillaCreatures.ZOMBIE));
    }

    @Test
    void numbersBecomeWhatTheGeneSays() {
        assertEquals(35.0, valueWith(with(VanillaCreatures.CHICKEN, CreatureGenes.HEALTH.gene(), 35.0), VanillaCreatures.CHICKEN, Attributes.MAX_HEALTH), EXACT);
        assertEquals(12.0, valueWith(with(VanillaCreatures.ZOMBIE, CreatureGenes.STRENGTH.gene(), 12.0), VanillaCreatures.ZOMBIE, Attributes.ATTACK_DAMAGE), EXACT);
        assertEquals(0.6, valueWith(with(VanillaCreatures.COW, CreatureGenes.STEADINESS.gene(), 0.6), VanillaCreatures.COW, Attributes.KNOCKBACK_RESISTANCE), EXACT);
    }

    @Test
    void numbersOutsideTheLimitsAreNeverShared() {
        Species<EntityType<?>> species = CreatureGenes.vanilla().species();
        double wardenHealth = species.vanilla()[species.slot(species.indexOf(VanillaCreatures.WARDEN), species.indexOf(CreatureGenes.HEALTH.gene()))];
        assertTrue(Double.isNaN(wardenHealth));
        assertEquals(500.0, valueWith(mutated(1, ALWAYS).get(VanillaCreatures.WARDEN), VanillaCreatures.WARDEN, Attributes.MAX_HEALTH), EXACT);
    }

    @Test
    void everyMutatedBodyStaysAlive() {
        mutated(3, ALWAYS).forEach((type, rules) -> {
            @SuppressWarnings("unchecked")
            EntityType<? extends LivingEntity> creature = (EntityType<? extends LivingEntity>) type;
            double size = valueWith(rules, creature, Attributes.SCALE);
            assertTrue(size >= 0.48 && size <= 2.05, type + " has size " + size);
            assertTrue(valueWith(rules, creature, Attributes.MAX_HEALTH) >= 1.0, type.toString());
            assertTrue(valueWith(rules, creature, Attributes.MOVEMENT_SPEED) > 0.0, type.toString());
        });
    }

    @Test
    void borrowedVoiceKeepsTheKindOfSound() {
        CreatureRules cow = with(VanillaCreatures.COW, CreatureGenes.vanilla().voice(), voiceOf(VanillaCreatures.ZOMBIE));
        assertEquals(Optional.of(new Utterance(SoundEvents.ZOMBIE_AMBIENT, PITCH)), say(cow, SoundEvents.SHEEP_AMBIENT));
        assertEquals(Optional.of(new Utterance(SoundEvents.ZOMBIE_HURT, PITCH)), say(cow, SoundEvents.SLIME_HURT_SMALL));
        assertEquals(Optional.of(new Utterance(SoundEvents.ZOMBIE_DEATH, PITCH)), say(cow, SoundEvents.TURTLE_DEATH_BABY));
    }

    @Test
    void lostVoiceIsSilentButWarningsStay() {
        CreatureRules creeper = with(VanillaCreatures.CREEPER, CreatureGenes.vanilla().voice(), Gene.NOTHING);
        assertEquals(Optional.empty(), say(creeper, SoundEvents.ZOMBIE_HURT));
        assertEquals(Optional.of(new Utterance(SoundEvents.CREEPER_PRIMED, PITCH)), say(creeper, SoundEvents.CREEPER_PRIMED));
        assertEquals(Optional.of(new Utterance(SoundEvents.SHEEP_STEP, PITCH)), say(creeper, SoundEvents.SHEEP_STEP));
    }

    @Test
    void pitchChangesOnlyTheVoice() {
        CreatureRules sheep = with(VanillaCreatures.SHEEP, CreatureGenes.PITCH, -1.0);
        assertEquals(Optional.of(new Utterance(SoundEvents.SHEEP_AMBIENT, 0.5F)), say(sheep, SoundEvents.SHEEP_AMBIENT));
        assertEquals(Optional.of(new Utterance(SoundEvents.SHEEP_STEP, PITCH)), say(sheep, SoundEvents.SHEEP_STEP));
    }

    @Test
    void footstepsAreKeptLostOrBorrowed() {
        CreatureGenes genes = CreatureGenes.vanilla();
        double spider = genes.footsteps().valueOf(SoundEvents.SPIDER_STEP);
        assertEquals(Optional.of(SoundEvents.SPIDER_STEP), with(VanillaCreatures.COW, genes.steps(), spider).footsteps().piece());
        assertTrue(with(VanillaCreatures.COW, genes.steps(), Gene.NOTHING).footsteps().isNothing());
        assertEquals(spider, takenOver(genes.steps(), VanillaCreatures.VILLAGER, VanillaCreatures.SPIDER));
        assertEquals(Gene.AS_USUAL, takenOver(genes.steps(), VanillaCreatures.VILLAGER, VanillaCreatures.PILLAGER));
        assertTrue(Double.isNaN(takenOver(genes.steps(), VanillaCreatures.COW, VanillaCreatures.VILLAGER)));
    }

    @Test
    void silenceIsShorterOrLonger() {
        assertEquals(4.0, with(VanillaCreatures.COW, CreatureGenes.SILENCE, 2.0).silence());
        assertEquals(0.25, with(VanillaCreatures.COW, CreatureGenes.SILENCE, -2.0).silence());
    }

    @Test
    void dropsAreKeptLostOrBorrowed() {
        Optional<ResourceKey<LootTable>> own = VanillaCreatures.COW.getDefaultLootTable();
        Gene<EntityType<?>> drops = CreatureGenes.vanilla().drops();
        List<ResourceKey<LootTable>> tables = CreatureGenes.vanilla().lootTables();
        assertEquals(own, CreatureRules.VANILLA.lootTable(own));
        assertEquals(Optional.empty(), with(VanillaCreatures.COW, drops, Gene.NOTHING).lootTable(own));
        assertEquals(Optional.of(tables.getLast()), with(VanillaCreatures.COW, drops, Gene.NOTHING + tables.size()).lootTable(own));
    }

    @Test
    void drivesAreKeptLostOrReplaced() {
        Gene<EntityType<?>> fear = MindGenes.DRIVES.get(Drive.FEAR);
        assertEquals(Mind.VANILLA, with(VanillaCreatures.COW, fear, Gene.AS_USUAL).mind());
        assertEquals(Mind.of(Set.of(Drive.FEAR), Map.of(), Map.of(), 0), with(VanillaCreatures.COW, fear, Gene.NOTHING).mind());
        assertEquals(
                Mind.of(Set.of(Drive.FEAR), Map.of(Drive.FEAR, Urge.HUNT_PLAYERS), Map.of(), 0),
                with(VanillaCreatures.COW, fear, Gene.NOTHING + 1 + Urge.HUNT_PLAYERS.ordinal()).mind());
    }

    @Test
    void lostAttitudeMeansNoCaution() {
        Gene<EntityType<?>> lava = MindGenes.TERRAINS.get(Terrain.LAVA);
        assertEquals(Map.of(Terrain.LAVA, Attitude.IGNORES), with(VanillaCreatures.COW, lava, Gene.NOTHING).mind().attitudes());
        assertEquals(Map.of(Terrain.LAVA, Attitude.REFUSES), with(VanillaCreatures.STRIDER, lava, Gene.NOTHING + 2).mind().attitudes());
    }

    @Test
    void climbingChangesTheStep() {
        assertEquals(2.0, valueWith(with(VanillaCreatures.COW, CreatureGenes.CLIMBING.gene(), 2.0), VanillaCreatures.COW, Attributes.STEP_HEIGHT), EXACT);
    }

    @Test
    void everyUrgeAndAttitudeIsReachable() {
        Set<Object> found = new HashSet<>();
        IntStream.rangeClosed(1, 40).mapToObj(layer -> mutated(layer, ALWAYS)).flatMap(rules -> rules.values().stream()).forEach(rules -> {
            found.addAll(rules.mind().urges().values());
            found.addAll(rules.mind().attitudes().values());
        });
        assertEquals(Urge.values().length + Attitude.values().length, found.size());
    }

    private static long changedGenesIn(int layer) {
        Species<EntityType<?>> species = CreatureGenes.vanilla().species();
        Dna<EntityType<?>> vanilla = new Dna<>(species, species.vanilla());
        Dna<EntityType<?>> dna = new MutationEngine<>(species, 7L, MutationEngine.DEFAULT_MUTATION_CHANCE).dnaOf(Version.ordinary(layer));
        return species.things().stream()
                .flatMap(type -> species.genes().stream().filter(gene -> Double.compare(vanilla.valueOf(type, gene), dna.valueOf(type, gene)) != 0))
                .count();
    }

    @Test
    void deeperLayersChangeMoreGenes() {
        long shallow = changedGenesIn(1);
        long deep = changedGenesIn(100);
        assertTrue(shallow > 0 && shallow < deep / 10, shallow + " in layer 1, " + deep + " in layer 100");
    }

    @Test
    void inventedCreaturesTakeTheirTraitsFromTheirAncestors() {
        CreatureRules rules = invented(VanillaCreatures.IRON_GOLEM, VanillaCreatures.COW);
        assertEquals(100.0, valueWith(rules, VanillaCreatures.PIG, Attributes.MAX_HEALTH), EXACT);
        assertEquals(1.0, valueWith(rules, VanillaCreatures.PIG, Attributes.KNOCKBACK_RESISTANCE), EXACT);
        assertEquals(VanillaCreatures.COW.getDefaultLootTable(), rules.lootTable(Optional.empty()));
        assertEquals(new Utterance(SoundEvents.ZOMBIE_HURT, 2.0F), say(rules, SoundEvents.GENERIC_HURT).orElseThrow());
        assertEquals(Map.of(Drive.HUNT, Urge.HOP), rules.mind().urges());
    }

    @Test
    void inventedCreaturesAreNeverTooStrong() {
        CreatureRules rules = invented(VanillaCreatures.WARDEN, VanillaCreatures.COW);
        assertEquals(100.0, valueWith(rules, VanillaCreatures.PIG, Attributes.MAX_HEALTH), EXACT);
        assertEquals(0.3, valueWith(invented(VanillaCreatures.COD, VanillaCreatures.COW), VanillaCreatures.PIG, Attributes.MOVEMENT_SPEED), EXACT);
    }

    @Test
    void inventedCreaturesAreAsLargeAsTheirBodyInThatLayer() {
        CreatureGenes genes = CreatureGenes.vanilla();
        Dna<EntityType<?>> deep = new MutationEngine<>(genes.species(), 7L, 0.01).dnaOf(Version.ordinary(300));
        List<EntityType<?>> bodies = List.of(VanillaCreatures.CHICKEN, VanillaCreatures.COW, VanillaCreatures.ZOMBIE);
        LayerCreatures usual = LayerCreatures.of(genes, 300, deep, Map.of());
        assertTrue(bodies.stream().anyMatch(body -> usual.rulesOf(body).size() != 1.0));
        for (EntityType<?> body : bodies) {
            LayerCreatures creatures = LayerCreatures.of(genes, 300, deep, Map.of(VanillaCreatures.PIG, invention(body, VanillaCreatures.COW, VanillaCreatures.COW)));
            assertEquals(creatures.rulesOf(body).size(), creatures.rulesOf(VanillaCreatures.PIG).size(), EXACT);
        }
    }

    private static CreatureInvention invention(EntityType<?> body, EntityType<?> donor, EntityType<?> drops) {
        return new CreatureInvention(
                body, Blocks.CACTUS, donor, VanillaCreatures.ZOMBIE, 2.0, drops, Map.of(Drive.HUNT, Urge.HOP),
                Optional.empty(), Optional.empty(), Optional.empty());
    }

    private static CreatureRules invented(EntityType<?> donor, EntityType<?> drops) {
        CreatureGenes genes = CreatureGenes.vanilla();
        Dna<EntityType<?>> vanilla = new Dna<>(genes.species(), genes.species().vanilla());
        return LayerCreatures.of(genes, 1, vanilla, Map.of(VanillaCreatures.PIG, invention(VanillaCreatures.CHICKEN, donor, drops))).rulesOf(VanillaCreatures.PIG);
    }
}
