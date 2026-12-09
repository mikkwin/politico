package me.user.politico.workshop.model;

import java.util.List;
import java.util.Objects;

public record Workshop(String displayName, String structurePath, InputType inputType, List<WorkshopRecipeBinding> recipes) {

    public Workshop {
        Objects.requireNonNull(recipes, "Recipes cannot be null");
    }


}
