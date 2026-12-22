package dev.oskrrr.backrooms.neoforge.mixin.dna;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.oskrrr.backrooms.features.dna.FluidBehaviours;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidInteractionRegistry;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(FluidInteractionRegistry.class)
public class FluidInteractionRegistryMixin {
    @WrapMethod(method = "canInteract")
    private static boolean backrooms$changeReaction(Level level, BlockPos pos, Operation<Boolean> vanilla) {
        return FluidBehaviours.react(level, pos, () -> vanilla.call(level, pos));
    }
}
