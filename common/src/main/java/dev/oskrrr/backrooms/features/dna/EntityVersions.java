package dev.oskrrr.backrooms.features.dna;

import dev.oskrrr.backrooms.features.inventions.Inventable;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import java.util.function.Supplier;

public final class EntityVersions {
    static final String SAVED_VERSION = "backrooms:version";

    private EntityVersions() {
    }

    public static Version of(Entity entity) {
        return ((VersionedEntity) entity).backrooms$version();
    }

    public static Version atBirth(Entity entity) {
        if (!canMutate(entity)) {
            return Version.VANILLA;
        }
        LayerElements active = ActiveElements.get();
        return active == null ? LevelDna.of(entity.level()).ordinary() : active.version();
    }

    public static void give(Entity entity, Version version) {
        if (!canMutate(entity)) {
            return;
        }
        CreatureRules before = LayerCreatures.rulesOf(entity);
        remember(entity, version);
        if (entity instanceof LivingEntity creature) {
            before.releaseBody(creature);
            CreatureRules after = LayerCreatures.rulesOf(creature);
            after.shapeBody(creature);
            CreatureBehaviours.changeMind(creature, after.mind());
        }
        CreatureSync.onChanged(entity);
    }

    static void remember(Entity entity, Version version) {
        ((VersionedEntity) entity).backrooms$rememberVersion(version);
        if (entity instanceof Inventable) {
            entity.refreshDimensions();
        }
    }

    public static void giveFromItem(Entity entity, ItemStack item) {
        boolean isNewCreature = item.getItem() instanceof SpawnEggItem && !item.has(ItemVersions.TYPE.get());
        if (!isNewCreature) {
            give(entity, ItemVersions.of(item));
        }
    }

    public static void save(Entity entity, ValueOutput output) {
        if (canMutate(entity)) {
            output.store(SAVED_VERSION, Version.NOTE_CODEC, of(entity));
        }
    }

    public static void load(Entity entity, ValueInput input) {
        input.read(SAVED_VERSION, Version.NOTE_CODEC).ifPresent(version -> give(entity, version));
    }

    public static void tick(Entity entity, Runnable work) {
        if (entity instanceof LivingEntity creature && canMutate(entity)) {
            CreatureGrowth.tick(creature);
        }
        if (!canMutate(entity) || of(entity).equals(LevelDna.of(entity.level()).ordinary())) {
            work.run();
            return;
        }
        during(entity, () -> {
            work.run();
            return entity;
        });
    }

    public static <R> R during(Entity entity, Supplier<R> work) {
        return ActiveElements.during(LevelDna.of(entity.level()).elementsOf(of(entity)), work);
    }

    static boolean canMutate(Entity entity) {
        return entity.level() instanceof ServerLevel && !(entity instanceof Player);
    }
}
