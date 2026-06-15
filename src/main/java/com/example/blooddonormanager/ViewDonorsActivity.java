package com.example.blooddonormanager;

import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import java.util.ArrayList;
import java.util.List;

public class ViewDonorsActivity extends AppCompatActivity {

    ListView listView;
    EditText etSearch;
    Spinner spinnerFilter;
    DatabaseReference databaseDonors;

    // ONE master list. We never modify this after loading it from Firebase.
    List<Donor> masterDonorList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO); // Xiaomi Fix
        setContentView(R.layout.activity_view_donors);

        listView = findViewById(R.id.listViewDonors);
        etSearch = findViewById(R.id.etSearch);
        spinnerFilter = findViewById(R.id.spinnerFilterBlood);
        masterDonorList = new ArrayList<>();

        // 1. Setup Spinner
        String[] filterOptions = {"All", "A+", "A-", "B+", "B-", "O+", "O-", "AB+", "AB-"};
        ArrayAdapter<String> filterAdapter = new ArrayAdapter<String>(this, android.R.layout.simple_spinner_item, filterOptions) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                TextView tv = (TextView) super.getView(position, convertView, parent);
                tv.setTextColor(Color.BLACK);
                return tv;
            }
            @Override
            public View getDropDownView(int position, View convertView, ViewGroup parent) {
                TextView tv = (TextView) super.getDropDownView(position, convertView, parent);
                tv.setTextColor(Color.BLACK);
                tv.setBackgroundColor(Color.WHITE);
                return tv;
            }
        };
        spinnerFilter.setAdapter(filterAdapter);

        // 2. Connect to Firebase
        String firebaseUrl = "https://blooddonormanager-69892-default-rtdb.asia-southeast1.firebasedatabase.app/";
        databaseDonors = FirebaseDatabase.getInstance(firebaseUrl).getReference("donors");

        // 3. Fetch Data Once
        databaseDonors.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                masterDonorList.clear();
                for (DataSnapshot postSnapshot : dataSnapshot.getChildren()) {
                    Donor donor = postSnapshot.getValue(Donor.class);
                    if (donor != null && "donor".equals(donor.type)) {
                        masterDonorList.add(donor);
                    }
                }
                forceRefreshUI(); // Draw the list
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(ViewDonorsActivity.this, "Database Error", Toast.LENGTH_SHORT).show();
            }
        });

        // 4. Force Update on Typing
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                forceRefreshUI();
            }
            @Override
            public void afterTextChanged(Editable s) {}
        });

        // 5. Force Update on Dropdown Change
        spinnerFilter.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                forceRefreshUI();
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    // --- THE FORCE REFRESH UI & ADAPTER LOGIC ---
    private void forceRefreshUI() {
        try {
            if (masterDonorList == null) return;

            List<Donor> tempDisplayList = new ArrayList<>();

            String selectedBlood = spinnerFilter.getSelectedItem() != null ? spinnerFilter.getSelectedItem().toString() : "All";
            String query = etSearch.getText().toString().toLowerCase().trim();

            for (Donor donor : masterDonorList) {
                if (donor.name == null || donor.location == null || donor.bloodGroup == null) continue;

                boolean matchesBlood = selectedBlood.equals("All") || donor.bloodGroup.trim().equalsIgnoreCase(selectedBlood.trim());
                boolean matchesText = query.isEmpty() ||
                        donor.name.toLowerCase().contains(query) ||
                        donor.location.toLowerCase().contains(query);

                if (matchesBlood && matchesText) {
                    tempDisplayList.add(donor);
                }
            }

            // We are using R.layout.item_donor now to match your design!
            ArrayAdapter<Donor> absoluteAdapter = new ArrayAdapter<Donor>(this, R.layout.item_donor, tempDisplayList) {
                @NonNull
                @Override
                public View getView(int position, View convertView, @NonNull ViewGroup parent) {
                    if (convertView == null) {
                        convertView = getLayoutInflater().inflate(R.layout.item_donor, parent, false);
                    }
                    convertView.setBackgroundColor(Color.WHITE);

                    Donor donor = getItem(position);
                    if (donor == null) return convertView;

                    // Mapped to the IDs in item_donor.xml
                    TextView tvBlood = convertView.findViewById(R.id.tvBloodBadge);
                    TextView tvName = convertView.findViewById(R.id.tvDonorName);
                    TextView tvLoc = convertView.findViewById(R.id.tvDonorLocation);
                    TextView tvPhone = convertView.findViewById(R.id.tvDonorPhone);
                    ImageView btnCall = convertView.findViewById(R.id.btnCallDonor);

                    if (tvBlood != null) tvBlood.setText(donor.bloodGroup);
                    if (tvName != null) tvName.setText(donor.name);
                    if (tvLoc != null) tvLoc.setText(donor.location);
                    if (tvPhone != null) tvPhone.setText(donor.phone);

                    // Call feature
                    if (btnCall != null) {
                        btnCall.setOnClickListener(v -> {
                            Intent dialIntent = new Intent(Intent.ACTION_DIAL);
                            dialIntent.setData(Uri.parse("tel:" + donor.phone));
                            getContext().startActivity(dialIntent);
                        });
                    }

                    return convertView;
                }
            };

            listView.setAdapter(absoluteAdapter);

        } catch (Exception e) {
            Toast.makeText(this, "UI Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
}