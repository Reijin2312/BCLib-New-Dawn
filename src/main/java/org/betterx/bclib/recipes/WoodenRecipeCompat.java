package org.betterx.bclib.recipes;

import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

public final class WoodenRecipeCompat {
    private static final Set<String> OVERLAPPING_VARIANTS = Set.of(
            "crimson_chest", "crimson_bookshelf", "crimson_ladder",
            "warped_chest", "warped_bookshelf", "warped_ladder"
    );

    private WoodenRecipeCompat() {
    }

    public static void preferInstalledVariants(RecipeManager manager) {
        Collection<RecipeHolder<?>> recipes = manager.getRecipes();
        Set<String> provided = new HashSet<>();
        for (RecipeHolder<?> recipe : recipes) {
            var id = recipe.id();
            var namespace = id.getNamespace();
            if ((!namespace.equals("woodworks") && !namespace.equals("quark"))
                    || recipe.value().getType() != RecipeType.CRAFTING) continue;

            String recipeName = id.getPath().substring(id.getPath().lastIndexOf('/') + 1);
            if (!OVERLAPPING_VARIANTS.contains(recipeName)) continue;
            var output = BuiltInRegistries.ITEM.getKey(recipe.value().getResultItem(RegistryAccess.EMPTY).getItem());
            if (output.getNamespace().equals(namespace) && output.getPath().equals(recipeName)) {
                provided.add(recipeName);
            }
        }
        if (provided.isEmpty()) return;

        var remaining = recipes.stream().filter(recipe -> {
            var id = recipe.id();
            return !id.getNamespace().equals("betternether")
                    || !provided.contains(id.getPath())
                    || !BuiltInRegistries.ITEM.getKey(recipe.value().getResultItem(RegistryAccess.EMPTY).getItem()).equals(id);
        }).toList();
        if (remaining.size() != recipes.size()) manager.replaceRecipes(remaining);
    }
}
