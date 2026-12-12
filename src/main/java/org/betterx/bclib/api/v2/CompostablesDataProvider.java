package org.betterx.bclib.api.v2;

import org.betterx.bclib.behaviours.interfaces.BehaviourCompostable;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.data.DataMapProvider;
import net.neoforged.neoforge.registries.datamaps.builtin.Compostable;
import net.neoforged.neoforge.registries.datamaps.builtin.NeoForgeDataMaps;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;

public final class CompostablesDataProvider extends DataMapProvider {
    private final Supplier<List<Block>> blocks;
    private final Supplier<List<Item>> foods;

    public CompostablesDataProvider(
            PackOutput output, CompletableFuture<HolderLookup.Provider> registries,
            Supplier<List<Block>> blocks, Supplier<List<Item>> foods
    ) {
        super(output, registries);
        this.blocks = blocks;
        this.foods = foods;
    }

    @Override
    protected void gather() {
        var entries = builder(NeoForgeDataMaps.COMPOSTABLES);
        for (Block block : blocks.get()) {
            if (block instanceof BehaviourCompostable compostable && block.asItem() != Items.AIR) {
                entries.add(BuiltInRegistries.ITEM.getKey(block.asItem()),
                        new Compostable(compostable.compostingChance()), false);
            }
        }
        for (Item item : foods.get()) {
            var food = item.components().get(DataComponents.FOOD);
            if (food != null) {
                float chance = Math.min(1.0F, food.nutrition() * food.saturation() * 0.18F);
                if (chance > 0) {
                    entries.add(BuiltInRegistries.ITEM.getKey(item), new Compostable(chance), false);
                }
            }
        }
    }
}
