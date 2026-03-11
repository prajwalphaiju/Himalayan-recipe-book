package com.example.himalayanrecipebook;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.io.File;
import java.util.List;

public class RecipeAdapter extends RecyclerView.Adapter<RecipeAdapter.ViewHolder> {

    private List<Recipe> recipeList;
    private Context context;

    public RecipeAdapter(Context context, List<Recipe> recipes) {
        this.context = context;
        this.recipeList = recipes;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.recipe_item, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Recipe recipe = recipeList.get(position);
        holder.txtRecipeName.setText(recipe.getName());

        // ✅ Load from URI (internal file) or fallback to drawable
        if (recipe.isUserAdded() && recipe.getImagePath() != null) {
            try {
                File imageFile = new File(Uri.parse(recipe.getImagePath()).getPath());
                if (imageFile.exists()) {
                    holder.imgRecipe.setImageURI(Uri.fromFile(imageFile));
                } else {
                    holder.imgRecipe.setImageResource(R.drawable.placeholder_image);
                }
            } catch (Exception e) {
                e.printStackTrace();
                holder.imgRecipe.setImageResource(R.drawable.placeholder_image);
            }
        } else {
            holder.imgRecipe.setImageResource(recipe.getImageResId());
        }

        // ✅ Pass all required data to detail activity
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, RecipeDetailActivity.class);
            intent.putExtra("recipe_name", recipe.getName());
            intent.putExtra("recipe_description", recipe.getDescription());
            intent.putExtra("recipe_ingredients", recipe.getIngredients());
            intent.putExtra("recipe_steps", recipe.getSteps());
            if (recipe.isUserAdded()) {
                intent.putExtra("recipe_image_path", recipe.getImagePath());
            } else {
                intent.putExtra("recipe_image", recipe.getImageResId());
            }

            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return recipeList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imgRecipe;
        TextView txtRecipeName;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            imgRecipe = itemView.findViewById(R.id.imgRecipe);
            txtRecipeName = itemView.findViewById(R.id.txtRecipeName);
        }
    }
}
