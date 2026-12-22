package dev.oskrrr.backrooms.mixin.dna;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import dev.oskrrr.backrooms.features.dna.LevelDna;
import dev.oskrrr.backrooms.features.dna.Version;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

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
    private Consumer<ItemStack> backrooms$keepVersionOfBrokenBlock(Consumer<ItemStack> output, @Local(argsOnly = true) LootContext context) {
        Vec3 origin = context.getOptionalParameter(LootContextParams.ORIGIN);
        if (origin == null || !context.hasParameter(LootContextParams.BLOCK_STATE)) {
            return output;
        }
        LevelDna dna = LevelDna.of(context.getLevel());
        Version note = dna.noteForDropsAt(BlockPos.containing(origin));
        return note == null ? output : stack -> output.accept(dna.items().droppedBy(note, stack));
    }
}
