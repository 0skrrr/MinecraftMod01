package dev.oskrrr.backrooms.mixin.dna;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.oskrrr.backrooms.features.dna.SoundBehaviours;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(ItemStack.class)
public class ItemStackSoundMixin {
    @WrapMethod(method = "useOn")
    private InteractionResult backrooms$hearItemUsedOnBlock(UseOnContext context, Operation<InteractionResult> vanilla) {
        return SoundBehaviours.whileUsing((ItemStack) (Object) this, context.getLevel(), () -> vanilla.call(context));
    }

    @WrapMethod(method = "use")
    private InteractionResult backrooms$hearItemUsed(Level level, Player player, InteractionHand hand, Operation<InteractionResult> vanilla) {
        return SoundBehaviours.whileUsing((ItemStack) (Object) this, level, () -> vanilla.call(level, player, hand));
    }

    @WrapMethod(method = "interactLivingEntity")
    private InteractionResult backrooms$hearItemUsedOnCreature(Player player, LivingEntity target, InteractionHand hand, Operation<InteractionResult> vanilla) {
        return SoundBehaviours.whileUsing((ItemStack) (Object) this, player.level(), () -> vanilla.call(player, target, hand));
    }

    @WrapMethod(method = "onUseTick")
    private void backrooms$hearItemInUse(Level level, LivingEntity user, int ticksRemaining, Operation<Void> vanilla) {
        SoundBehaviours.whileUsing((ItemStack) (Object) this, level, () -> vanilla.call(level, user, ticksRemaining));
    }

    @WrapMethod(method = "releaseUsing")
    private void backrooms$hearItemReleased(Level level, LivingEntity user, int remainingTime, Operation<Void> vanilla) {
        SoundBehaviours.whileUsing((ItemStack) (Object) this, level, () -> vanilla.call(level, user, remainingTime));
    }

    @WrapMethod(method = "finishUsingItem")
    private ItemStack backrooms$hearItemUsedUp(Level level, LivingEntity user, Operation<ItemStack> vanilla) {
        return SoundBehaviours.whileUsing((ItemStack) (Object) this, level, () -> vanilla.call(level, user));
    }
}
