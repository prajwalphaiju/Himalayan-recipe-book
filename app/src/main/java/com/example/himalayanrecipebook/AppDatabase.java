package com.example.himalayanrecipebook;

import androidx.room.Database;
import androidx.room.RoomDatabase;

@Database(entities = {RecipeEntity.class, UserEntity.class}, version = 3)
public abstract class AppDatabase extends RoomDatabase {
    public abstract RecipeDao recipeDao();
    public abstract UserDao userDao();
}
