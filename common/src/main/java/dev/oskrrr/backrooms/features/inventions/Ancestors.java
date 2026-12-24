package dev.oskrrr.backrooms.features.inventions;

import com.google.common.base.Suppliers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DebugStickItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BrewingStandBlock;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.ChiseledBookShelfBlock;
import net.minecraft.world.level.block.EnchantingTableBlock;
import net.minecraft.world.level.block.HopperBlock;
import net.minecraft.world.level.block.InfestedBlock;
import net.minecraft.world.level.block.JukeboxBlock;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;
import java.util.function.Supplier;

final class Ancestors {
    private static final List<Class<? extends Block>> DRAWN_WITHOUT_BLOCK_ENTITY = List.of(
            AbstractFurnaceBlock.class, BarrelBlock.class, BrewingStandBlock.class, CampfireBlock.class, ChiseledBookShelfBlock.class,
            EnchantingTableBlock.class, HopperBlock.class, JukeboxBlock.class, LecternBlock.class);
    private static final List<Class<? extends Item>> NOT_A_SHAPE = List.of(
            BlockItem.class, ShieldItem.class, TridentItem.class, SpawnEggItem.class, DebugStickItem.class);

    private static final Supplier<List<Block>> SOLID_SHAPES = Suppliers.memoize(() -> blocks(Ancestors::isSolidShape));
    private static final Supplier<List<Block>> LOOSE_SHAPES = Suppliers.memoize(() -> blocks(Ancestors::isLooseShape));
    private static final Supplier<List<Item>> ITEM_SHAPES = Suppliers.memoize(() -> items(Ancestors::isItemShape));
    private static final Map<SoundType, List<Block>> MATERIALS = new ConcurrentHashMap<>();
    private static final Map<Talent, List<Item>> DONORS = new ConcurrentHashMap<>();

    private Ancestors() {
    }

    static List<Block> solidShapes() {
        return SOLID_SHAPES.get();
    }

    static List<Block> looseShapes() {
        return LOOSE_SHAPES.get();
    }

    static List<Block> colours() {
        return SOLID_SHAPES.get();
    }

    static List<Block> materials(SoundType sound) {
        return MATERIALS.computeIfAbsent(sound, wanted -> blocks(block -> isBreakable(block) && block.defaultBlockState().getSoundType() == wanted));
    }

    static List<Item> itemShapes() {
        return ITEM_SHAPES.get();
    }

    static List<Item> donorsOf(Talent talent) {
        return DONORS.computeIfAbsent(talent, wanted -> items(item -> wanted.isTalentOf(item.components())));
    }

    private static List<Block> blocks(Predicate<Block> filter) {
        return BuiltInRegistries.BLOCK.stream()
                .filter(block -> !(block instanceof Inventable) && !block.defaultBlockState().isAir() && filter.test(block))
                .sorted(Comparator.comparing(block -> BuiltInRegistries.BLOCK.getKey(block).toString()))
                .toList();
    }

    private static List<Item> items(Predicate<Item> filter) {
        return BuiltInRegistries.ITEM.stream()
                .filter(item -> !(item instanceof Inventable) && item != Items.AIR && filter.test(item))
                .sorted(Comparator.comparing(item -> BuiltInRegistries.ITEM.getKey(item).toString()))
                .toList();
    }

    private static boolean isSolidShape(Block block) {
        return isShape(block) && block.defaultBlockState().isSolidRender() && !(block instanceof InfestedBlock);
    }

    private static boolean isLooseShape(Block block) {
        BlockState state = block.defaultBlockState();
        boolean hasOtherHalf = state.hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF) || state.hasProperty(BlockStateProperties.BED_PART);
        return isShape(block) && !state.canOcclude() && !hasOtherHalf && state.getFluidState().isEmpty()
                || isShape(block) && state.canOcclude() && !state.isSolidRender();
    }

    private static boolean isShape(Block block) {
        BlockState state = block.defaultBlockState();
        boolean isDrawn = state.getRenderShape() == RenderShape.MODEL
                && (!state.hasBlockEntity() || DRAWN_WITHOUT_BLOCK_ENTITY.stream().anyMatch(kind -> kind.isInstance(block)));
        boolean hasOwnItem = block.asItem() instanceof BlockItem item && item.getBlock() == block;
        return isDrawn && hasOwnItem && isBreakable(block) && !state.getShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO).isEmpty();
    }

    private static boolean isBreakable(Block block) {
        return block.defaultBlockState().getDestroySpeed(EmptyBlockGetter.INSTANCE, BlockPos.ZERO) >= 0.0F;
    }

    private static boolean isItemShape(Item item) {
        return NOT_A_SHAPE.stream().noneMatch(kind -> kind.isInstance(item));
    }
}
