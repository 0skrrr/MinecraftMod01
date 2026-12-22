package dev.oskrrr.backrooms.mixin.dna;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.oskrrr.backrooms.features.dna.ItemVersions;
import dev.oskrrr.backrooms.features.dna.RecipeVersionSource;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.StonecutterMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.StonecutterRecipe;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Optional;

@Mixin(StonecutterMenu.class)
public class StonecutterMenuMixin {
    @Shadow
    @Final
    private Level level;

    @Shadow
    @Final
    Slot inputSlot;

    @Shadow
    private ItemStack input;

    @ModifyExpressionValue(
            method = "setupResultSlot",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/crafting/SelectableRecipe;recipe()Ljava/util/Optional;")
    )
    private Optional<RecipeHolder<StonecutterRecipe>> backrooms$followIngredient(Optional<RecipeHolder<StonecutterRecipe>> recipe) {
        return level.recipeAccess() instanceof RecipeVersionSource source
                ? recipe.map(vanilla -> source.backrooms$recipeVersions(level).versionFor(inputSlot.getItem(), vanilla, level))
                : recipe;
    }

    @ModifyExpressionValue(
            method = "slotsChanged",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;is(Lnet/minecraft/world/item/Item;)Z")
    )
    private boolean backrooms$noticeOtherVersion(boolean isSameItem, Container container) {
        return isSameItem && ItemVersions.of(inputSlot.getItem()).equals(ItemVersions.of(input));
    }
}
