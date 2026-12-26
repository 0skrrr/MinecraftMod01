package dev.oskrrr.backrooms.features.copies;

import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Predicate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StructureMobsTest {
    private static final ChunkPos CHUNK = new ChunkPos(0, 0);
    private static final BlockPos HERE = new BlockPos(5, 70, 5);
    private static final BlockPos NEXT_CHUNK = new BlockPos(20, 70, 5);
    private static final Predicate<BlockPos> VILLAGE = pos -> pos.getX() < 100;

    @BeforeAll
    static void startGame() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    private static CompoundTag villager(BlockPos position, BlockPos home) {
        CompoundTag mob = new CompoundTag();
        mob.putString("id", "minecraft:villager");
        mob.store(Entity.TAG_POS, Vec3.CODEC, Vec3.atBottomCenterOf(position));
        mob.store(StructureMobs.HOME, BlockPos.CODEC, home);
        return mob;
    }

    private static EntityType<?> type(String name) {
        return BuiltInRegistries.ENTITY_TYPE.getValue(Identifier.withDefaultNamespace(name));
    }

    private static boolean isCopied(CompoundTag mob, Predicate<BlockPos> copiedStructure) {
        return !StructureMobs.withoutTwins(List.of(mob), CHUNK, copiedStructure).isEmpty();
    }

    private static CompoundTag visitorWith(Consumer<CompoundTag> change) {
        CompoundTag visitor = villager(HERE, NEXT_CHUNK);
        change.accept(visitor);
        return visitor;
    }

    @Test
    void aVillagerInItsOwnChunkIsCopied() {
        assertTrue(isCopied(villager(HERE, HERE.east()), VILLAGE));
    }

    @Test
    void aVillagerFromTheNextChunkIsLeftToItsVillage() {
        assertFalse(isCopied(villager(HERE, NEXT_CHUNK), VILLAGE));
    }

    @Test
    void aVillagerThatWasTakenAwayIsCopiedWhereItLives() {
        assertTrue(isCopied(villager(HERE, new BlockPos(500, 70, 5)), pos -> pos.getX() > 400));
    }

    @Test
    void aVillagerOfAStructureThatIsNotCopiedIsCopied() {
        assertTrue(isCopied(villager(HERE, NEXT_CHUNK), _ -> false));
    }

    @Test
    void mobsThatPlayersKnowAreCopiedWhereverTheyAre() {
        assertTrue(isCopied(visitorWith(mob -> mob.putString("CustomName", "Bob")), VILLAGE));
        assertTrue(isCopied(visitorWith(mob -> mob.putIntArray("Owner", new int[]{1, 2, 3, 4})), VILLAGE));
        assertTrue(isCopied(visitorWith(mob -> mob.putInt("Xp", 3)), VILLAGE));
        assertFalse(isCopied(visitorWith(mob -> mob.putInt("Xp", 0)), VILLAGE));
    }

    @Test
    void mobsWithoutAHomeAreCopied() {
        CompoundTag cow = new CompoundTag();
        assertEquals(List.of(cow), StructureMobs.withoutTwins(List.of(cow), CHUNK, VILLAGE));
    }

    @Test
    void aStructureDoesNotAddAMobThatCameWithABuild() {
        StructureMobs residents = new StructureMobs(List.of(villager(NEXT_CHUNK, HERE)));
        assertFalse(residents.replaceWithCopy(type("cat"), HERE));
        assertFalse(residents.replaceWithCopy(type("villager"), HERE.east()));
        assertTrue(residents.replaceWithCopy(type("villager"), HERE.above(3)));
    }

    @Test
    void oneCopyStandsForOnlyOneOfTheMobsBornOnTheSameSpot() {
        StructureMobs residents = new StructureMobs(List.of(villager(NEXT_CHUNK, HERE)));
        assertTrue(residents.replaceWithCopy(type("villager"), HERE));
        assertFalse(residents.replaceWithCopy(type("villager"), HERE));
    }
}
