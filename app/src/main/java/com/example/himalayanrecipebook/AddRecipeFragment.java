package com.example.himalayanrecipebook;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.room.Room;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

public class AddRecipeFragment extends Fragment {
    EditText edtName, edtDesc, edtIngredients, edtSteps;
    Button btnSubmit, btnUploadImage;
    ImageView imgRecipePreview;
    Uri imageUri;

    AppDatabase db;
    private ActivityResultLauncher<Intent> imagePickerLauncher;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        SharedPreferences prefs = getContext().getSharedPreferences("user", Context.MODE_PRIVATE);
        boolean isLoggedIn = prefs.getBoolean("isLoggedIn", false);
        int userId = prefs.getInt("userId", -1);

        if (!isLoggedIn || userId == -1) {
            Toast.makeText(getContext(), "Please login to add a recipe.", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(getContext(), LoginActivity.class));
            return inflater.inflate(R.layout.fragment_empty, container, false);
        }

        View view = inflater.inflate(R.layout.fragment_add_recipe, container, false);

        edtName = view.findViewById(R.id.edtRecipeName);
        edtDesc = view.findViewById(R.id.edtRecipeDesc);
        edtIngredients = view.findViewById(R.id.edtRecipeIngredients);
        edtSteps = view.findViewById(R.id.edtRecipeSteps);
        btnSubmit = view.findViewById(R.id.btnSubmitRecipe);
        btnUploadImage = view.findViewById(R.id.btnUploadImage);
        imgRecipePreview = view.findViewById(R.id.imgRecipePreview);

        db = Room.databaseBuilder(getContext(), AppDatabase.class, "recipe_book_db")
                .fallbackToDestructiveMigration()
                .allowMainThreadQueries()
                .build();

        imagePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                        imageUri = result.getData().getData();
                        imgRecipePreview.setImageURI(imageUri); // Temporary preview
                    }
                }
        );

        btnUploadImage.setOnClickListener(v -> openImageChooser());

        btnSubmit.setOnClickListener(v -> {
            String name = edtName.getText().toString().trim();
            String desc = edtDesc.getText().toString().trim();
            String ingredients = edtIngredients.getText().toString().trim();
            String steps = edtSteps.getText().toString().trim();

            if (name.isEmpty() || desc.isEmpty() || steps.isEmpty()) {
                Toast.makeText(getContext(), "Please fill all required fields", Toast.LENGTH_SHORT).show();
                return;
            }

            if (imageUri == null) {
                Toast.makeText(getContext(), "You must upload a food image!", Toast.LENGTH_SHORT).show();
                return;
            }

            // ✅ Copy the selected image to internal storage
            Uri savedUri = saveImageToInternalStorage(imageUri);
            if (savedUri == null) {
                Toast.makeText(getContext(), "Failed to save image", Toast.LENGTH_SHORT).show();
                return;
            }

            RecipeEntity recipe = new RecipeEntity();
            recipe.userId = userId;
            recipe.name = name;
            recipe.description = desc;
            recipe.ingredients = ingredients;
            recipe.steps = steps;
            recipe.imagePath = savedUri.toString();  // ✅ Use the local URI

            db.recipeDao().insertRecipe(recipe);

            Toast.makeText(getContext(), "Recipe added successfully!", Toast.LENGTH_SHORT).show();

            edtName.setText("");
            edtDesc.setText("");
            edtIngredients.setText("");
            edtSteps.setText("");
            imgRecipePreview.setImageResource(android.R.color.darker_gray);
            imageUri = null;
        });

        return view;
    }

    private void openImageChooser() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.setType("image/*");
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        imagePickerLauncher.launch(Intent.createChooser(intent, "Select Recipe Image"));
    }

    private Uri saveImageToInternalStorage(Uri sourceUri) {
        try {
            InputStream inputStream = requireContext().getContentResolver().openInputStream(sourceUri);
            if (inputStream == null) return null;

            File imageFile = new File(requireContext().getFilesDir(), "img_" + System.currentTimeMillis() + ".jpg");
            OutputStream outputStream = new FileOutputStream(imageFile);

            byte[] buffer = new byte[1024];
            int len;
            while ((len = inputStream.read(buffer)) > 0) {
                outputStream.write(buffer, 0, len);
            }

            inputStream.close();
            outputStream.close();

            return Uri.fromFile(imageFile);  // ✅ Local file URI
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }
}
