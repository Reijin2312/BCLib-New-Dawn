package org.betterx.bclib.mixin.client;

import org.betterx.bclib.client.BCLibClient;

import net.minecraft.client.resources.model.BlockStateModelLoader;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.BiConsumer;

@Mixin(BlockStateModelLoader.class)
abstract class BlockStateModelLoaderMixin {
    @Shadow @Final private BiConsumer<ModelResourceLocation, UnbakedModel> discoveredModelOutput;

    @Inject(method = "loadBlockStateDefinitions", at = @At("HEAD"), cancellable = true)
    private void bclib_loadVariants(ResourceLocation id, StateDefinition<Block, BlockState> definition, CallbackInfo ci) {
        if (BCLibClient.lazyModelbakery().emitBlockStates(definition.getOwner(), discoveredModelOutput)) {
            ci.cancel();
        }
    }
}
