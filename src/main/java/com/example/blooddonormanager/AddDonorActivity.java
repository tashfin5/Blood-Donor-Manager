package com.example.blooddonormanager;

import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class AddDonorActivity extends AppCompatActivity {
    EditText etName, etPhone, etLocation;
    Spinner spinnerBlood;
    Button btnSave;
    DatabaseReference databaseDonors;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_donor);

        etName = findViewById(R.id.etName);
        etPhone = findViewById(R.id.etPhone);
        etLocation = findViewById(R.id.etLocation);
        spinnerBlood = findViewById(R.id.spinnerBlood);
        btnSave = findViewById(R.id.btnSaveDonor);

        // Check if we are in "Edit Mode"
        String donorId = getIntent().getStringExtra("DONOR_ID");
        if (donorId != null) {
            btnSave.setText("Update Donor Info");
            etName.setText(getIntent().getStringExtra("NAME"));
            etLocation.setText(getIntent().getStringExtra("LOCATION"));
            etPhone.setText(getIntent().getStringExtra("PHONE"));
        }

        // FIX 1: The Foolproof Spinner (Beats Xiaomi Dark Mode)
        String[] bloodGroups = {"A+", "A-", "B+", "B-", "O+", "O-", "AB+", "AB-"};
        ArrayAdapter<String> adapter = new ArrayAdapter<String>(this, android.R.layout.simple_spinner_item, bloodGroups) {
            @NonNull
            @Override
            public View getView(int position, View convertView, @NonNull ViewGroup parent) {
                TextView tv = (TextView) super.getView(position, convertView, parent);
                tv.setTextColor(Color.BLACK); // Force text black
                return tv;
            }

            @Override
            public View getDropDownView(int position, View convertView, @NonNull ViewGroup parent) {
                TextView tv = (TextView) super.getDropDownView(position, convertView, parent);
                tv.setTextColor(Color.BLACK); // Force text black
                tv.setBackgroundColor(Color.WHITE); // Force background white
                tv.setPadding(30, 30, 30, 30); // Make it look nice
                return tv;
            }
        };
        spinnerBlood.setAdapter(adapter);

        // FIX 2: Explicit Firebase Region Connection
        try {
            String yourFirebaseUrl = "https://blooddonormanager-69892-default-rtdb.asia-southeast1.firebasedatabase.app/";
            databaseDonors = FirebaseDatabase.getInstance(yourFirebaseUrl).getReference("donors");
        } catch (Exception e) {
            Toast.makeText(this, "Firebase Setup Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }

        btnSave.setOnClickListener(v -> saveDonor());
    }

    private void saveDonor() {
        if (databaseDonors == null) {
            Toast.makeText(this, "CRITICAL: Database not connected.", Toast.LENGTH_LONG).show();
            return;
        }

        String name = etName.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String location = etLocation.getText().toString().trim();

        if (name.isEmpty() || phone.isEmpty() || location.isEmpty()) {
            Toast.makeText(this, "FAILED: Please fill out all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        String blood = spinnerBlood.getSelectedItem().toString();

        btnSave.setText("Saving to Cloud...");
        btnSave.setEnabled(false);

        String id = databaseDonors.push().getKey();

        // 1. Create the base donor object
        Donor donor = new Donor(id, name, blood, phone, location, "donor");

        // 2. THE NEW SECURITY FIX: Tag the donor with the logged-in user's name!
        SharedPreferences pref = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        String currentUserName = pref.getString("username", "Anonymous User");
        donor.addedBy = currentUserName;

        // 3. Save it to Firebase
        databaseDonors.child(id).setValue(donor)
                .addOnSuccessListener(aVoid -> {
                    btnSave.setText("Save Donor Info");
                    btnSave.setEnabled(true);
                    Toast.makeText(AddDonorActivity.this, "Donor Added Successfully!", Toast.LENGTH_LONG).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    btnSave.setText("Save Donor Info");
                    btnSave.setEnabled(true);
                    Toast.makeText(AddDonorActivity.this, "FAILED: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }
}