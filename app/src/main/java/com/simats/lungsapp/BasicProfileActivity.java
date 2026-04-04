package com.simats.lungsapp;

import android.view.View;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.simats.lungsapp.data.AppDatabase;
import com.simats.lungsapp.data.UserProfileEntity;

public class BasicProfileActivity extends AppCompatActivity {

    private EditText etAge, etHeight, etWeight;
    private Spinner spinnerGender;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_basic_profile);
        
        View mainView = findViewById(R.id.main);
        if (mainView != null) {
            ViewCompat.setOnApplyWindowInsetsListener(mainView, (v, insets) -> {
                Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
                return insets;
            });
        }

        // Initialize Views
        ImageButton btnBack = findViewById(R.id.btn_back);
        etAge = findViewById(R.id.et_age);
        etHeight = findViewById(R.id.et_height);
        etWeight = findViewById(R.id.et_weight);
        spinnerGender = findViewById(R.id.spinner_gender);
        Button btnContinue = findViewById(R.id.btn_continue);

        // Setup Gender Spinner with placeholder
        String[] genders = {"Select Gender", "Male", "Female", "Other"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, genders);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        if (spinnerGender != null) {
            spinnerGender.setAdapter(adapter);
        }

        // Load saved data
        loadUserData();

        // Listeners
        if (btnBack != null) btnBack.setOnClickListener(v -> finish());

        if (btnContinue != null) {
            btnContinue.setOnClickListener(v -> {
                if (validateInputs()) {
                    saveUserData(); // Save data before navigating
                    // Navigate to Diagnosis
                    Intent intent = new Intent(BasicProfileActivity.this, DiagnosisActivity.class);
                    startActivity(intent);
                }
            });
        }
    }

    private void saveUserData() {
        if (etAge == null || spinnerGender == null || etHeight == null || etWeight == null) return;

        String ageStr = etAge.getText().toString().trim();
        String genderStr = spinnerGender.getSelectedItem().toString();
        String heightStr = etHeight.getText().toString().trim();
        String weightStr = etWeight.getText().toString().trim();

        // Save to Room Database
        new Thread(() -> {
            try {
                int age = Integer.parseInt(ageStr);
                float height = Float.parseFloat(heightStr);
                float weight = Float.parseFloat(weightStr);

                AppDatabase db = AppDatabase.getInstance(this);
                android.content.SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
                String currentUsername = prefs.getString("username", "");
                
                UserProfileEntity profile = db.userProfileDao().findByUsername(currentUsername);

                if (profile == null) {
                    profile = new UserProfileEntity();
                    profile.username = currentUsername;
                    profile.age = age;
                    profile.gender = genderStr;
                    profile.height = height;
                    profile.weight = weight;
                    profile.createdAt = System.currentTimeMillis();
                    profile.updatedAt = System.currentTimeMillis();
                    db.userProfileDao().insertOrUpdate(profile);
                } else {
                    // Update only available fields
                    db.userProfileDao().updateBasicProfile(profile.id, age, genderStr, height, weight, System.currentTimeMillis());
                }

                android.util.Log.d("ROOM", "Profile saved");
            } catch (Exception e) {
                android.util.Log.e("ROOM", "Error saving profile: " + e.getMessage());
            }
        }).start();
    }

    private void loadUserData() {
        new Thread(() -> {
            try {
                android.content.SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
                String currentUsername = prefs.getString("username", "");
                
                AppDatabase db = AppDatabase.getInstance(this);
                UserProfileEntity profile = db.userProfileDao().findByUsername(currentUsername);

                if (profile != null) {
                    runOnUiThread(() -> {
                        if (etAge != null && profile.age > 0) etAge.setText(String.valueOf(profile.age));
                        if (etHeight != null && profile.height > 0) etHeight.setText(String.valueOf(profile.height));
                        if (etWeight != null && profile.weight > 0) etWeight.setText(String.valueOf(profile.weight));

                        if (spinnerGender != null && !TextUtils.isEmpty(profile.gender)) {
                            ArrayAdapter<String> adapter = (ArrayAdapter<String>) spinnerGender.getAdapter();
                            if (adapter != null) {
                                int position = adapter.getPosition(profile.gender);
                                if (position >= 0) {
                                    spinnerGender.setSelection(position);
                                }
                            }
                        }
                    });
                }
            } catch (Exception e) {
                android.util.Log.e("ROOM", "Error loading profile: " + e.getMessage());
            }
        }).start();
    }

    private boolean validateInputs() {
        if (etAge == null || spinnerGender == null) return false;

        String age = etAge.getText().toString().trim();

        if (TextUtils.isEmpty(age)) {
            etAge.setError("Age is required");
            return false;
        }
        
        if (spinnerGender.getSelectedItemPosition() == 0) {
            Toast.makeText(this, "Please select a gender", Toast.LENGTH_SHORT).show();
            return false;
        }

        return true;
    }
}
