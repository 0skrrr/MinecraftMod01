package dev.oskrrr.backrooms.features.dna;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public final class LootVersions {
    private LootVersions() {
    }

    public static @Nullable Version broughtInto(LootContext context) {
        LevelDna dna = LevelDna.of(context.getLevel());
        if (context.hasParameter(LootContextParams.BLOCK_STATE)) {
            Vec3 origin = context.getOptionalParameter(LootContextParams.ORIGIN);
            return origin == null ? null : dna.noteForDropsAt(BlockPos.containing(origin));
        }
        boolean isFromCreature = context.getOptionalParameter(LootContextParams.THIS_ENTITY) instanceof LivingEntity creature
                && EntityVersions.canMutate(creature)
                && !EntityVersions.of(creature).equals(dna.ordinary());
        return isFromCreature ? EntityVersions.of(context.getParameter(LootContextParams.THIS_ENTITY)) : null;
    }
}
