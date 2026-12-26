package com.huidu.farmersdelight.recipe;

import org.bukkit.inventory.ItemStack;

import java.util.List;

public record CookingPotRecipe(String id, List<RecipeIngredient> ingredients, ItemStack container,
                               boolean needsContainer, ItemStack result, float experience, int cookTime,
                               String category, int priority, FuzzyRecipeSpec fuzzy,
                               java.util.Map<String, Integer> matchedInputs,
                               List<String> discoveryTags) {
    public CookingPotRecipe(String id, List<RecipeIngredient> ingredients, ItemStack container,
                               boolean needsContainer, ItemStack result, float experience, int cookTime,
                               String category, int priority, FuzzyRecipeSpec fuzzy,
                               java.util.Map<String, Integer> matchedInputs) {
        this(id, ingredients, container, needsContainer, result, experience, cookTime, category, priority,
                fuzzy, matchedInputs, List.of());
    }

    /** Retains the constructor used by existing addons. */
    public CookingPotRecipe(String id, List<RecipeIngredient> ingredients, ItemStack container,
                            boolean needsContainer, ItemStack result, float experience, int cookTime,
                            String category, int priority) {
        this(id, ingredients, container, needsContainer, result, experience, cookTime, category, priority, null, null);
    }

    public CookingPotRecipe(String id, List<RecipeIngredient> ingredients, ItemStack container,
                            boolean needsContainer, ItemStack result, float experience, int cookTime,
                            String category, int priority, FuzzyRecipeSpec fuzzy) {
        this(id, ingredients, container, needsContainer, result, experience, cookTime, category, priority, fuzzy, null);
    }

    public CookingPotRecipe {
        discoveryTags = List.copyOf(discoveryTags);
        if (matchedInputs != null) matchedInputs = java.util.Map.copyOf(matchedInputs);
        ingredients = ingredients == null ? List.of() : List.copyOf(ingredients);
        container = cloneOrNull(container);
        result = cloneOrNull(result);
    }

    public boolean isFuzzy() { return fuzzy != null; }

    @Override public ItemStack result() { return cloneOrNull(result); }
    @Override public ItemStack container() { return cloneOrNull(container); }

    public String getId() {
        return id;
    }

    public List<RecipeIngredient> getIngredients() {
        return List.copyOf(ingredients);
    }

    public ItemStack getContainer() {
        return cloneOrNull(container);
    }

    public boolean getNeedsContainer() {
        return needsContainer;
    }

    public ItemStack getResult() {
        return cloneOrNull(result);
    }

    public float getExperience() {
        return experience;
    }

    public int getCookTime() {
        return cookTime;
    }

    public String getCategory() {
        return category;
    }

    public int getPriority() {
        return priority;
    }

    private static ItemStack cloneOrNull(ItemStack stack) {
        return stack == null ? null : stack.clone();
    }
}

