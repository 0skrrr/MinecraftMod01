package dev.oskrrr.backrooms.features.inventions;

import com.google.common.collect.Maps;
import dev.oskrrr.backrooms.features.behaviours.Behaviour;
import dev.oskrrr.backrooms.features.behaviours.BehaviourLibrary;
import dev.oskrrr.backrooms.features.dna.Idea;
import dev.oskrrr.backrooms.features.dna.Trait;
import dev.oskrrr.backrooms.features.minds.Drive;
import dev.oskrrr.backrooms.features.minds.Urge;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Block;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public record CreatureInvention(
        EntityType<?> body,
        Block colours,
        EntityType<?> donor,
        EntityType<?> voice,
        double pitch,
        EntityType<?> drops,
        Map<Drive, Urge> urges,
        Optional<Behaviour> hit,
        Optional<Behaviour> touch,
        Optional<Behaviour> use
) {
    private static final Map<Drive, Trait> DRIVES = Map.of(
            Drive.FEAR, Trait.FIRST_URGE, Drive.HUNT, Trait.SECOND_URGE, Drive.COMPANY, Trait.THIRD_URGE);
    private static final List<Urge> URGES = List.of(Urge.values());

    static CreatureInvention from(Idea idea) {
        return new CreatureInvention(
                idea.pick(Trait.SHAPE, Ancestors.bodies()),
                idea.pick(Trait.COLOURS, Ancestors.colours()),
                idea.pick(Trait.DONOR, Ancestors.creatures()),
                idea.pick(Trait.VOICE, Ancestors.voices()),
                Math.pow(2.0, 2.0 * idea.strengthOf(Trait.PITCH) - 1.0),
                idea.pick(Trait.DROPS, Ancestors.creatures()),
                Maps.immutableEnumMap(Maps.transformValues(DRIVES, trait -> idea.pick(trait, URGES))),
                idea.behaviour(Trait.HIT, Trait.HIT_STRENGTH, BehaviourLibrary.actionsOfAHit()),
                idea.behaviour(Trait.TOUCH, Trait.TOUCH_STRENGTH, BehaviourLibrary.actionsOfContact()),
                idea.behaviour(Trait.USE, Trait.USE_STRENGTH, BehaviourLibrary.actionsOfUsingACreature()));
    }

    public Component name() {
        return Component.translatable(Invention.NAME, colours.getName(), body.getDescription());
    }
}
