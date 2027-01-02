package org.betterx.bclib.client.models;

import org.betterx.bclib.BCLib;
import org.betterx.bclib.interfaces.ItemModelProvider;
import org.betterx.bclib.interfaces.RuntimeBlockModelProvider;
import org.betterx.bclib.models.RecordItemModelProvider;

import net.minecraft.client.renderer.block.model.BlockModel;
import net.minecraft.client.renderer.block.model.BlockStateModel;
import net.minecraft.client.renderer.block.model.multipart.MultiPartModel;
import net.minecraft.client.renderer.item.ClientItem;
import net.minecraft.client.renderer.item.BlockModelWrapper;
import net.minecraft.client.resources.model.BlockStateModelLoader;
import net.minecraft.client.resources.model.ClientItemInfoLoader;
import net.minecraft.client.resources.model.UnbakedModel;
import java.util.HashMap;
import java.util.IdentityHashMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Maps;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class CustomModelBakery {
    private record StateModelPair(BlockState state, BlockStateModel.UnbakedRoot model) {
    }

    private final Map<Identifier, UnbakedModel> models = Maps.newConcurrentMap();
    private final Map<Identifier, BlockStateModel.UnbakedRoot> blockStateModels = Maps.newConcurrentMap();
    private final Map<Block, List<StateModelPair>> blockModels = Maps.newConcurrentMap();

    public UnbakedModel getBlockModel(Identifier location) {
        return models.get(location);
    }

    public BlockStateModel.UnbakedRoot getBlockStateModel(Identifier location) {
        return blockStateModels.get(location);
    }

    public UnbakedModel getItemModel(Identifier location) {
        return models.get(location.getPath().startsWith("item/") ? location : location.withPrefix("item/"));
    }

    private final Map<Identifier, ClientItem> items = new HashMap<>();

    public Map<Identifier, UnbakedModel> withGeneratedModels(Map<Identifier, UnbakedModel> loaded) {
        if (models.isEmpty()) return loaded;
        var result = new HashMap<>(loaded);
        models.forEach(result::putIfAbsent);
        return result;
    }

    public BlockStateModelLoader.LoadedModels withGeneratedStates(BlockStateModelLoader.LoadedModels loaded) {
        if (blockModels.isEmpty()) return loaded;
        var result = new IdentityHashMap<>(loaded.models());
        blockModels.values().forEach(variants -> variants.forEach(pair -> result.putIfAbsent(pair.state(), pair.model())));
        return new BlockStateModelLoader.LoadedModels(result);
    }

    public ClientItemInfoLoader.LoadedClientInfos withGeneratedItems(ClientItemInfoLoader.LoadedClientInfos loaded) {
        if (items.isEmpty()) return loaded;
        var result = new HashMap<>(loaded.contents());
        items.forEach(result::putIfAbsent);
        return new ClientItemInfoLoader.LoadedClientInfos(result);
    }

    public void loadCustomModels(ResourceManager resourceManager) {
        models.clear();
        blockModels.clear();
        blockStateModels.clear();
        items.clear();
        BuiltInRegistries.BLOCK.stream()
                               .filter(block -> block instanceof RuntimeBlockModelProvider)
                               .forEach(block -> {
                                   Identifier blockID = BuiltInRegistries.BLOCK.getKey(block);
                                   if (blockID == null) {
                                       BCLib.LOGGER.warn("Skip runtime block model: missing registry key for {}", block);
                                       return;
                                   }
                                   try {
                                       Identifier storageID = Identifier.fromNamespaceAndPath(
                                               blockID.getNamespace(),
                                               "blockstates/" + blockID.getPath() + ".json"
                                       );
                                       if (resourceManager.getResource(storageID).isEmpty()) {
                                           addBlockModel(blockID, block);
                                       }
                                       if (block.asItem() != net.minecraft.world.item.Items.AIR) {
                                           addItemModel(resourceManager, BuiltInRegistries.ITEM.getKey(block.asItem()), (ItemModelProvider) block);
                                       }
                                   } catch (RuntimeException ex) {
                                       BCLib.LOGGER.error("Failed to build runtime block model for {}", blockID, ex);
                                   }
                               });

        BuiltInRegistries.ITEM.stream()
                              .filter(item -> item instanceof ItemModelProvider || RecordItemModelProvider.has(item))
                              .forEach(item -> {
                                  Identifier registryID = BuiltInRegistries.ITEM.getKey(item);
                                  if (registryID == null) {
                                      BCLib.LOGGER.warn("Skip runtime item model: missing registry key for {}", item);
                                      return;
                                  }
                                  try {
                                      final ItemModelProvider provider = (item instanceof ItemModelProvider)
                                              ? (ItemModelProvider) item
                                              : RecordItemModelProvider.get(item);
                                      if (provider == null) {
                                          BCLib.LOGGER.warn("Skip runtime item model: missing provider for {}", registryID);
                                          return;
                                      }

                                      addItemModel(resourceManager, registryID, provider);
                                  } catch (RuntimeException ex) {
                                      BCLib.LOGGER.error("Failed to build runtime item model for {}", registryID, ex);
                                  }
                              });
    }

    private void addBlockModel(Identifier blockID, Block block) {
        RuntimeBlockModelProvider provider = (RuntimeBlockModelProvider) block;
        ImmutableList<BlockState> states = block.getStateDefinition().getPossibleStates();
        BlockState defaultState = block.defaultBlockState();

        Identifier defaultStateID = blockID;
        Object defaultModelObj = provider.getModelVariant(defaultStateID, defaultState, models);
        if (!(defaultModelObj instanceof BlockStateModel.UnbakedRoot defaultModel)) {
            BCLib.LOGGER.warn("Skip runtime block model: invalid default model type for {}", blockID);
            return;
        }
        if (defaultModel == null) {
            BCLib.LOGGER.warn("Skip runtime block model: missing default model for {}", blockID);
            return;
        }

        List<StateModelPair> stateModels = new ArrayList<>(states.size());
        if (defaultModel instanceof MultiPartModel.Unbaked) {
            states.forEach(blockState -> {
                Identifier stateKey = stateKey(blockID, blockState);
                blockStateModels.put(stateKey, defaultModel);
                stateModels.add(new StateModelPair(blockState, defaultModel));
            });
        } else {
            states.forEach(blockState -> {
                Identifier stateID = blockID;
                BlockStateModel.UnbakedRoot model = defaultModel;
                if (!blockState.equals(defaultState)) {
                    Object modelObj = provider.getModelVariant(stateID, blockState, models);
                    if (modelObj instanceof BlockStateModel.UnbakedRoot unbakedModel) {
                        model = unbakedModel;
                    }
                }
                if (model == null) {
                    BCLib.LOGGER.warn("Skip runtime block model: missing model for {} {}", blockID, blockState);
                    model = defaultModel;
                }
                blockStateModels.put(stateKey(blockID, blockState), model);
                stateModels.add(new StateModelPair(blockState, model));
            });
        }
        blockModels.put(block, stateModels);
    }

    private void addItemModel(ResourceManager resources, Identifier id, ItemModelProvider provider) {
        if (items.containsKey(id) || resources.getResource(id.withPrefix("items/").withSuffix(".json")).isPresent()) return;
        Identifier location = id.withPrefix("item/");
        if (resources.getResource(location.withPrefix("models/").withSuffix(".json")).isEmpty()) {
            if (!(provider.getItemModel(id) instanceof UnbakedModel model)) return;
            models.put(location, model);
        }
        var root = new BlockModelWrapper.Unbaked(location, List.of());
        items.put(id, new ClientItem(root, ClientItem.Properties.DEFAULT, null));
    }

    private static Identifier stateKey(Identifier blockId, BlockState blockState) {
        return Identifier.fromNamespaceAndPath(
                blockId.getNamespace(),
                "runtime_blockstates/" + blockId.getPath() + "_" + Integer.toUnsignedString(blockState.hashCode(), 16)
        );
    }
}
