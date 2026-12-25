package dev.oskrrr.backrooms.features.dna;

import com.google.common.base.Supplier;
import com.google.common.base.Suppliers;
import dev.oskrrr.backrooms.features.inventions.Inventable;
import dev.oskrrr.backrooms.shared.game.SurfaceSound;
import dev.oskrrr.backrooms.shared.game.Surfaces;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

final class BlockGenes {
    static final Gene<Block> HARDNESS = Gene.decimal("block.hardness", 0.0, 50.0, BlockGenes::hardness);
    static final Gene<Block> EXPLOSION_RESISTANCE = Gene.decimal("block.explosion_resistance", 0.0, 1200.0, Block::getExplosionResistance);
    static final Gene<Block> FRICTION = Gene.decimal("block.friction", 0.1, 0.99, Block::getFriction);
    static final Gene<Block> SPEED_FACTOR = Gene.decimal("block.speed_factor", 0.1, 2.0, Block::getSpeedFactor);
    static final Gene<Block> JUMP_FACTOR = Gene.decimal("block.jump_factor", 0.1, 2.0, Block::getJumpFactor);
    static final Gene<Block> LIGHT_EMISSION = Gene.whole("block.light_emission", 0, 15, BlockGenes::brightestLight);

    static final List<Gene<Block>> ALL = List.of(HARDNESS, EXPLOSION_RESISTANCE, FRICTION, SPEED_FACTOR, JUMP_FACTOR, LIGHT_EMISSION);

    private static final String SILENT = "minecraft:intentionally_empty";

    private static final Supplier<Species<Block>> SPECIES = Suppliers.memoize(BlockGenes::readVanilla);

    private BlockGenes() {
    }

    static Species<Block> species() {
        return SPECIES.get();
    }

    static int brightestLight(Block block) {
        return block.getStateDefinition().getPossibleStates().stream().mapToInt(BlockState::getLightEmission).max().orElse(0);
    }

    static float hardness(Block block) {
        return block.defaultBlockState().getDestroySpeed(EmptyBlockGetter.INSTANCE, BlockPos.ZERO);
    }

    private static Species<Block> readVanilla() {
        Map<String, Block> blocks = BuiltInRegistries.BLOCK.entrySet().stream()
                .filter(entry -> !entry.getValue().defaultBlockState().isAir() && !(entry.getValue() instanceof Inventable))
                .collect(Collectors.toMap(entry -> entry.getKey().identifier().toString(), Map.Entry::getValue));
        return new Species<>(ALL, blocks, BlockGenes::traits);
    }

    static List<String> traits(Block block) {
        return List.of(
                block.getClass().getName(),
                Surfaces.of(block.defaultBlockState()).sound(SurfaceSound.BREAK).map(sound -> sound.location().toString()).orElse(SILENT));
    }
}
