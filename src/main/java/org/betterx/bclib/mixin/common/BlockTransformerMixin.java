package org.betterx.bclib.mixin.common;

import org.betterx.bclib.api.v2.ToolBlockTransformers;

import net.minecraft.core.component.BlockTransformer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.context.UseOnContext;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

@Mixin(BlockTransformer.class)
public abstract class BlockTransformerMixin {
    @ModifyExpressionValue(
            method = {
                    "transformBlock(Lnet/minecraft/world/item/context/UseOnContext;)Lnet/minecraft/world/InteractionResult;",
                    "transformBlock(Lnet/minecraft/world/item/context/UseOnContext;Lnet/minecraft/core/Holder;)Lnet/minecraft/world/InteractionResult;"
            },
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/core/component/BlockTransformer;transforms:Ljava/util/List;"
            ),
            allow = 1,
            remap = false
    )
    private List<BlockTransformer.BlockTransformData> bclib_appendToolTransforms(
            List<BlockTransformer.BlockTransformData> original,
            UseOnContext context
    ) {
        return ToolBlockTransformers.appendTo(
                context.getItemInHand().get(DataComponents.BLOCK_TRANSFORMER),
                original
        );
    }
}
