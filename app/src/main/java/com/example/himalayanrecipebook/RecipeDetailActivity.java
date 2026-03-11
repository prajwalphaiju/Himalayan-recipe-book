package com.example.himalayanrecipebook;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.io.File;

public class RecipeDetailActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recipe_detail);

        ImageView imgRecipe = findViewById(R.id.imgRecipeDetail);
        TextView txtRecipeName = findViewById(R.id.txtRecipeDetailName);
        TextView txtRecipeDesc = findViewById(R.id.txtRecipeDetailDesc);
        TextView txtRecipeIngredients = findViewById(R.id.txtRecipeIngredients);
        TextView txtRecipeSteps = findViewById(R.id.txtRecipeSteps);

        Intent intent = getIntent();
        String name = intent.getStringExtra("recipe_name");
        String desc = intent.getStringExtra("recipe_description");
        String ingredients = intent.getStringExtra("recipe_ingredients");
        String steps = intent.getStringExtra("recipe_steps");

        // ✅ Load image: from URI if available, otherwise drawable
        if (intent.hasExtra("recipe_image_path")) {
            String imagePath = intent.getStringExtra("recipe_image_path");
            File imageFile = new File(Uri.parse(imagePath).getPath());
            if (imageFile.exists()) {
                imgRecipe.setImageURI(Uri.fromFile(imageFile));
            } else {
                imgRecipe.setImageResource(R.drawable.placeholder_image);
            }
        } else {
            int imageRes = intent.getIntExtra("recipe_image", R.drawable.placeholder_image);
            imgRecipe.setImageResource(imageRes);
        }

        txtRecipeName.setText(name);
        txtRecipeDesc.setText(desc);
        txtRecipeIngredients.setText(ingredients != null && !ingredients.isEmpty() ? ingredients : "No ingredients provided.");
        txtRecipeSteps.setText(steps != null && !steps.isEmpty() ? steps : "No instructions provided.");
    }
}
