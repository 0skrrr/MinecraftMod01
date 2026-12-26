package dev.oskrrr.backrooms.features.copies;

import dev.oskrrr.backrooms.Constants;
import dev.oskrrr.backrooms.features.builds.CopiedMobs;
import dev.oskrrr.backrooms.features.dna.CopiedData;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

public final class StructureMobs {
    public static final String HOME = Constants.id("home").toString();

    private static final String TYPE = "id";
    private static final String NAME = "CustomName";
    private static final String OWNER = "Owner";
    private static final String TRADING_EXPERIENCE = "Xp";

    private final List<CompoundTag> copiedWithBuilds;

    StructureMobs(List<CompoundTag> copiedWithBuilds) {
        this.copiedWithBuilds = new ArrayList<>(copiedWithBuilds);
    }

    static StructureMobs besidesThoseIn(ChunkAccess chunk) {
        return new StructureMobs(chunk instanceof ProtoChunk unfinished ? unfinished.getEntities() : List.of());
    }

    public static List<CompoundTag> withoutTwins(List<CompoundTag> mobs, ChunkPos chunk, Predicate<BlockPos> isInCopiedStructure) {
        return mobs.stream().filter(mob -> !hasTwinElsewhere(mob, chunk, isInCopiedStructure)).toList();
    }

    boolean replaceWithCopy(EntityType<?> type, BlockPos home) {
        Optional<CompoundTag> copy = copiedWithBuilds.stream()
                .filter(mob -> mob.read(TYPE, EntityType.CODEC).filter(type::equals).isPresent())
                .filter(mob -> mob.read(HOME, BlockPos.CODEC).filter(known -> isSameColumn(known, home)).isPresent())
                .findFirst();
        copy.ifPresent(copiedWithBuilds::remove);
        return copy.isPresent();
    }

    boolean add(ChunkAccess chunk, Entity entity, ServerLevel layer, Runnable adding) {
        if (!(chunk instanceof ProtoChunk unfinished) || entity.isPassenger() || replaceWithCopy(entity.getType(), entity.blockPosition())) {
            return false;
        }
        List<CompoundTag> entities = unfinished.getEntities();
        int before = entities.size();
        adding.run();
        entities.subList(before, entities.size()).forEach(added -> finish(added, entity, layer));
        return entities.size() > before;
    }

    private static boolean isSameColumn(BlockPos one, BlockPos other) {
        return one.getX() == other.getX() && one.getZ() == other.getZ();
    }

    private static void finish(CompoundTag added, Entity entity, ServerLevel layer) {
        CopiedData.changeItemsFromOverworld(added, layer);
        if (entity instanceof Mob mob) {
            CopiedMobs.unsettled(added, mob.getDimensions(Pose.STANDING));
        }
    }

    private static boolean hasTwinElsewhere(CompoundTag mob, ChunkPos chunk, Predicate<BlockPos> isInCopiedStructure) {
        return mob.read(HOME, BlockPos.CODEC)
                .filter(home -> !ChunkPos.containing(home).equals(chunk) && !isKnownToPlayers(mob))
                .filter(home -> isInCopiedStructure.test(home) && isInCopiedStructure.test(positionOf(mob, home)))
                .isPresent();
    }

    private static BlockPos positionOf(CompoundTag mob, BlockPos home) {
        return mob.read(Entity.TAG_POS, Vec3.CODEC).map(BlockPos::containing).orElse(home);
    }

    private static boolean isKnownToPlayers(CompoundTag mob) {
        return mob.contains(NAME) || mob.contains(OWNER) || mob.getIntOr(TRADING_EXPERIENCE, 0) > 0;
    }
}
