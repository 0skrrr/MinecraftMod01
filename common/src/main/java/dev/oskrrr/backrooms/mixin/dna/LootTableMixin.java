package dev.oskrrr.backrooms.mixin.dna;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import dev.oskrrr.backrooms.features.dna.GiftBehaviours;
import dev.oskrrr.backrooms.features.dna.LevelDna;
import dev.oskrrr.backrooms.features.dna.LootVersions;
import dev.oskrrr.backrooms.features.dna.Version;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.List;
import java.util.function.Consumer;

@Mixin(LootTable.class)
public class LootTableMixin {
    @ModifyReturnValue(method = "createStackSplitter", at = @At("RETURN"))
    private static Consumer<ItemStack> backrooms$giveVersions(Consumer<ItemStack> splitter, @Local(argsOnly = true) ServerLevel level) {
        LevelDna dna = LevelDna.of(level);
        return dna.isMutated() ? stack -> splitter.accept(dna.items().foundHere(stack)) : splitter;
    }

    @ModifyVariable(
            method = "getRandomItemsRaw(Lnet/minecraft/world/level/storage/loot/LootContext;Ljava/util/function/Consumer;)V",
            at = @At("HEAD"),
            argsOnly = true
    )
    private Consumer<ItemStack> backrooms$keepBroughtVersion(Consumer<ItemStack> output, @Local(argsOnly = true) LootContext context) {
        Version brought = LootVersions.broughtInto(context);
        return brought == null ? output : stack -> output.accept(LevelDna.of(context.getLevel()).items().droppedBy(brought, stack));
    }

    @ModifyExpressionValue(
            method = "getRandomItemsRaw(Lnet/minecraft/world/level/storage/loot/LootContext;Ljava/util/function/Consumer;)V",
            at = @At(value = "FIELD", target = "Lnet/minecraft/world/level/storage/loot/LootTable;pools:Ljava/util/List;")
    )
    private List<LootPool> backrooms$giveMutatedGifts(List<LootPool> vanilla, @Local(argsOnly = true) LootContext context) {
        return GiftBehaviours.poolsOf((LootTable) (Object) this, context, vanilla);
    }
}
