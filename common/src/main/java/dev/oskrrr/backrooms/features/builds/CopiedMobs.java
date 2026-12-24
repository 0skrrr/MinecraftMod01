package dev.oskrrr.backrooms.features.builds;

import dev.oskrrr.backrooms.Constants;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Optional;
import java.util.Set;

public final class CopiedMobs {
    private static final String NEEDED_SPACE = Constants.id("needed_space").toString();
    private static final String PERSISTENT = "PersistenceRequired";
    private static final String TYPE = "id";
    private static final Set<MobCategory> SWIMMERS = Set.of(
            MobCategory.WATER_CREATURE, MobCategory.WATER_AMBIENT, MobCategory.UNDERGROUND_WATER_CREATURE, MobCategory.AXOLOTLS);

    private CopiedMobs() {
    }

    static CompoundTag unsettled(CompoundTag copy, Mob mob) {
        return unsettled(copy, mob.getDimensions(Pose.STANDING));
    }

    public static CompoundTag unsettled(CompoundTag copy, EntityDimensions size) {
        copy.store(NEEDED_SPACE, Vec2.CODEC, new Vec2(size.width(), size.height()));
        copy.putBoolean(PERSISTENT, true);
        return copy;
    }

    public static void addTo(ChunkAccess chunk, List<CompoundTag> mobs) {
        if (chunk instanceof ProtoChunk unfinished) {
            mobs.forEach(unfinished::addEntity);
        }
    }

    public static void settle(WorldGenRegion region) {
        ChunkPos pos = region.getCenter();
        if (region.getChunk(pos.x(), pos.z()) instanceof ProtoChunk chunk) {
            chunk.getEntities().removeIf(mob -> mob.contains(NEEDED_SPACE) && !settle(mob, region));
        }
    }

    private static boolean settle(CompoundTag mob, WorldGenRegion region) {
        Optional<Vec3> spot = mob.read(Entity.TAG_POS, Vec3.CODEC).flatMap(wanted -> placeFor(mob, region).nearestTo(wanted));
        spot.ifPresent(found -> mob.store(Entity.TAG_POS, Vec3.CODEC, found));
        mob.remove(NEEDED_SPACE);
        return spot.isPresent();
    }

    private static SafePlace placeFor(CompoundTag mob, WorldGenRegion region) {
        Vec2 space = mob.read(NEEDED_SPACE, Vec2.CODEC).orElse(Vec2.ONE);
        Optional<EntityType<?>> type = mob.read(TYPE, EntityType.CODEC);
        return new SafePlace(region, region.getCenter(), space.x, space.y,
                type.filter(known -> SWIMMERS.contains(known.getCategory())).isPresent(),
                type.filter(EntityType::fireImmune).isPresent(),
                mob.getBooleanOr(Entity.TAG_NO_GRAVITY, false));
    }
}
