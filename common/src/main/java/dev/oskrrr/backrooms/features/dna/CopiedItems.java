package dev.oskrrr.backrooms.features.dna;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.RegistryOps;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

import java.util.Optional;
import java.util.function.UnaryOperator;

public final class CopiedItems {
    private static final String ITEM_ID = "id";
    private static final String ITEM_COUNT = "count";

    private CopiedItems() {
    }

    public static @Nullable CompoundTag mutateIn(@Nullable CompoundTag blockEntity, ServerLevel layer, int sourceLayer) {
        if (blockEntity == null) {
            return null;
        }
        RegistryOps<Tag> ops = layer.registryAccess().createSerializationContext(NbtOps.INSTANCE);
        LayerItems items = LevelDna.of(layer).items();
        return changeItemsIn(blockEntity.copy(), tag -> changeItem(tag, ops, stack -> items.copiedFrom(sourceLayer, stack)));
    }

    static CompoundTag changeItemsIn(CompoundTag tag, UnaryOperator<CompoundTag> change) {
        tag.values().forEach(value -> visit(value, change));
        return tag.contains(ITEM_ID) && tag.contains(ITEM_COUNT) ? change.apply(tag) : tag;
    }

    private static void visit(Tag tag, UnaryOperator<CompoundTag> change) {
        if (tag instanceof CompoundTag compound) {
            changeItemsIn(compound, change);
        } else if (tag instanceof ListTag list) {
            list.forEach(value -> visit(value, change));
        }
    }

    private static CompoundTag changeItem(CompoundTag tag, RegistryOps<Tag> ops, UnaryOperator<ItemStack> change) {
        Optional<Tag> changed = ItemStack.CODEC.parse(ops, tag).result()
                .map(change)
                .flatMap(stack -> ItemStack.CODEC.encodeStart(ops, stack).result());
        if (changed.isPresent() && changed.get() instanceof CompoundTag item) {
            item.forEach(tag::put);
        }
        return tag;
    }
}
