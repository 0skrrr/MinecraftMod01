package dev.oskrrr.backrooms.features.hallways;

import dev.oskrrr.backrooms.features.builds.CopiedMobs;
import dev.oskrrr.backrooms.features.dna.LevelDna;
import dev.oskrrr.backrooms.features.inventions.CreatureInvention;
import dev.oskrrr.backrooms.features.inventions.LayerInventions;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.RegistryOps;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.ItemStackWithSlot;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Map;
import java.util.Optional;

final class HallwayFinds {
    private static final int CELLS_PER_FIND = 16;
    private static final int FINDS_PER_CHEST = 3;
    private static final int MOST_ITEMS = 3;
    private static final int CHEST_SIZE = 27;
    private static final int NEAR_WALL = 1;
    private static final int CELLS_PER_CREATURE = 320;
    private static final int FAR_WALL = HallwayGrid.CELL_SIZE - 1;

    private final long seed;
    private final int layer;
    private final LevelDna dna;
    private final RegistryOps<Tag> ops;

    HallwayFinds(ServerLevel level, int layer) {
        this.seed = level.getSeed();
        this.layer = layer;
        this.dna = LevelDna.of(level);
        this.ops = level.registryAccess().createSerializationContext(NbtOps.INSTANCE);
    }

    Optional<StructureBlockInfo> in(int cellX, int storey, int cellZ) {
        RandomSource random = HallwayRandom.INVENTION.at(seed, layer, cellX, storey, cellZ);
        if (random.nextInt(CELLS_PER_FIND) != 0) {
            return Optional.empty();
        }
        BlockPos corner = new BlockPos(random.nextBoolean() ? NEAR_WALL : FAR_WALL, 1, random.nextBoolean() ? NEAR_WALL : FAR_WALL);
        LayerInventions inventions = dna.inventionsOf(dna.ordinary());
        return random.nextInt(FINDS_PER_CHEST) == 0
                ? pick(inventions.items().keySet().stream().toList(), random).map(item -> chestWith(item, corner, random))
                : pick(inventions.blocks().keySet().stream().toList(), random).map(block -> new StructureBlockInfo(corner, facingRoom(block, corner), null));
    }

    Optional<CompoundTag> creatureIn(int cellX, int storey, int cellZ) {
        RandomSource random = HallwayRandom.INVENTED_CREATURE.at(seed, layer, cellX, storey, cellZ);
        if (random.nextInt(CELLS_PER_CREATURE) != 0) {
            return Optional.empty();
        }
        Map<EntityType<?>, CreatureInvention> creatures = dna.inventionsOf(dna.ordinary()).creatures();
        Vec3 middle = Vec3.atBottomCenterOf(
                HallwayGrid.originOf(cellX, storey, cellZ).offset(HallwayGrid.CELL_SIZE / 2, 1, HallwayGrid.CELL_SIZE / 2));
        return pick(List.copyOf(creatures.keySet()), random).map(slot -> creatureAt(middle, slot, creatures.get(slot)));
    }

    private static CompoundTag creatureAt(Vec3 pos, EntityType<?> slot, CreatureInvention invention) {
        CompoundTag creature = new CompoundTag();
        creature.store("id", EntityType.CODEC, slot);
        creature.store(Entity.TAG_POS, Vec3.CODEC, pos);
        return CopiedMobs.unsettled(creature, invention.body().getDimensions());
    }

    private StructureBlockInfo chestWith(Item item, BlockPos corner, RandomSource random) {
        ItemStack found = dna.items().foundHere(new ItemStack(item));
        found.setCount(1 + random.nextInt(Math.min(MOST_ITEMS, found.getMaxStackSize())));
        ItemStackWithSlot content = new ItemStackWithSlot(random.nextInt(CHEST_SIZE), found);
        CompoundTag chest = new CompoundTag();
        chest.putString("id", "minecraft:chest");
        chest.store("Items", ItemStackWithSlot.CODEC.listOf(), ops, List.of(content));
        return new StructureBlockInfo(corner, facingRoom(Blocks.CHEST, corner), chest);
    }

    private static BlockState facingRoom(Block block, BlockPos corner) {
        return block.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, corner.getX() == NEAR_WALL ? Direction.EAST : Direction.WEST);
    }

    private static <T> Optional<T> pick(List<T> choices, RandomSource random) {
        return choices.isEmpty() ? Optional.empty() : Optional.of(choices.get(random.nextInt(choices.size())));
    }
}
