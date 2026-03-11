package com.example.himalayanrecipebook;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.room.Room;

public class RegisterActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        EditText edtUsername = findViewById(R.id.edtRegisterUsername);
        EditText edtPassword = findViewById(R.id.edtRegisterPassword);
        Button btnRegister = findViewById(R.id.btnRegisterSubmit);

        AppDatabase db = Room.databaseBuilder(getApplicationContext(), AppDatabase.class, "recipe_book_db")
                .allowMainThreadQueries()
                .build();

        btnRegister.setOnClickListener(v -> {
            String username = edtUsername.getText().toString().trim();
            String password = edtPassword.getText().toString().trim();

            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            UserEntity newUser = new UserEntity();
            newUser.username = username;
            newUser.passwordHash = password;

            db.userDao().insertUser(newUser);
            Toast.makeText(this, "Registration Successful", Toast.LENGTH_SHORT).show();
            finish(); // back to Login
        });

    }
}
