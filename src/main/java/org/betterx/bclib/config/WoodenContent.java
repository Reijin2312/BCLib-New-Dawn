package org.betterx.bclib.config;

import org.betterx.bclib.furniture.block.AbstractChair;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;

import java.util.List;

public final class WoodenContent {
    private static final List<String> FURNITURE = List.of("_chair", "_taburet", "_bar_stool");
    private static final List<String> UTILITIES = List.of(
            "_trapped_chest", "_chest", "_barrel", "_crafting_table", "_composter", "_ladder", "_bookshelf", "_shelf"
    );

    private WoodenContent() {
    }

    public static boolean visibleInCreative(Item item) {
        return enabled(BuiltInRegistries.ITEM.getKey(item), item);
    }

    public static boolean hasDisabledCategory() {
        return !Configs.MAIN_CONFIG.woodenFurniture()
                || !Configs.MAIN_CONFIG.woodenUtilityBlocks()
                || !Configs.MAIN_CONFIG.vanillaWoodenUtilityBlocks();
    }

    public static boolean generatedRecipeEnabled(ResourceLocation id) {
        if (!isManaged(id) || !hasDisabledCategory()) return true;
        final String path = id.getPath();
        final var outputId = path.startsWith("compat/woodworks/") ? id.withPath(path.substring("compat/woodworks/".length())) : id;
        return BuiltInRegistries.ITEM.getOptional(outputId).map(item -> enabled(outputId, item)).orElse(true);
    }

    private static boolean enabled(ResourceLocation id, Item item) {
        if (!isManaged(id) || !(item instanceof BlockItem blockItem)) return true;

        String path = id.getPath();
        if (blockItem.getBlock() instanceof AbstractChair && FURNITURE.stream().anyMatch(path::endsWith)) {
            return Configs.MAIN_CONFIG.woodenFurniture();
        }
        // Check for planks so similarly named stone or moss blocks stay available.
        for (String suffix : UTILITIES) {
            if (!path.endsWith(suffix)) continue;
            String material = path.substring(0, path.length() - suffix.length());
            if (material.endsWith("_chiseled")) material = material.substring(0, material.length() - "_chiseled".length());
            String planks = material + "_planks";
            if (BuiltInRegistries.BLOCK.containsKey(id.withPath(planks))) {
                return Configs.MAIN_CONFIG.woodenUtilityBlocks();
            }
            if (BuiltInRegistries.BLOCK.containsKey(ResourceLocation.tryParse("minecraft:" + planks))) {
                return Configs.MAIN_CONFIG.woodenUtilityBlocks() && Configs.MAIN_CONFIG.vanillaWoodenUtilityBlocks();
            }
        }
        return true;
    }

    private static boolean isManaged(ResourceLocation id) {
        return id != null && (id.getNamespace().equals("betterend") || id.getNamespace().equals("betternether"));
    }
}
