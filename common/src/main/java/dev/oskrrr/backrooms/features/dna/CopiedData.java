package dev.oskrrr.backrooms.features.dna;

import dev.oskrrr.backrooms.features.layers.Layers;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.RegistryOps;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

import java.util.Optional;
import java.util.Set;
import java.util.function.UnaryOperator;

public final class CopiedData {
    private static final String ID = "id";
    private static final String ITEM_COUNT = "count";
    private static final Set<String> PRICES = Set.of("buy", "buyB");

    private CopiedData() {
    }

    public static @Nullable CompoundTag mutateIn(@Nullable CompoundTag original, ServerLevel layer, int sourceLayer) {
        if (original == null) {
            return null;
        }
        RegistryOps<Tag> ops = layer.registryAccess().createSerializationContext(NbtOps.INSTANCE);
        LayerItems items = LevelDna.of(layer).items();
        CompoundTag copy = original.copy();
        changeCreaturesIn(copy, version -> version.copiedThrough(sourceLayer + 1, Layers.numberOf(layer)));
        return changeItemsIn(copy, tag -> changeItem(tag, ops, stack -> items.copiedFrom(sourceLayer, stack)));
    }

    public static void changeItemsFromOverworld(CompoundTag tag, ServerLevel layer) {
        RegistryOps<Tag> ops = layer.registryAccess().createSerializationContext(NbtOps.INSTANCE);
        LayerItems items = LevelDna.of(layer).items();
        changeItemsIn(tag, item -> changeItem(item, ops, stack -> items.copiedFrom(Layers.OVERWORLD, stack)));
    }

    static void changeCreaturesIn(Tag tag, UnaryOperator<Version> change) {
        if (tag instanceof ListTag list) {
            list.forEach(value -> changeCreaturesIn(value, change));
        } else if (tag instanceof CompoundTag compound) {
            compound.values().forEach(value -> changeCreaturesIn(value, change));
            if (compound.contains(ID)) {
                compound.read(EntityVersions.SAVED_VERSION, Version.NOTE_CODEC)
                        .ifPresent(version -> compound.store(EntityVersions.SAVED_VERSION, Version.NOTE_CODEC, change.apply(version)));
            }
        }
    }

    static CompoundTag changeItemsIn(CompoundTag tag, UnaryOperator<CompoundTag> change) {
        tag.forEach((name, value) -> {
            if (!PRICES.contains(name)) {
                visit(value, change);
            }
        });
        return tag.contains(ID) && tag.contains(ITEM_COUNT) ? change.apply(tag) : tag;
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
