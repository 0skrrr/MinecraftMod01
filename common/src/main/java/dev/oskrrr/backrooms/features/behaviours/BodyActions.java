package dev.oskrrr.backrooms.features.behaviours;

import net.minecraft.core.Holder;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;

final class BodyActions {
    private static final int TICKS_PER_SECOND = 20;
    private static final int MOST_FROZEN_TICKS = 300;

    private BodyActions() {
    }

    static void hurt(Encounter encounter, double damage) {
        encounter.entity().hurt(encounter.cause().damage(encounter.entity()), (float) damage);
    }

    static void ignite(Encounter encounter, double seconds) {
        if (!encounter.entity().fireImmune()) {
            encounter.entity().igniteForSeconds((float) seconds);
        }
    }

    static void freeze(Encounter encounter, double ticks) {
        LivingEntity entity = encounter.entity();
        if (entity.canFreeze()) {
            entity.setTicksFrozen(Math.min(entity.getTicksFrozen() + Mth.floor(ticks), MOST_FROZEN_TICKS));
        }
    }

    static Action.Work effect(Holder<MobEffect> effect) {
        return (encounter, seconds) -> {
            if (!encounter.entity().hasEffect(effect)) {
                encounter.entity().addEffect(new MobEffectInstance(effect, Mth.floor(seconds * TICKS_PER_SECOND)));
            }
        };
    }
}
