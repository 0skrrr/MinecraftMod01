package dev.oskrrr.backrooms.features.builds;

import dev.oskrrr.backrooms.features.dna.CopiedData;
import dev.oskrrr.backrooms.features.dna.CreatureGrowth;
import dev.oskrrr.backrooms.features.layers.Layers;
import dev.oskrrr.backrooms.shared.game.SavedCreatures;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

record MobCopier(BuildSpace space, SourceWorld above) {
    private static final double FAR_AWAY = Double.MAX_VALUE;
    private static final List<String> TIES = List.of(
            Entity.TAG_UUID, Entity.TAG_PASSENGERS, Leashable.LEASH_TAG, LivingEntity.TAG_SLEEPING_POS, Entity.TAG_FALL_DISTANCE, Entity.TAG_FIRE);
    private static final String HEALTH = "Health";
    private static final String MEMORIES = "memories";
    private static final String MEMORY_VALUE = "value";
    private static final String DIMENSION = "dimension";

    List<CompoundTag> copy(Stream<CompoundTag> entities) {
        return entities
                .flatMap(entity -> withPassengers(entity, false))
                .filter(entity -> above.number() != Layers.OVERWORLD || isInBuild(entity))
                .flatMap(entity -> copyOf(entity).stream())
                .toList();
    }

    static Stream<SavedEntity> withPassengers(CompoundTag entity, boolean isPassenger) {
        boolean isHeld = isPassenger || entity.contains(Leashable.LEASH_TAG);
        Stream<SavedEntity> passengers = entity.getListOrEmpty(Entity.TAG_PASSENGERS).compoundStream()
                .flatMap(passenger -> withPassengers(passenger, true));
        return Stream.concat(Stream.of(new SavedEntity(entity, isHeld)), passengers);
    }

    private boolean isInBuild(SavedEntity entity) {
        return entity.data().read(Entity.TAG_POS, Vec3.CODEC).map(BlockPos::containing).filter(space::contains).isPresent();
    }

    private Optional<CompoundTag> copyOf(SavedEntity entity) {
        CompoundTag data = withoutTies(entity.data());
        return load(data)
                .filter(mob -> mob.isAlive() && (entity.isHeld() || isKept(mob)))
                .flatMap(original -> mutated(data, original.getHealth() / original.getMaxHealth()));
    }

    private Optional<CompoundTag> mutated(CompoundTag data, float healthLeft) {
        CompoundTag copy = CopiedData.mutateIn(data, above.layer(), above.number());
        return load(copy).map(mob -> {
            copy.putFloat(HEALTH, healthLeft * mob.getMaxHealth());
            return CopiedMobs.unsettled(copy, mob);
        });
    }

    static CompoundTag withoutTies(CompoundTag original) {
        CompoundTag copy = original.copy();
        TIES.forEach(copy::remove);
        CreatureGrowth.forgetIn(copy);
        CompoundTag memories = copy.getCompoundOrEmpty(LivingEntity.TAG_BRAIN).getCompoundOrEmpty(MEMORIES);
        List.copyOf(memories.keySet()).stream()
                .filter(memory -> memories.getCompoundOrEmpty(memory).getCompoundOrEmpty(MEMORY_VALUE).contains(DIMENSION))
                .forEach(memories::remove);
        return copy;
    }

    private static boolean isKept(Mob mob) {
        return mob.isPersistenceRequired() || mob.requiresCustomPersistence() || !mob.removeWhenFarAway(FAR_AWAY);
    }

    private Optional<Mob> load(CompoundTag entity) {
        return SavedCreatures.load(TagValueInput.create(ProblemReporter.DISCARDING, above.layer().registryAccess(), entity), above.layer())
                .filter(Mob.class::isInstance)
                .map(Mob.class::cast);
    }

    record SavedEntity(CompoundTag data, boolean isHeld) {
    }
}
