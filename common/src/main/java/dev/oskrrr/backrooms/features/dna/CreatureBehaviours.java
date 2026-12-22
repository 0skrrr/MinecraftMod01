package dev.oskrrr.backrooms.features.dna;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.storage.loot.LootTable;

import java.util.Optional;

public final class CreatureBehaviours {
    private CreatureBehaviours() {
    }

    public static void shapeNewborn(LivingEntity creature) {
        CreatureRules rules = LayerCreatures.rulesOf(creature);
        if (!rules.body().isEmpty()) {
            rules.shapeBody(creature);
        }
    }

    public static Optional<Utterance> say(Entity entity, Utterance vanilla) {
        return LayerCreatures.rulesOf(entity).say(vanilla);
    }

    public static Optional<ResourceKey<LootTable>> lootTable(LivingEntity creature, Optional<ResourceKey<LootTable>> vanilla) {
        boolean isCustom = !vanilla.equals(creature.getType().getDefaultLootTable());
        return isCustom ? vanilla : LayerCreatures.rulesOf(creature).lootTable(vanilla);
    }
}
