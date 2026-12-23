package dev.oskrrr.backrooms.features.dna;

import dev.oskrrr.backrooms.features.behaviours.Behaviour;
import dev.oskrrr.backrooms.features.behaviours.Cause;
import dev.oskrrr.backrooms.features.behaviours.Encounter;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.jspecify.annotations.Nullable;

import java.util.Optional;

public final class ContactBehaviours {
    private static final double REACH_OF_TOUCH = 0.1;
    private static final int TICKS_BETWEEN_TOUCHES = 20;

    private ContactBehaviours() {
    }

    public static void onHit(LivingEntity victim, DamageSource source) {
        if (source.getEntity() instanceof LivingEntity attacker && attacker != victim && !source.is(DamageTypes.THORNS)) {
            contactOf(attacker).hit().ifPresent(behaviour -> run(behaviour, attacker, victim));
        }
    }

    public static boolean hitsAsUsual(@Nullable Entity attacker) {
        return !(attacker instanceof LivingEntity creature) || contactOf(creature).hit().isEmpty();
    }

    public static boolean replacesTouch(Entity entity, Player player) {
        if (!(entity instanceof LivingEntity creature)) {
            return false;
        }
        Optional<Behaviour> changed = contactOf(creature).touch();
        if (changed.isPresent() && isTouching(creature, player) && isRested(creature)) {
            ((RestingTouch) creature).backrooms$restTouchUntil(creature.tickCount + TICKS_BETWEEN_TOUCHES);
            run(changed.get(), creature, player);
        }
        return changed.isPresent();
    }

    private static Contact contactOf(LivingEntity creature) {
        return creature.level().isClientSide() ? Contact.VANILLA : LayerCreatures.rulesOf(creature).contact();
    }

    private static boolean isTouching(LivingEntity creature, Player player) {
        return creature.isAlive() && !creature.isPassengerOfSameVehicle(player)
                && creature.getBoundingBox().inflate(REACH_OF_TOUCH).intersects(player.getBoundingBox());
    }

    private static boolean isRested(LivingEntity creature) {
        return creature.tickCount >= ((RestingTouch) creature).backrooms$touchesAgainAt();
    }

    private static void run(Behaviour behaviour, LivingEntity creature, LivingEntity affected) {
        if (affected.isAlive()) {
            behaviour.run(new Encounter(new Cause.OfCreature(creature), affected));
        }
    }
}
