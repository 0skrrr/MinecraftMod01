package dev.oskrrr.backrooms.mixin.dna;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.oskrrr.backrooms.features.dna.TradeBehaviours;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.item.trading.TradeSet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Optional;

@Mixin(AbstractVillager.class)
public class AbstractVillagerMixin {
    @ModifyExpressionValue(
            method = "addOffersFromTradeSet",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/core/Registry;getOptional(Lnet/minecraft/resources/ResourceKey;)Ljava/util/Optional;")
    )
    private Optional<TradeSet> backrooms$useMutatedTrades(Optional<TradeSet> vanilla, @Local(argsOnly = true) ResourceKey<TradeSet> key) {
        return vanilla.map(stock -> TradeBehaviours.stockOf((AbstractVillager) (Object) this, key, stock));
    }

    @WrapMethod(method = "addOffersFromTradeSet")
    private void backrooms$giveVersionToGoods(ServerLevel level, MerchantOffers offers, ResourceKey<TradeSet> key, Operation<Void> vanilla) {
        int known = offers.size();
        vanilla.call(level, offers, key);
        TradeBehaviours.giveVersion((AbstractVillager) (Object) this, offers.subList(known, offers.size()));
    }
}
