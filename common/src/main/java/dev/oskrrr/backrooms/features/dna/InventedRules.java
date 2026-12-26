package dev.oskrrr.backrooms.features.dna;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import dev.oskrrr.backrooms.Constants;
import dev.oskrrr.backrooms.features.inventions.CreatureInvention;
import dev.oskrrr.backrooms.features.minds.Mind;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.DefaultAttributes;

import java.util.List;
import java.util.Map;
import java.util.Set;

final class InventedRules {
    private static final Identifier MODIFIER = Constants.id("invented");
    private static final double USUAL_SILENCE = 1.0;
    private static final List<Measure> MEASURES = List.of(
            new Measure(Attributes.MOVEMENT_SPEED, 0.1, 0.3),
            new Measure(Attributes.MAX_HEALTH, 1.0, 100.0),
            new Measure(Attributes.ATTACK_DAMAGE, 1.0, 20.0),
            new Measure(Attributes.FOLLOW_RANGE, 8.0, 64.0),
            new Measure(Attributes.KNOCKBACK_RESISTANCE, 0.0, 1.0),
            new Measure(Attributes.STEP_HEIGHT, 0.0, 2.5));

    private InventedRules() {
    }

    static CreatureRules of(EntityType<?> slot, CreatureInvention invention, LayerCreatures known) {
        return new CreatureRules(
                bodyLike(invention, slot, known),
                new Replacement<>(false, Voice.of(invention.voice())),
                invention.pitch(),
                Replacement.asUsual(),
                USUAL_SILENCE,
                new Replacement<>(false, known.rulesOf(invention.drops()).lootTable(invention.drops().getDefaultLootTable())),
                Mind.of(Set.of(), invention.urges(), Map.of(), 0),
                new Contact(invention.hit(), invention.touch(), invention.use()));
    }

    private static Multimap<Holder<Attribute>, AttributeModifier> bodyLike(CreatureInvention invention, EntityType<?> slot, LayerCreatures known) {
        EntityType<?> donor = invention.donor();
        AttributeMap wanted = attributesOf(donor);
        wanted.addTransientAttributeModifiers(known.rulesOf(donor).body());
        AttributeMap usual = attributesOf(slot);
        ImmutableMultimap.Builder<Holder<Attribute>, AttributeModifier> body = ImmutableMultimap.builder();
        MEASURES.stream()
                .filter(measure -> wanted.hasAttribute(measure.attribute()) && usual.hasAttribute(measure.attribute()))
                .forEach(measure -> body.put(measure.attribute(), measure.changeFrom(usual, wanted)));
        double size = known.rulesOf(invention.body()).size();
        body.put(Attributes.SCALE, new AttributeModifier(MODIFIER, size - CreatureRules.USUAL_SIZE, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        return body.build();
    }

    @SuppressWarnings("unchecked")
    private static AttributeMap attributesOf(EntityType<?> type) {
        return new AttributeMap(DefaultAttributes.getSupplier((EntityType<? extends LivingEntity>) type));
    }

    private record Measure(Holder<Attribute> attribute, double min, double max) {
        private AttributeModifier changeFrom(AttributeMap usual, AttributeMap wanted) {
            double value = Math.clamp(wanted.getValue(attribute), min, max);
            return new AttributeModifier(MODIFIER, value - usual.getValue(attribute), AttributeModifier.Operation.ADD_VALUE);
        }
    }
}
