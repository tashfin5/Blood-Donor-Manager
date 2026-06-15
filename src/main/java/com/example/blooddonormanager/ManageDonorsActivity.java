package com.example.blooddonormanager;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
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

public class ManageDonorsActivity extends AppCompatActivity {

    ListView listView;
    EditText etSearch;
    Spinner spinnerFilter;
    DatabaseReference databaseDonors;

    List<Donor> masterDonorList;
    String currentUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        setContentView(R.layout.activity_view_donors);

        // Set Title
        TextView tvTitle = findViewById(R.id.tvPageTitle);
        if (tvTitle != null) {
            tvTitle.setText("Manage Your Donors");
        }

        View manageNote = findViewById(R.id.layoutManageNote);
        if (manageNote != null) {
            manageNote.setVisibility(View.VISIBLE);
        }

        listView = findViewById(R.id.listViewDonors);
        etSearch = findViewById(R.id.etSearch);
        spinnerFilter = findViewById(R.id.spinnerFilterBlood);
        masterDonorList = new ArrayList<>();

        // Get Current Logged-in User
        SharedPreferences pref = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        currentUser = pref.getString("username", "Anonymous User");

        // Setup Spinner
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

        // Connect to Firebase
        String firebaseUrl = "https://blooddonormanager-69892-default-rtdb.asia-southeast1.firebasedatabase.app/";
        databaseDonors = FirebaseDatabase.getInstance(firebaseUrl).getReference("donors");

        // Fetch Data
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
                forceRefreshUI();
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });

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

        spinnerFilter.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                forceRefreshUI();
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void forceRefreshUI() {
        try {
            if (masterDonorList == null) return;

            List<Donor> tempDisplayList = new ArrayList<>();

            String selectedBlood = spinnerFilter.getSelectedItem() != null ? spinnerFilter.getSelectedItem().toString() : "All";
            String query = etSearch.getText().toString().toLowerCase().trim();

            for (Donor donor : masterDonorList) {
                if (donor.name == null || donor.location == null || donor.bloodGroup == null) continue;

                // 🛑 THE TRUE SECURITY FILTER 🛑
                // If addedBy is null (old data) OR it doesn't match the current user, skip it!
                if (donor.addedBy == null || !donor.addedBy.equals(currentUser)) {
                    continue;
                }

                boolean matchesBlood = selectedBlood.equals("All") || donor.bloodGroup.trim().equalsIgnoreCase(selectedBlood.trim());
                boolean matchesText = query.isEmpty() ||
                        donor.name.toLowerCase().contains(query) ||
                        donor.location.toLowerCase().contains(query);

                if (matchesBlood && matchesText) {
                    tempDisplayList.add(donor);
                }
            }

            ArrayAdapter<Donor> absoluteAdapter = new ArrayAdapter<Donor>(this, R.layout.item_manage_donor, tempDisplayList) {
                @NonNull
                @Override
                public View getView(int position, View convertView, @NonNull ViewGroup parent) {
                    if (convertView == null) {
                        convertView = getLayoutInflater().inflate(R.layout.item_manage_donor, parent, false);
                    }
                    convertView.setBackgroundColor(Color.WHITE);

                    Donor donor = getItem(position);
                    if (donor == null) return convertView;

                    TextView tvName = convertView.findViewById(R.id.tvManageName);
                    if (tvName == null) tvName = convertView.findViewById(R.id.tvDonorName); // Safety fallback

                    TextView tvDetails = convertView.findViewById(R.id.tvManageDetails);
                    View btnEdit = convertView.findViewById(R.id.btnEditRow);
                    View btnDelete = convertView.findViewById(R.id.btnDeleteRow);

                    if (tvName != null) {
                        tvName.setText(donor.name);
                        tvName.setTextColor(Color.BLACK);
                    }
                    if (tvDetails != null) {
                        tvDetails.setText(donor.bloodGroup + " | " + donor.location);
                        tvDetails.setTextColor(Color.DKGRAY);
                    }

                    if (btnDelete != null) {
                        btnDelete.setOnClickListener(v -> {
                            databaseDonors.child(donor.id).removeValue().addOnSuccessListener(aVoid -> {
                                Toast.makeText(ManageDonorsActivity.this, "Donor Deleted", Toast.LENGTH_SHORT).show();
                            });
                        });
                    }

                    if (btnEdit != null) {
                        btnEdit.setOnClickListener(v -> {
                            Intent intent = new Intent(ManageDonorsActivity.this, EditDonorActivity.class);
                            intent.putExtra("id", donor.id);
                            intent.putExtra("name", donor.name);
                            intent.putExtra("phone", donor.phone);
                            intent.putExtra("location", donor.location);
                            intent.putExtra("blood", donor.bloodGroup);
                            intent.putExtra("addedBy", donor.addedBy); // Pass ownership!
                            startActivity(intent);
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