package com.example.blooddonormanager;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.cardview.widget.CardView;

public class DashboardActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Force Light Mode - prevents Xiaomi black screen bugs
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        setContentView(R.layout.activity_dashboard);

        // 1. Welcome Setup
        TextView tvWelcome = findViewById(R.id.tvWelcomeUser);
        SharedPreferences pref = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        String name = pref.getString("username", "User");
        if (tvWelcome != null) tvWelcome.setText("Welcome, " + name);

        // 2. Button Links
        CardView card1 = findViewById(R.id.cardAddDonor);
        CardView card2 = findViewById(R.id.cardViewDonors);
        CardView card3 = findViewById(R.id.cardEditDonor);
        CardView card4 = findViewById(R.id.cardNeedDonor);
        CardView card5 = findViewById(R.id.cardViewRequests);
        Button btnLogout = findViewById(R.id.btnLogout);

        // 3. Navigation (Add null checks for safety)
        if (card1 != null) card1.setOnClickListener(v -> startActivity(new Intent(this, AddDonorActivity.class)));
        if (card2 != null) card2.setOnClickListener(v -> startActivity(new Intent(this, ViewDonorsActivity.class)));
        if (card3 != null) card3.setOnClickListener(v -> startActivity(new Intent(this, ManageDonorsActivity.class)));
        if (card4 != null) card4.setOnClickListener(v -> startActivity(new Intent(this, PostRequestActivity.class)));
        if (card5 != null) card5.setOnClickListener(v -> startActivity(new Intent(this, ViewRequestsActivity.class)));

        if (btnLogout != null) {
            btnLogout.setOnClickListener(v -> {
                pref.edit().putBoolean("isLoggedIn", false).apply();
                startActivity(new Intent(this, LoginActivity.class));
                finish();
            });
        }
    }
}