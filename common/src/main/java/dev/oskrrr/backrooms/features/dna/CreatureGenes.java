package dev.oskrrr.backrooms.features.dna;

import com.google.common.base.Suppliers;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.DefaultAttributes;
import net.minecraft.world.level.storage.loot.LootTable;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.Stream;

record CreatureGenes(Species<EntityType<?>> species, Gene<EntityType<?>> voice, List<Voice> voices, Gene<EntityType<?>> drops, List<ResourceKey<LootTable>> lootTables) {
    static final BodyGene SIZE = BodyGene.scaled("creature.size", EntityType::getHeight, List.of(Attributes.SCALE));
    static final BodyGene SPEED = BodyGene.scaled(
            "creature.speed", type -> BodyGene.vanillaValue(type, Attributes.MOVEMENT_SPEED), List.of(Attributes.MOVEMENT_SPEED, Attributes.FLYING_SPEED));
    static final BodyGene HEALTH = BodyGene.proportional("creature.health", 1.0, 100.0, Attributes.MAX_HEALTH);
    static final BodyGene STRENGTH = BodyGene.proportional("creature.strength", 1.0, 20.0, Attributes.ATTACK_DAMAGE);
    static final BodyGene SIGHT = BodyGene.proportional("creature.sight", 8.0, 64.0, Attributes.FOLLOW_RANGE);
    static final BodyGene STEADINESS = BodyGene.added("creature.steadiness", 0.0, 1.0, Attributes.KNOCKBACK_RESISTANCE);
    static final BodyGene CLIMBING = BodyGene.invented("creature.climbing", 0.0, 2.5, Attributes.STEP_HEIGHT);
    static final List<BodyGene> BODY = List.of(SIZE, SPEED, HEALTH, STRENGTH, SIGHT, STEADINESS, CLIMBING);
    static final Gene<EntityType<?>> PITCH = Gene.<EntityType<?>>decimal("creature.pitch", -1.0, 1.0, _ -> 0.0).neverBorrowed();

    private static final Set<EntityType<?>> UNTOUCHED = Set.of(EntityType.PLAYER, EntityType.ENDER_DRAGON);
    private static final Supplier<CreatureGenes> VANILLA = Suppliers.memoize(CreatureGenes::readVanilla);

    static CreatureGenes vanilla() {
        return VANILLA.get();
    }

    private static CreatureGenes readVanilla() {
        TreeMap<String, EntityType<?>> creatures = BuiltInRegistries.ENTITY_TYPE.entrySet().stream()
                .filter(entry -> DefaultAttributes.hasSupplier(entry.getValue()) && !UNTOUCHED.contains(entry.getValue()))
                .collect(Collectors.toMap(entry -> entry.getKey().identifier().toString(), Map.Entry::getValue, (first, _) -> first, TreeMap::new));
        List<Voice> voices = creatures.values().stream().map(BuiltInRegistries.ENTITY_TYPE::getKey).map(Voice::of).flatMap(Optional::stream).toList();
        List<ResourceKey<LootTable>> lootTables = creatures.values().stream().map(EntityType::getDefaultLootTable).flatMap(Optional::stream).toList();
        Gene<EntityType<?>> voice = Gene.fromLibrary("creature.voice", voices.size(), _ -> Gene.AS_USUAL,
                type -> Voice.of(BuiltInRegistries.ENTITY_TYPE.getKey(type)).map(own -> Gene.valueOfPiece(voices.indexOf(own))).orElse(Gene.ABSENT));
        Gene<EntityType<?>> drops = Gene.fromLibrary(
                "creature.drops", lootTables.size(), type -> type.getDefaultLootTable().isPresent() ? Gene.AS_USUAL : Gene.ABSENT,
                type -> type.getDefaultLootTable().map(table -> Gene.valueOfPiece(lootTables.indexOf(table))).orElse(Gene.ABSENT));
        List<Gene<EntityType<?>>> genes = Stream.of(BODY.stream().map(BodyGene::gene), Stream.of(voice, PITCH, drops), MindGenes.ALL.stream(), ContactGenes.ALL.stream())
                .flatMap(Function.identity())
                .toList();
        return new CreatureGenes(new Species<>(genes, creatures, type -> List.of(type.getCategory().getName())), voice, voices, drops, lootTables);
    }
}
