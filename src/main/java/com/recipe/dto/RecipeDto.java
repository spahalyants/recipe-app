package com.recipe.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class RecipeDto {

    private Long id;

    @NotBlank(message = "Название обязательно")
    @Size(max = 200, message = "Название должно быть не более 200 символов")
    private String title;

    @Size(max = 500, message = "Описание должно быть не более 500 символов")
    private String description;

    @NotBlank(message = "Ингредиенты обязательны")
    private String ingredients;

    @NotBlank(message = "Приготовление обязательно")
    private String instructions;

    @Size(max = 500, message = "Ссылка на изображение должна быть не более 500 символов")
    private String imageUrl;

    private boolean featured;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getIngredients() {
        return ingredients;
    }

    public void setIngredients(String ingredients) {
        this.ingredients = ingredients;
    }

    public String getInstructions() {
        return instructions;
    }

    public void setInstructions(String instructions) {
        this.instructions = instructions;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public boolean isFeatured() {
        return featured;
    }

    public void setFeatured(boolean featured) {
        this.featured = featured;
    }
}
