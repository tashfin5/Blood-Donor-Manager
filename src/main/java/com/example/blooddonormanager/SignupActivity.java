package com.example.blooddonormanager;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class SignupActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        EditText etUsername = findViewById(R.id.etSignupUsername);
        EditText etPass = findViewById(R.id.etSignupPassword);
        Button btnSignup = findViewById(R.id.btnSignup);

        btnSignup.setOnClickListener(v -> {
            String username = etUsername.getText().toString().trim();
            String pass = etPass.getText().toString().trim();

            // Validation: Stop the app from crashing if fields are empty
            if (username.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this, "Please enter a Username and Password", Toast.LENGTH_SHORT).show();
                return; // Stop execution here
            }

            // Save to SharedPreferences
            SharedPreferences pref = getSharedPreferences("UserPrefs", MODE_PRIVATE);
            SharedPreferences.Editor editor = pref.edit();
            editor.putString("username", username);
            editor.putString("password", pass);
            editor.apply();

            Toast.makeText(this, "Account Created! Please Login.", Toast.LENGTH_LONG).show();

            // Go to Login Screen
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
    }
}