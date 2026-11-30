package org.betterx.bclib.registry;

import org.betterx.bclib.BCLib;
import org.betterx.bclib.client.render.BoatModelManager;
import org.betterx.bclib.client.render.BaseChestBlockEntityRenderer;
import org.betterx.bclib.furniture.renderer.RenderChair;
import org.betterx.bclib.items.boat.BoatTypeOverride;

import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.model.object.boat.BoatModel;
import net.minecraft.client.model.object.boat.RaftModel;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

@EventBusSubscriber(modid = BCLib.MOD_ID, value = Dist.CLIENT)
public class BaseBlockEntityRenders {
    @SubscribeEvent
    public static void registerRenderers(RegisterEvent event) {
        // Boat renderer override still rides through mixins; chest/chair can use direct registrations.
        if (event.getRegistryKey().equals(ClientRegistries.BLOCK_ENTITY_RENDERER) && BaseBlockEntities.CHEST != null) {
            registerBlockEntityRenderer(event, BaseBlockEntities.CHEST, BaseChestBlockEntityRenderer::new);
        }
        if (event.getRegistryKey().equals(ClientRegistries.ENTITY_RENDERER) && BaseBlockEntities.CHAIR != null) {
            registerEntityRenderer(event, BaseBlockEntities.CHAIR, RenderChair::new);
        }
    }

    public static <E extends Entity> void registerEntityRenderer(
            RegisterEvent event, EntityType<? extends E> type, EntityRendererProvider<E> provider
    ) {
        event.register(ClientRegistries.ENTITY_RENDERER, BuiltInRegistries.ENTITY_TYPE.getKey(type), () -> provider);
    }

    public static <B extends BlockEntity, S extends BlockEntityRenderState> void registerBlockEntityRenderer(
            RegisterEvent event, BlockEntityType<? extends B> type, BlockEntityRendererProvider<B, S> provider
    ) {
        event.register(ClientRegistries.BLOCK_ENTITY_RENDERER,
                BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(type), () -> provider);
    }

    @SubscribeEvent
    public static void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        LayerDefinition boatModel = BoatModel.createBoatModel();
        LayerDefinition chestBoatModel = BoatModel.createChestBoatModel();
        LayerDefinition raftModel = RaftModel.createRaftModel();
        LayerDefinition chestRaftModel = RaftModel.createChestRaftModel();

        BoatTypeOverride.values().forEach(type -> {
            event.registerLayerDefinition(BoatModelManager.boatLayer(type), () -> type.isRaft ? raftModel : boatModel);
            event.registerLayerDefinition(
                    BoatModelManager.chestBoatLayer(type),
                    () -> type.isRaft ? chestRaftModel : chestBoatModel
            );
        });
    }
}
