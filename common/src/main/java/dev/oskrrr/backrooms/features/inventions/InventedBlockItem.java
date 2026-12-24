package dev.oskrrr.backrooms.features.inventions;

import dev.oskrrr.backrooms.features.dna.LevelDna;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import org.jspecify.annotations.Nullable;

public final class InventedBlockItem extends BlockItem implements Inventable {
    InventedBlockItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public void inventoryTick(ItemStack stack, ServerLevel level, Entity owner, @Nullable EquipmentSlot slot) {
        LevelDna.of(level).items().finishInvention(stack);
    }
}
