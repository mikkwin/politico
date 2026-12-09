package me.user.politico.recipe.model;

import org.bukkit.inventory.ItemStack;

import java.util.List;

public class Recipe {
    private final String recipeId;
    private final String name;
    private final boolean qualitative;
    private final List<ItemStack> catalyst;
    private final List<ItemStack> input;
    private final List<ItemStack> output;

    public Recipe(String recipeId, String name, boolean qualitative, List<ItemStack> catalyst, List<ItemStack> input, List<ItemStack> output) {
        this.recipeId = recipeId;
        this.name = name;
        this.qualitative = qualitative;
        this.catalyst = catalyst;
        this.input = input;
        this.output = output;
    }

    public Recipe(Recipe recipe) {
        this.recipeId = recipe.recipeId;
        this.name = recipe.name;
        this.qualitative = recipe.qualitative;
        this.catalyst = recipe.catalyst;
        this.input = recipe.input;
        this.output = recipe.output;
    }
}
