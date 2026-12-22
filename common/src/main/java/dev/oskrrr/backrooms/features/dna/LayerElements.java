package dev.oskrrr.backrooms.features.dna;

import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BubbleColumnBlock;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;

import java.util.Map;

record LayerElements(Version version, Map<Block, FireRules> fires, Map<Fluid, FluidRules> fluids) {
    static final LayerElements VANILLA = new LayerElements(Version.VANILLA, Map.of(), Map.of());

    static LayerElements of(Version version, Dna<Block> fires, Dna<Fluid> fluids) {
        return new LayerElements(version, FireGenes.rulesIn(fires), FluidGenes.rulesIn(fluids));
    }

    static boolean isElement(Block block) {
        return block instanceof BaseFireBlock || block instanceof LiquidBlock || block instanceof BubbleColumnBlock;
    }

    static boolean isWaterlogged(BlockState state) {
        return !state.getFluidState().isEmpty() && !isElement(state.getBlock());
    }

    FireRules fire(Block fire) {
        return fires.getOrDefault(fire, FireRules.VANILLA);
    }

    FluidRules fluid(Fluid fluid) {
        return fluids.getOrDefault(fluid instanceof FlowingFluid flowing ? flowing.getSource() : fluid, FluidRules.VANILLA);
    }
}
