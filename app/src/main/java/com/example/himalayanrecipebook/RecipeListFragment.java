package com.example.himalayanrecipebook;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.SearchView;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.room.Room;
import java.util.ArrayList;
import java.util.List;

public class RecipeListFragment extends Fragment {
    private RecyclerView recyclerView;
    private SearchView searchView;
    private RecipeAdapter adapter;
    private List<Recipe> combinedRecipeList;
    private AppDatabase db;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_recipe_list, container, false);

        recyclerView = view.findViewById(R.id.recyclerViewRecipes);
        searchView = view.findViewById(R.id.searchView);

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        db = Room.databaseBuilder(getContext(), AppDatabase.class, "recipe_book_db")
                .fallbackToDestructiveMigration()
                .allowMainThreadQueries()
                .build();

        loadAllRecipes("");

        // Focus keyboard when clicking search bar
        searchView.setIconified(false);
        searchView.setOnQueryTextFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) {
                searchView.postDelayed(() -> {
                    searchView.requestFocusFromTouch();
                    InputMethodManager imm = (InputMethodManager) requireContext().getSystemService(Context.INPUT_METHOD_SERVICE);
                    imm.showSoftInput(searchView, InputMethodManager.SHOW_IMPLICIT);
                }, 200);
            }
        });

        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                loadAllRecipes(query);
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                loadAllRecipes(newText);
                return false;
            }
        });

        return view;
    }

    private void loadAllRecipes(String query) {
        combinedRecipeList = new ArrayList<>();

        // Default recipes
        combinedRecipeList.add(new Recipe(
                "Dal Bhat",
                R.drawable.dal_bhat,
                "A traditional Nepali meal consisting of lentil soup (dal) served with steamed rice (bhat).",
                "Lentils, Rice, Turmeric, Salt, Onion, Garlic, Tomato, Cumin, Chili powder",
                "1. Wash 1 cup of lentils.\n2. Boil lentils with turmeric and salt.\n3. Sauté onion, garlic, cumin.\n4. Add tomato and chili.\n5. Combine and simmer.\n6. Serve with rice."
        ));

        combinedRecipeList.add(new Recipe(
                "Momo",
                R.drawable.momo,
                "Nepali dumplings filled with meat or vegetables.",
                "Flour, Water, Onion, Garlic, Meat/Veg, Spices",
                "1. Make dough.\n2. Mix filling.\n3. Roll and stuff.\n4. Fold dumplings.\n5. Steam and serve."
        ));

        combinedRecipeList.add(new Recipe(
                "Sel Roti",
                R.drawable.sel_roti,
                "Sweet ring-shaped rice bread from Nepali festivals.",
                "Rice, Sugar, Banana, Cardamom, Milk",
                "1. Soak rice and grind.\n2. Mix ingredients.\n3. Let rest.\n4. Fry in ring shapes."
        ));

        combinedRecipeList.add(new Recipe(
                "Gundruk Soup",
                R.drawable.gundruk_soup,
                "Soup made with fermented leafy greens.",
                "Gundruk, Onion, Tomato, Garlic, Ginger, Salt, Turmeric",
                "1. Soak gundruk.\n2. Sauté onion, garlic, ginger.\n3. Add tomato, gundruk.\n4. Simmer and serve."
        ));

        combinedRecipeList.add(new Recipe(
                "Thukpa",
                R.drawable.thukpa,
                "Hot noodle soup with vegetables and Himalayan spices.",
                "Noodles, Onion, Garlic, Vegetables, Chicken/Tofu, Spices",
                "1. Cook noodles.\n2. Sauté ingredients.\n3. Add stock and simmer.\n4. Add noodles and serve."
        ));

        // Load user-added recipes
        List<RecipeEntity> entities = db.recipeDao().getAllRecipes();
        for (RecipeEntity entity : entities) {
            combinedRecipeList.add(new Recipe(
                    entity.name,
                    entity.imagePath,
                    entity.description,
                    entity.ingredients,
                    entity.steps
            ));
        }

        // Search filter
        if (!query.isEmpty()) {
            List<Recipe> filteredList = new ArrayList<>();
            for (Recipe recipe : combinedRecipeList) {
                if (recipe.getName().toLowerCase().contains(query.toLowerCase())) {
                    filteredList.add(recipe);
                }
            }
            combinedRecipeList = filteredList;
        }

        adapter = new RecipeAdapter(getContext(), combinedRecipeList);
        recyclerView.setAdapter(adapter);
    }
}
