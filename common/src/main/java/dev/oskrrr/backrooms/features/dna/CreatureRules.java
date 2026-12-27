package dev.oskrrr.backrooms.features.dna;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import dev.oskrrr.backrooms.features.minds.Mind;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.storage.loot.LootTable;

import java.util.Optional;

record CreatureRules(
        Multimap<Holder<Attribute>, AttributeModifier> body,
        Replacement<Voice> voice,
        double pitch,
        Replacement<SoundEvent> footsteps,
        double silence,
        Replacement<ResourceKey<LootTable>> drops,
        Mind mind,
        Contact contact
) {
    static final double USUAL_SIZE = 1.0;
    static final CreatureRules VANILLA = new CreatureRules(
            ImmutableMultimap.of(), Replacement.asUsual(), 1.0, Replacement.asUsual(), 1.0, Replacement.asUsual(), Mind.VANILLA, Contact.VANILLA);

    static CreatureRules of(EntityType<?> type, CreatureGenes genes, SizeRange sizes, Dna<EntityType<?>> vanilla, Dna<EntityType<?>> dna) {
        return new CreatureRules(
                bodyOf(type, sizes, vanilla, dna),
                Replacement.of(type, genes.voice(), genes.voices(), dna),
                Math.pow(2.0, dna.valueOf(type, CreatureGenes.PITCH)),
                Replacement.of(type, genes.steps(), genes.footsteps().sounds(), dna),
                Math.pow(2.0, dna.valueOf(type, CreatureGenes.SILENCE)),
                Replacement.of(type, genes.drops(), genes.lootTables(), dna),
                MindGenes.mindOf(type, dna),
                Contact.of(type, vanilla, dna));
    }

    private static Multimap<Holder<Attribute>, AttributeModifier> bodyOf(EntityType<?> type, SizeRange sizes, Dna<EntityType<?>> vanilla, Dna<EntityType<?>> dna) {
        ImmutableMultimap.Builder<Holder<Attribute>, AttributeModifier> body = ImmutableMultimap.builder();
        for (BodyGene gene : CreatureGenes.BODY) {
            gene.modifier(type, vanilla, dna).map(modifier -> gene == CreatureGenes.SIZE ? sizes.limited(modifier) : modifier).ifPresent(modifier -> gene.attributes().forEach(attribute -> body.put(attribute, modifier)));
        }
        return body.build();
    }

    double size() {
        return USUAL_SIZE + body.get(Attributes.SCALE).stream().mapToDouble(AttributeModifier::amount).sum();
    }

    void shapeBody(LivingEntity creature) {
        creature.getAttributes().addTransientAttributeModifiers(body);
        CreatureGrowth.start(creature, size());
        creature.setHealth(creature.getMaxHealth());
    }

    void releaseBody(LivingEntity creature) {
        creature.getAttributes().removeAttributeModifiers(body);
        CreatureGrowth.forget(creature);
    }

    Optional<Utterance> say(Utterance vanilla) {
        boolean hasOwnVoice = voice.isAsUsual() && pitch == 1.0;
        Optional<Cry> cry = hasOwnVoice ? Optional.empty() : Cry.of(vanilla.sound());
        if (cry.isEmpty()) {
            return Optional.of(vanilla);
        }
        if (voice.isNothing()) {
            return Optional.empty();
        }
        SoundEvent sound = voice.piece().map(borrowed -> borrowed.soundOf(cry.get())).orElse(vanilla.sound());
        return Optional.of(new Utterance(sound, (float) (vanilla.pitch() * pitch)));
    }

    Optional<ResourceKey<LootTable>> lootTable(Optional<ResourceKey<LootTable>> vanilla) {
        return drops.isAsUsual() ? vanilla : drops.piece();
    }
}
