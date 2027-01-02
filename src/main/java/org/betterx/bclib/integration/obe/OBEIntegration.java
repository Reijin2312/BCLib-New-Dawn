package org.betterx.bclib.integration.obe;

import org.betterx.bclib.BCLib;
import org.betterx.bclib.registry.BaseBlockEntities;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;

import java.lang.reflect.Method;
import java.util.function.Function;

/** Client-only integration for Optimised Block Entities. */
public final class OBEIntegration {
    private OBEIntegration() {
    }

    public static void register() {
        try {
            Class<?> api = Class.forName("fr.madu59.obe.client.api.registry.RegistryApi");
            Method registerChest = api.getMethod("registerBlockEntityType", String.class, BlockEntityType[].class);
            Method materialProvider = findLegacyMaterialProvider(api);
            api.getMethod("runWhenReady", Runnable.class).invoke(null, (Runnable) () -> {
                try {
                    if (materialProvider != null) {
                        materialProvider.invoke(null, BaseBlockEntities.CHEST,
                                (Function<BlockState, ResourceLocation>) OBEIntegration::getChestTexture);
                    }
                    registerChest.invoke(null, "chest", new BlockEntityType<?>[]{BaseBlockEntities.CHEST});
                } catch (ReflectiveOperationException | LinkageError | RuntimeException error) {
                    logFailure(error);
                }
            });
        } catch (ReflectiveOperationException | LinkageError | RuntimeException error) {
            logFailure(error);
        }
    }

    private static Method findLegacyMaterialProvider(Class<?> api) throws NoSuchMethodException {
        try {
            return api.getMethod("registerMaterialProvider", BlockEntityType.class, Function.class);
        } catch (NoSuchMethodException ignored) {
            // OBE 2 bakes the chest renderer itself and only needs the type registration.
            api.getMethod("registerModelKey", Function.class, BlockEntityType[].class);
            return null;
        }
    }

    private static void logFailure(Throwable error) {
        BCLib.LOGGER.warn("Could not register BetterX chest rendering with Optimised Block Entities", error);
    }

    private static ResourceLocation getChestTexture(BlockState state) {
        ResourceLocation blockId = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        ChestType chestType = state.hasProperty(ChestBlock.TYPE)
                ? state.getValue(ChestBlock.TYPE)
                : ChestType.SINGLE;
        String suffix = switch (chestType) {
            case LEFT -> "_left";
            case RIGHT -> "_right";
            case SINGLE -> "";
        };

        return ResourceLocation.fromNamespaceAndPath(
                blockId.getNamespace(),
                "entity/chest/" + blockId.getPath() + suffix
        );
    }
}
