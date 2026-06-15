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
import androidx.appcompat.app.AppCompatDelegate;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class PostRequestActivity extends AppCompatActivity {

    EditText etReqLocation, etReqPhone;
    Spinner spinnerReqBlood; // Changed to Spinner!
    Button btnPostRequest;
    DatabaseReference dbRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO); // Xiaomi Fix
        setContentView(R.layout.activity_post_request);

        // 1. Connect UI
        spinnerReqBlood = findViewById(R.id.spinnerReqBlood);
        etReqLocation = findViewById(R.id.etReqLocation);
        etReqPhone = findViewById(R.id.etReqPhone);
        btnPostRequest = findViewById(R.id.btnPostRequest);

        // 2. Setup Xiaomi-Proof Spinner with Blood Groups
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
        spinnerReqBlood.setAdapter(adapter);

        // 3. Connect to Firebase
        String dbUrl = "https://blooddonormanager-69892-default-rtdb.asia-southeast1.firebasedatabase.app/";
        dbRef = FirebaseDatabase.getInstance(dbUrl).getReference("donors");

        // 4. Submit Click Listener
        btnPostRequest.setOnClickListener(v -> submitRequest());
    }

    private void submitRequest() {
        // Read directly from the Spinner now!
        String blood = spinnerReqBlood.getSelectedItem().toString();
        String loc = etReqLocation.getText().toString().trim();
        String phone = etReqPhone.getText().toString().trim();

        if (loc.isEmpty() || phone.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        btnPostRequest.setText("Posting to Cloud...");
        btnPostRequest.setEnabled(false);

        // Get logged-in user name
        SharedPreferences pref = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        String currentUserName = pref.getString("username", "Anonymous User");

        // Generate unique ID
        String id = dbRef.push().getKey();

        if (id != null) {
            Donor requestPost = new Donor(id, currentUserName, blood, phone, loc, "request");

            dbRef.child(id).setValue(requestPost).addOnSuccessListener(aVoid -> {
                Toast.makeText(PostRequestActivity.this, "Urgent Request Posted!", Toast.LENGTH_LONG).show();
                finish(); // Close screen and go back
            }).addOnFailureListener(e -> {
                btnPostRequest.setText("Post Urgent Request");
                btnPostRequest.setEnabled(true);
                Toast.makeText(PostRequestActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
            });
        }
    }
}