package dev.oskrrr.backrooms.mixin.dna.client;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.oskrrr.backrooms.features.dna.client.CreatureLooks;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.EquipmentLayerRenderer;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.EquipmentAsset;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(EquipmentLayerRenderer.class)
public class EquipmentLayerRendererMixin {
    @WrapMethod(
            method = "renderLayers(Lnet/minecraft/client/resources/model/EquipmentClientInfo$LayerType;Lnet/minecraft/resources/ResourceKey;Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lnet/minecraft/world/item/ItemStack;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/resources/Identifier;II)I"
    )
    private <S> int backrooms$paintWornItem(
            EquipmentClientInfo.LayerType layerType,
            ResourceKey<EquipmentAsset> asset,
            Model<? super S> model,
            S state,
            ItemStack item,
            PoseStack poseStack,
            SubmitNodeCollector collector,
            int lightCoords,
            @Nullable Identifier playerTexture,
            int outlineColor,
            int order,
            Operation<Integer> vanilla
    ) {
        return CreatureLooks.drawWorn(item, () -> vanilla.call(
                layerType, asset, model, state, item, poseStack, collector, lightCoords, playerTexture, outlineColor, order));
    }
}
