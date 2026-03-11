package com.example.himalayanrecipebook;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface RecipeDao {
    @Insert
    void insertRecipe(RecipeEntity recipe);

    @Query("SELECT * FROM recipes")
    List<RecipeEntity> getAllRecipes();

    @Query("SELECT * FROM recipes WHERE name LIKE :searchQuery")
    List<RecipeEntity> searchRecipes(String searchQuery);

    @Query("SELECT * FROM recipes WHERE id = :id")
    RecipeEntity getRecipeById(int id);

    // ✅ New method to get recipes added by a specific user
    @Query("SELECT * FROM recipes WHERE user_id = :userId")
    List<RecipeEntity> getRecipesByUserId(int userId);
}
