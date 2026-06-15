package com.example.blooddonormanager;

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
import androidx.appcompat.app.AppCompatDelegate;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class EditDonorActivity extends AppCompatActivity {
    EditText etName, etPhone, etLocation;
    Spinner spinnerBlood;
    Button btnUpdate;
    String donorId;
    String ownerName; // NEW: To hold the addedBy value
    DatabaseReference dbRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        setContentView(R.layout.activity_edit_donor);

        etName = findViewById(R.id.etEditName);
        etPhone = findViewById(R.id.etEditPhone);
        etLocation = findViewById(R.id.etEditLocation);
        spinnerBlood = findViewById(R.id.spinnerEditBlood);
        btnUpdate = findViewById(R.id.btnUpdateDonor);

        String[] bloodGroups = {"A+", "A-", "B+", "B-", "O+", "O-", "AB+", "AB-"};
        ArrayAdapter<String> adapter = new ArrayAdapter<String>(this, android.R.layout.simple_spinner_item, bloodGroups) {
            @NonNull
            @Override
            public View getView(int position, View convertView, @NonNull ViewGroup parent) {
                TextView tv = (TextView) super.getView(position, convertView, parent);
                tv.setTextColor(Color.BLACK);
                return tv;
            }
            @Override
            public View getDropDownView(int position, View convertView, @NonNull ViewGroup parent) {
                TextView tv = (TextView) super.getDropDownView(position, convertView, parent);
                tv.setTextColor(Color.BLACK);
                tv.setBackgroundColor(Color.WHITE);
                return tv;
            }
        };
        spinnerBlood.setAdapter(adapter);

        String dbUrl = "https://blooddonormanager-69892-default-rtdb.asia-southeast1.firebasedatabase.app/";
        dbRef = FirebaseDatabase.getInstance(dbUrl).getReference("donors");

        donorId = getIntent().getStringExtra("id");
        etName.setText(getIntent().getStringExtra("name"));
        etPhone.setText(getIntent().getStringExtra("phone"));
        etLocation.setText(getIntent().getStringExtra("location"));

        // NEW: Receive the owner's name so we don't lose it
        ownerName = getIntent().getStringExtra("addedBy");

        String currentBlood = getIntent().getStringExtra("blood");
        if (currentBlood != null) {
            currentBlood = currentBlood.trim();
            for (int i = 0; i < bloodGroups.length; i++) {
                if (bloodGroups[i].equals(currentBlood)) {
                    spinnerBlood.setSelection(i);
                    break;
                }
            }
        }

        btnUpdate.setOnClickListener(v -> updateData());
    }

    private void updateData() {
        String name = etName.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String loc = etLocation.getText().toString().trim();
        String blood = spinnerBlood.getSelectedItem().toString();

        if(name.isEmpty() || phone.isEmpty() || loc.isEmpty()) {
            Toast.makeText(this, "Fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        btnUpdate.setText("Updating Cloud...");
        btnUpdate.setEnabled(false);

        Donor updatedDonor = new Donor(donorId, name, blood, phone, loc, "donor");
        updatedDonor.addedBy = ownerName; // NEW: Re-attach the owner before saving!

        dbRef.child(donorId).setValue(updatedDonor).addOnSuccessListener(aVoid -> {
            Toast.makeText(this, "Donor Updated Successfully!", Toast.LENGTH_SHORT).show();
            finish();
        }).addOnFailureListener(e -> {
            btnUpdate.setText("Update Info");
            btnUpdate.setEnabled(true);
            Toast.makeText(this, "Failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
        });
    }
}