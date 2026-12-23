package dev.oskrrr.backrooms.mixin.dna;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.oskrrr.backrooms.features.dna.ContactBehaviours;
import dev.oskrrr.backrooms.features.dna.CreatureUse;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Player.class)
public class PlayerMixin {
    @WrapOperation(
            method = "touch",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;playerTouch(Lnet/minecraft/world/entity/player/Player;)V")
    )
    private void backrooms$touchMutatedCreature(Entity entity, Player player, Operation<Void> vanilla) {
        if (!ContactBehaviours.replacesTouch(entity, player)) {
            vanilla.call(entity, player);
        }
    }

    @WrapOperation(
            method = "interactOn",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;interactLivingEntity(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/InteractionHand;)Lnet/minecraft/world/InteractionResult;")
    )
    private InteractionResult backrooms$useItemOnMutatedCreature(ItemStack held, Player player, LivingEntity creature, InteractionHand hand, Operation<InteractionResult> vanilla) {
        return CreatureUse.resistsShears(creature, held) ? InteractionResult.PASS : vanilla.call(held, player, creature, hand);
    }
}
