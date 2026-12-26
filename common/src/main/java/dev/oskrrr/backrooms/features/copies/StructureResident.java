package dev.oskrrr.backrooms.features.copies;

import net.minecraft.core.BlockPos;
import org.jspecify.annotations.Nullable;

public interface StructureResident {
    @Nullable BlockPos backrooms$home();

    void backrooms$settleAt(@Nullable BlockPos home);
}
