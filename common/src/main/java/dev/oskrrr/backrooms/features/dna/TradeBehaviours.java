package dev.oskrrr.backrooms.features.dna;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.TradeSet;

import java.util.List;

public final class TradeBehaviours {
    private TradeBehaviours() {
    }

    public static TradeSet stockOf(AbstractVillager trader, ResourceKey<TradeSet> key, TradeSet vanilla) {
        Version version = EntityVersions.of(trader);
        return version.equals(Version.VANILLA)
                ? vanilla
                : LevelDna.of(trader.level()).trades(trader.registryAccess()).stockIn(version, key, vanilla);
    }

    public static void giveVersion(AbstractVillager trader, List<MerchantOffer> offers) {
        Version version = EntityVersions.of(trader);
        if (version.equals(Version.VANILLA)) {
            return;
        }
        LayerItems items = LevelDna.of(trader.level()).items();
        offers.forEach(offer -> items.crafted(offer.getResult(), version));
    }
}
