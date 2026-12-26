package dev.oskrrr.backrooms.features.inventions;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;

abstract class TurnedBlock extends HorizontalDirectionalBlock {
    private static final MapCodec<InventedBlock> CODEC = simpleCodec(InventedBlock::new);

    TurnedBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<InventedBlock> codec() {
        return CODEC;
    }
}
