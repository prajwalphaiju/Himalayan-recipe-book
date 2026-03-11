package com.example.himalayanrecipebook;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.room.Room;

import java.util.ArrayList;
import java.util.List;

public class ProfileFragment extends Fragment {

    private AppDatabase db;
    private SharedPreferences prefs;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        TextView txtWelcome = view.findViewById(R.id.txtWelcome);
        Button btnLogout = view.findViewById(R.id.btnLogout);
        RecyclerView recyclerView = view.findViewById(R.id.recyclerViewUserRecipes);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        prefs = getContext().getSharedPreferences("user", Context.MODE_PRIVATE);
        boolean isLoggedIn = prefs.getBoolean("isLoggedIn", false);

        if (isLoggedIn) {
            String username = prefs.getString("username", "User");
            int userId = prefs.getInt("userId", -1);
            txtWelcome.setText("Welcome, " + username + "!");

            btnLogout.setVisibility(View.VISIBLE);

            db = Room.databaseBuilder(getContext(), AppDatabase.class, "recipe_book_db")
                    .fallbackToDestructiveMigration()
                    .allowMainThreadQueries()
                    .build();

            List<RecipeEntity> recipeEntities = db.recipeDao().getRecipesByUserId(userId);
            List<Recipe> recipes = new ArrayList<>();
            for (RecipeEntity entity : recipeEntities) {
                recipes.add(new Recipe(
                        entity.name,
                        entity.imagePath,
                        entity.description,
                        entity.ingredients,
                        entity.steps
                ));
            }

            RecipeAdapter adapter = new RecipeAdapter(getContext(), recipes);
            recyclerView.setAdapter(adapter);

        } else {
            txtWelcome.setText("You are not logged in.");
            btnLogout.setVisibility(View.GONE);
        }

        btnLogout.setOnClickListener(v -> {
            prefs.edit().clear().apply();
            Toast.makeText(getContext(), "Logged out", Toast.LENGTH_SHORT).show();
            getActivity().recreate(); // Restart activity to refresh UI
        });

        return view;
    }
}
