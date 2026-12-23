package dev.oskrrr.backrooms.features.dna;

import dev.oskrrr.backrooms.features.behaviours.Behaviour;
import net.minecraft.world.entity.EntityType;

import java.util.Optional;

record Contact(Optional<Behaviour> hit, Optional<Behaviour> touch, Optional<Behaviour> use) {
    static final Contact VANILLA = new Contact(Optional.empty(), Optional.empty(), Optional.empty());

    static Contact of(EntityType<?> type, Dna<EntityType<?>> vanilla, Dna<EntityType<?>> dna) {
        return new Contact(
                ContactGenes.HIT.changed(type, vanilla, dna),
                ContactGenes.TOUCH.changed(type, vanilla, dna),
                ContactGenes.USE.changed(type, vanilla, dna));
    }
}
