package org.betterx.bclib.mixin.client;

import org.betterx.bclib.client.BCLibClient;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.resources.model.BlockStateModelLoader;
import net.minecraft.client.resources.model.ClientItemInfoLoader;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import java.util.Map;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

@Mixin(value = net.minecraft.client.resources.model.ModelManager.class)
public class ModelManagerMixin {
    @Inject(method = "reload", at = @At("HEAD"))
    private void bclib_loadCustomModels(
            PreparableReloadListener.SharedState sharedState,
            Executor executor,
            PreparableReloadListener.PreparationBarrier preparationBarrier,
            Executor executor2,
            CallbackInfoReturnable<CompletableFuture<Void>> cir
    ) {
        BCLibClient.lazyModelbakery().loadCustomModels(sharedState.resourceManager());
    }

    @ModifyExpressionValue(method = "reload", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/resources/model/ModelManager;loadBlockModels(Lnet/minecraft/server/packs/resources/ResourceManager;Ljava/util/concurrent/Executor;)Ljava/util/concurrent/CompletableFuture;"))
    private CompletableFuture<Map<Identifier, UnbakedModel>> bclib_addModels(CompletableFuture<Map<Identifier, UnbakedModel>> loaded) {
        return loaded.thenApply(BCLibClient.lazyModelbakery()::withGeneratedModels);
    }

    @ModifyExpressionValue(method = "reload", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/resources/model/BlockStateModelLoader;loadBlockStates(Lnet/minecraft/server/packs/resources/ResourceManager;Ljava/util/concurrent/Executor;)Ljava/util/concurrent/CompletableFuture;"))
    private CompletableFuture<BlockStateModelLoader.LoadedModels> bclib_addStates(CompletableFuture<BlockStateModelLoader.LoadedModels> loaded) {
        return loaded.thenApply(BCLibClient.lazyModelbakery()::withGeneratedStates);
    }

    @ModifyExpressionValue(method = "reload", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/resources/model/ClientItemInfoLoader;scheduleLoad(Lnet/minecraft/server/packs/resources/ResourceManager;Ljava/util/concurrent/Executor;)Ljava/util/concurrent/CompletableFuture;"))
    private CompletableFuture<ClientItemInfoLoader.LoadedClientInfos> bclib_addItems(CompletableFuture<ClientItemInfoLoader.LoadedClientInfos> loaded) {
        return loaded.thenApply(BCLibClient.lazyModelbakery()::withGeneratedItems);
    }
}
