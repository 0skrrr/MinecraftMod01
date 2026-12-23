package dev.oskrrr.backrooms.features.dna;

import dev.oskrrr.backrooms.features.behaviours.BehaviourLibrary;
import dev.oskrrr.backrooms.features.behaviours.VanillaBehaviours;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;

import java.util.List;
import java.util.Optional;

final class ContactGenes {
    static final ActionGenes<EntityType<?>> HIT = ActionGenes.of(
            "creature.hit", BehaviourLibrary.actionsOfAHit(), VanillaBehaviours::ofHit, ContactGenes::idOf);
    static final ActionGenes<EntityType<?>> TOUCH = ActionGenes.of(
            "creature.touch", BehaviourLibrary.actionsOfContact(), _ -> Optional.empty(), ContactGenes::idOf);
    static final ActionGenes<EntityType<?>> USE = ActionGenes.of(
            "creature.use", BehaviourLibrary.actionsOfUsingACreature(), _ -> Optional.empty(), ContactGenes::idOf);
    static final List<Gene<EntityType<?>>> ALL = List.of(
            HIT.action(), HIT.strength(), TOUCH.action(), TOUCH.strength(), USE.action(), USE.strength());

    private ContactGenes() {
    }

    private static String idOf(EntityType<?> type) {
        return BuiltInRegistries.ENTITY_TYPE.getKey(type).toString();
    }
}
