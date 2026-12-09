package me.user.politico.workshop.model;

import org.bukkit.inventory.ItemStack;
import me.user.politico.recipe.model.Recipe;

import java.util.List;

public class WorkshopRecipeBinding extends Recipe {

    public WorkshopRecipeBinding(Operation operation, int timeSeconds, int actionsRequired, ItemStack tool, Recipe parent) {
        super(parent);

    }

    public WorkshopRecipeBinding(Operation operation, int timeSeconds, int actionsRequired, ItemStack tool, String id, String name, boolean qualitative, List<ItemStack> catalyst, List<ItemStack> input, List<ItemStack> output) {
        super(id, name, qualitative, catalyst, input, output);

    }

}
