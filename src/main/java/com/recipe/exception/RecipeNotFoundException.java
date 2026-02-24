package com.recipe.exception;

public class RecipeNotFoundException extends RuntimeException {

    private final Long recipeId;

    public RecipeNotFoundException(Long id) {
        super("Рецепт с ID " + id + " не найден");
        this.recipeId = id;
    }

    public Long getRecipeId() {
        return recipeId;
    }
}
