package dev.oskrrr.backrooms.mixin.dna;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.oskrrr.backrooms.features.dna.ElementSpreading;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.FireChargeItem;
import net.minecraft.world.item.FlintAndSteelItem;
import net.minecraft.world.item.context.UseOnContext;
import org.spongepowered.asm.mixin.Mixin;

@Mixin({FlintAndSteelItem.class, FireChargeItem.class})
public class FireLighterMixin {
    @WrapMethod(method = "useOn")
    private InteractionResult backrooms$lightFireOfSameVersion(UseOnContext context, Operation<InteractionResult> vanilla) {
        return ElementSpreading.from(context.getLevel(), context.getItemInHand(), () -> vanilla.call(context));
    }
}
