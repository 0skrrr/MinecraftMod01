package dev.oskrrr.backrooms.features.dna;

import dev.oskrrr.backrooms.shared.game.LootFacts;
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
            Vec3 origin = LootFacts.of(context, LootContextParams.ORIGIN);
            return origin == null ? null : dna.noteForDropsAt(BlockPos.containing(origin));
        }
        if (LootFacts.of(context, LootContextParams.THIS_ENTITY) instanceof LivingEntity creature && EntityVersions.canMutate(creature)) {
            Version version = EntityVersions.of(creature);
            return version.equals(dna.ordinary()) ? null : version;
        }
        return null;
    }
}
