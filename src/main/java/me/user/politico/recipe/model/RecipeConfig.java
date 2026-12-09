package me.user.politico.recipe.model;

import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.inventory.ItemStack;

import java.util.*;

public record RecipeConfig(Map<String,Recipe> recipes) {
    public RecipeConfig {
        Objects.requireNonNull(recipes, "recipes cannot be null");
        recipes = Map.copyOf(recipes);
    }

    public static RecipeConfig loadFromConfig(FileConfiguration config) throws NullPointerException {
        Objects.requireNonNull(config, "config cannot be null");

        ConfigurationSection recipesSection = config.getConfigurationSection("recipes");

        if (recipesSection == null) {
            throw new NullPointerException("section cannot be null");
        }

        Map<String, Recipe> recipes = new LinkedHashMap<>();

        for (String recipeId : recipesSection.getKeys(false)) {
            ConfigurationSection recipeSection = recipesSection.getConfigurationSection(recipeId);

            if (recipeSection == null) {
                throw new NullPointerException("section cannot be null");
            }

            recipes.put(
                    recipeId.toLowerCase(),
                    new Recipe(
                            recipeId,
                            recipeSection.getString("name"),
                            recipeSection.getBoolean("qualitative"),
                            mapItems(recipeSection.getMapList("catalysts")),
                            mapItems(recipeSection.getMapList("input")),
                            mapItems(recipeSection.getMapList("output"))
                    )
            );
        }

        return new RecipeConfig(recipes);
    }

    private static ItemStack mapItem(String material, int amount) {
        Objects.requireNonNull(material, "material cannot be null");
        Material mat = Material.getMaterial(material);
        Objects.requireNonNull(mat, "material cannot be null");
        return new ItemStack(mat, amount);
    }

    private static List<ItemStack> mapItems(List<Map<?, ?>> itemList) {
        List<ItemStack> items = new LinkedList<>();

        for (Map<?, ?> item : itemList) {
            String materialString = (String) item.get("type");
            int amount =  (Integer) item.get("amount");
            ItemStack finalItem = mapItem(materialString, amount);
            items.add(finalItem);
        }

        return items;
    }
}
