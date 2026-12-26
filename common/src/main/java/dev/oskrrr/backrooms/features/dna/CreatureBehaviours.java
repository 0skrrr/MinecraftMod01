package dev.oskrrr.backrooms.features.dna;

import dev.oskrrr.backrooms.features.minds.Mind;
import dev.oskrrr.backrooms.features.minds.MindedMob;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.storage.loot.LootTable;

import java.util.Optional;

public final class CreatureBehaviours {
    private static final float FOOTSTEP_VOLUME = 0.15F;

    private CreatureBehaviours() {
    }

    public static void shapeNewborn(LivingEntity creature) {
        CreatureRules rules = LayerCreatures.rulesOf(creature);
        if (!rules.body().isEmpty()) {
            rules.shapeBody(creature);
        }
    }

    public static double growthOf(Entity creature) {
        return creature instanceof LivingEntity body && !creature.level().isClientSide()
                ? Math.max(CreatureRules.USUAL_SIZE, CreatureGrowth.reached(body, LayerCreatures.rulesOf(creature).size()))
                : CreatureRules.USUAL_SIZE;
    }

    public static void wakeNewborn(Mob mob) {
        changeMind(mob, LayerCreatures.rulesOf(mob).mind());
    }

    static void changeMind(LivingEntity creature, Mind mind) {
        if (creature instanceof MindedMob mob && !mind.equals(mob.backrooms$mind())) {
            mob.backrooms$useMind(mind);
        }
    }

    public static Optional<Utterance> say(Entity entity, Utterance vanilla) {
        return LayerCreatures.rulesOf(entity).say(vanilla);
    }

    public static boolean replacesFootstep(Entity walker) {
        Replacement<SoundEvent> footsteps = LayerCreatures.rulesOf(walker).footsteps();
        footsteps.piece().ifPresent(sound -> walker.playSound(sound, FOOTSTEP_VOLUME, 1.0F));
        return !footsteps.isAsUsual();
    }

    public static int silenceBetweenCries(Entity creature, int vanilla) {
        return (int) Math.round(vanilla * LayerCreatures.rulesOf(creature).silence());
    }

    public static Optional<ResourceKey<LootTable>> lootTable(LivingEntity creature, Optional<ResourceKey<LootTable>> vanilla) {
        boolean isCustom = !vanilla.equals(creature.getType().getDefaultLootTable());
        return isCustom ? vanilla : LayerCreatures.rulesOf(creature).lootTable(vanilla);
    }
}
