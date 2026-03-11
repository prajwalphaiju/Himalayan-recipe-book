package com.example.himalayanrecipebook;

public class Recipe {
    private String name;
    private int imageResId = -1;
    private String imagePath = null;
    private String description;
    private String ingredients;
    private String steps;

    // For default (built-in) recipes
    public Recipe(String name, int imageResId, String description, String ingredients, String steps) {
        this.name = name;
        this.imageResId = imageResId;
        this.description = description;
        this.ingredients = ingredients;
        this.steps = steps;
    }

    // For user-added recipes
    public Recipe(String name, String imagePath, String description, String ingredients, String steps) {
        this.name = name;
        this.imagePath = imagePath;
        this.description = description;
        this.ingredients = ingredients;
        this.steps = steps;
    }

    // Getters
    public String getName() { return name; }
    public int getImageResId() { return imageResId; }
    public String getImagePath() { return imagePath; }
    public String getDescription() { return description; }
    public String getIngredients() { return ingredients; }
    public String getSteps() { return steps; }

    public boolean isUserAdded() {
        return imagePath != null;
    }
}
