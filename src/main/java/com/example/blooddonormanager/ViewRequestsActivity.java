package com.example.blooddonormanager;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.ListView;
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

public class ViewRequestsActivity extends AppCompatActivity {

    ListView listViewRequests;
    DatabaseReference databaseDonors;
    List<Donor> requestList;
    String currentUser; // To store who is currently using the app

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        setContentView(R.layout.activity_view_requests);

        listViewRequests = findViewById(R.id.listViewRequests);
        requestList = new ArrayList<>();

        // 1. Get the currently logged-in user!
        SharedPreferences pref = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        currentUser = pref.getString("username", "Anonymous User");

        // 2. Connect to Firebase
        String firebaseUrl = "https://blooddonormanager-69892-default-rtdb.asia-southeast1.firebasedatabase.app/";
        databaseDonors = FirebaseDatabase.getInstance(firebaseUrl).getReference("donors");

        // 3. Fetch ONLY Blood Requests
        databaseDonors.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                requestList.clear();
                for (DataSnapshot postSnapshot : dataSnapshot.getChildren()) {
                    Donor donor = postSnapshot.getValue(Donor.class);
                    if (donor != null && "request".equals(donor.type)) {
                        requestList.add(donor);
                    }
                }
                forceRefreshUI();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(ViewRequestsActivity.this, "Database Error", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void forceRefreshUI() {
        try {
            if (requestList == null) return;

            ArrayAdapter<Donor> absoluteAdapter = new ArrayAdapter<Donor>(this, R.layout.item_donor, requestList) {
                @NonNull
                @Override
                public View getView(int position, View convertView, @NonNull ViewGroup parent) {
                    if (convertView == null) {
                        convertView = getLayoutInflater().inflate(R.layout.item_donor, parent, false);
                    }
                    convertView.setBackgroundColor(Color.WHITE);

                    Donor donor = getItem(position);
                    if (donor == null) return convertView;

                    TextView tvBlood = convertView.findViewById(R.id.tvBloodBadge);
                    TextView tvName = convertView.findViewById(R.id.tvDonorName);
                    TextView tvLoc = convertView.findViewById(R.id.tvDonorLocation);
                    TextView tvPhone = convertView.findViewById(R.id.tvDonorPhone);
                    ImageView btnAction = convertView.findViewById(R.id.btnCallDonor); // Reusing this ImageView!

                    if (tvBlood != null) tvBlood.setText(donor.bloodGroup);
                    if (tvLoc != null) tvLoc.setText("Hospital: " + donor.location);
                    if (tvPhone != null) {
                        tvPhone.setVisibility(View.VISIBLE);
                        tvPhone.setText("Phone: " + donor.phone);
                    }

                    // --- THE AUTHORIZATION LOGIC ---
                    if (donor.name != null && donor.name.equals(currentUser)) {
                        // 🟢 IT IS THEIR OWN POST 🟢
                        tvName.setText("Your Request");
                        tvName.setTextColor(Color.parseColor("#B22222")); // Dark Red

                        // Change icon to a standard Android Trash Can and make it red
                        btnAction.setImageResource(android.R.drawable.ic_menu_delete);
                        btnAction.setColorFilter(Color.parseColor("#B22222"));

                        btnAction.setOnClickListener(v -> {
                            // Ask for confirmation before deleting
                            new AlertDialog.Builder(ViewRequestsActivity.this)
                                    .setTitle("Mark as Managed?")
                                    .setMessage("Has the blood been managed? This will remove the request permanently.")
                                    .setPositiveButton("Yes, Managed", (dialog, which) -> {
                                        databaseDonors.child(donor.id).removeValue();
                                        Toast.makeText(ViewRequestsActivity.this, "Request Completed!", Toast.LENGTH_SHORT).show();
                                    })
                                    .setNegativeButton("Cancel", null)
                                    .show();
                        });

                    } else {
                        // 🔵 IT IS SOMEONE ELSE'S POST 🔵
                        tvName.setText("Requested By: " + donor.name);
                        tvName.setTextColor(Color.BLACK);

                        // Keep it as a standard Green Call Button
                        btnAction.setImageResource(android.R.drawable.ic_menu_call);
                        btnAction.setColorFilter(Color.parseColor("#4CAF50"));

                        btnAction.setOnClickListener(v -> {
                            Intent dialIntent = new Intent(Intent.ACTION_DIAL);
                            dialIntent.setData(Uri.parse("tel:" + donor.phone));
                            getContext().startActivity(dialIntent);
                        });
                    }

                    return convertView;
                }
            };

            listViewRequests.setAdapter(absoluteAdapter);

        } catch (Exception e) {
            Toast.makeText(this, "UI Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
}