package dev.oskrrr.backrooms.mixin.dna;

import dev.oskrrr.backrooms.features.dna.DnaSource;
import dev.oskrrr.backrooms.features.dna.LevelDna;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import java.util.function.Predicate;

@Mixin(ChunkAccess.class)
public abstract class ChunkAccessMixin implements DnaSource {
    @Shadow
    @Final
    protected LevelHeightAccessor levelHeightAccessor;

    @Shadow
    @Final
    protected ChunkPos chunkPos;

    @Override
    public LevelDna backrooms$dna() {
        return levelHeightAccessor instanceof DnaSource level ? level.backrooms$dna() : LevelDna.VANILLA;
    }

    @ModifyArg(
            method = "findBlockLightSources",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/chunk/ChunkAccess;findBlocks"),
            index = 0
    )
    private Predicate<BlockState> backrooms$findMutatedLights(Predicate<BlockState> glowsInVanilla) {
        LevelDna dna = backrooms$dna();
        return dna.isMutated() || dna.hasNotesIn(chunkPos) ? dna.glowsSomewhereIn(chunkPos) : glowsInVanilla;
    }
}
