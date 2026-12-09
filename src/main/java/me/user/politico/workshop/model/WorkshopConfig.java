package me.user.politico.workshop.model;

import me.user.politico.recipe.model.RecipeConfig;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public record WorkshopConfig(Material workshopBlock, List<Workshop> workshops) {

    public WorkshopConfig {
        Objects.requireNonNull(workshopBlock, "workshopBlock cannot be null");
        workshops = List.copyOf(workshops);
    }

    public static WorkshopConfig loadFromConfigs(FileConfiguration config, RecipeConfig recipeConfig) throws NullPointerException {
        Objects.requireNonNull(config, "config cannot be null");
        String primaryBlockName = config.getString("workshopBlock");

        if (primaryBlockName == null) {
            throw new IllegalArgumentException("workshopBlock cannot be null");
        }

        Material workshopBlock = Material.getMaterial(primaryBlockName);

        List<Workshop> workshop = new ArrayList<>();

        ConfigurationSection section = config.getConfigurationSection("workshops");

        if (section == null) {
            throw new IllegalArgumentException("workshops section cannot be null");
        }

        section.getKeys(false).forEach(key -> {

            List<WorkshopRecipeBinding> recipes = new ArrayList<>();

            ConfigurationSection recipesSection = section.getConfigurationSection(key + ".recipes");

            if (recipesSection != null) {
                recipesSection.getKeys(false).forEach(recipeKey -> {
                    recipes.add(new WorkshopRecipeBinding(
                            Operation.valueOf(recipesSection.getString(recipeKey + ".operation")),
                            recipesSection.contains(recipeKey + ".time") ? recipesSection.getInt(recipeKey + ".time") : 0,
                            recipesSection.contains(recipeKey + ".actions_required") ? recipesSection.getInt(recipeKey + ".actions_required") : 0,
                            recipesSection.contains(recipeKey + ".tool") ?
                                    ItemStack.of(Objects.requireNonNull(
                                            Material.getMaterial(Objects.requireNonNull(recipesSection.getString(recipeKey + ".tool")))
                                    )) : null,
                            recipeConfig.recipes().get(recipeKey)
                            ));
                });
            }


            workshop.add(new Workshop(
                    section.getString(key + ".display_name"),
                    section.getString(key + ".structure"),
                    InputType.valueOf(section.getString(key + ".input_type")),
                    recipes
            ));
        });

        return new WorkshopConfig(workshopBlock, workshop);
    }
}
