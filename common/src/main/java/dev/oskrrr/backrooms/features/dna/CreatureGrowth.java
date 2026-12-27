package dev.oskrrr.backrooms.features.dna;

import dev.oskrrr.backrooms.Constants;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.AABB;

public final class CreatureGrowth {
    static final double LARGEST_IN_NARROW_PLACES = 2.0;

    private static final Identifier ROOM = Constants.id("room");
    private static final double GROWTH_STEP = 1.25;
    private static final double ALMOST_GROWN = 0.999;
    private static final double LARGEST_BODY = 32.0;
    private static final double EXTRA_STEP_PER_SIZE = 0.5;
    private static final double TOUCHING = 1.0E-3;
    private static final int TICKS_BETWEEN_GROWTH = 100;
    private static final String SAVED_ATTRIBUTES = "attributes";
    private static final String SAVED_MODIFIERS = "modifiers";
    private static final String SAVED_ID = "id";

    private CreatureGrowth() {
    }

    static void start(LivingEntity creature, double size) {
        if (size > LARGEST_IN_NARROW_PLACES) {
            creature.getAttribute(Attributes.SCALE).addOrUpdateTransientModifier(room(LARGEST_IN_NARROW_PLACES / size));
        }
    }

    static void forget(LivingEntity creature) {
        remove(creature.getAttribute(Attributes.SCALE));
        remove(creature.getAttribute(Attributes.STEP_HEIGHT));
    }

    public static void forgetIn(CompoundTag creature) {
        creature.getListOrEmpty(SAVED_ATTRIBUTES).compoundStream()
                .map(attribute -> attribute.getListOrEmpty(SAVED_MODIFIERS))
                .forEach(modifiers -> modifiers.removeIf(modifier ->
                        modifier.asCompound().flatMap(saved -> saved.getString(SAVED_ID)).filter(ROOM.toString()::equals).isPresent()));
    }

    static double reached(LivingEntity creature, double size) {
        AttributeInstance scale = creature.getAttribute(Attributes.SCALE);
        AttributeModifier room = scale == null ? null : scale.getModifier(ROOM);
        return room == null ? size : size * (1.0 + room.amount());
    }

    static void tick(LivingEntity creature) {
        AttributeInstance scale = creature.getAttribute(Attributes.SCALE);
        if (creature.tickCount % TICKS_BETWEEN_GROWTH != 0 || scale == null || !scale.hasModifier(ROOM)) {
            return;
        }
        double size = LayerCreatures.rulesOf(creature).size();
        double before = reached(creature, size);
        double after = largestThatFits(creature, before, size);
        if (after > before) {
            scale.addOrReplacePermanentModifier(room(after / size));
            creature.getAttribute(Attributes.STEP_HEIGHT).addOrReplacePermanentModifier(
                    new AttributeModifier(ROOM, (after - CreatureRules.USUAL_SIZE) * EXTRA_STEP_PER_SIZE, AttributeModifier.Operation.ADD_VALUE));
        }
    }

    private static double largestThatFits(LivingEntity creature, double before, double size) {
        double longestSide = Math.max(creature.getBbWidth(), creature.getBbHeight());
        double largest = Math.min(size, before * LARGEST_BODY / longestSide);
        double fitting = before;
        while (fitting < largest * ALMOST_GROWN) {
            double next = Math.min(largest, fitting * GROWTH_STEP);
            if (!hasRoomFor(creature, next / before)) {
                return fitting;
            }
            fitting = next;
        }
        return fitting;
    }

    private static boolean hasRoomFor(LivingEntity creature, double growth) {
        double width = creature.getBbWidth() * growth;
        double height = creature.getBbHeight() * growth;
        AABB body = AABB.ofSize(creature.position().add(0.0, height / 2.0, 0.0), width, height, width).deflate(TOUCHING);
        return creature.level().noBlockCollision(creature, body);
    }

    private static AttributeModifier room(double share) {
        return new AttributeModifier(ROOM, share - 1.0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
    }

    private static void remove(AttributeInstance attribute) {
        if (attribute != null) {
            attribute.removeModifier(ROOM);
        }
    }
}
