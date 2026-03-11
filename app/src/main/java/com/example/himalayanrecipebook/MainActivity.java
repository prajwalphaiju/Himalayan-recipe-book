package com.example.himalayanrecipebook;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);

        // Handle navigation click
        bottomNav.setOnItemSelectedListener(item -> {
            Fragment selectedFragment = null;

            if (item.getItemId() == R.id.nav_home) {
                selectedFragment = new RecipeListFragment();
            } else if (item.getItemId() == R.id.nav_add) {
                selectedFragment = new AddRecipeFragment();
            } else if (item.getItemId() == R.id.nav_profile) {
                selectedFragment = new ProfileFragment();
            }

            if (selectedFragment != null) {
                getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragment_container, selectedFragment)
                        .commit();
            }

            return true;
        });

        // Check for "navigateTo" value from LoginActivity
        String navigateTo = getIntent().getStringExtra("navigateTo");
        if ("add_recipe".equals(navigateTo)) {
            // Open Add Recipe page directly and update bottom nav
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, new AddRecipeFragment())
                    .commit();
            bottomNav.setSelectedItemId(R.id.nav_add);
        } else {
            // Default to home screen
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, new RecipeListFragment())
                    .commit();
            bottomNav.setSelectedItemId(R.id.nav_home);
        }
    }
}
