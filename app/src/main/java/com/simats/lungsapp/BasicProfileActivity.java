package com.simats.lungsapp;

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

public class BasicProfileActivity extends AppCompatActivity {


    private EditText etAge, etHeight, etWeight;
    private Spinner spinnerGender;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_basic_profile);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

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
        spinnerGender.setAdapter(adapter);

        // Load saved data
        // loadUserData();

        // Listeners
        btnBack.setOnClickListener(v -> finish());

        btnContinue.setOnClickListener(v -> {
            if (validateInputs()) {
                saveUserData(); // Save data before navigating
                // Navigate to Diagnosis
                Intent intent = new Intent(BasicProfileActivity.this, DiagnosisActivity.class);
                startActivity(intent);
            }
        });
    }

    private void saveUserData() {
        // Simple SharedPreferences save for now (or call UserPrefsManager later)
        android.content.SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        android.content.SharedPreferences.Editor editor = prefs.edit();
        editor.putString("USER_AGE", etAge.getText().toString().trim());
        editor.putString("USER_GENDER", spinnerGender.getSelectedItem().toString());
        editor.putString("USER_HEIGHT", etHeight.getText().toString().trim());
        editor.putString("USER_WEIGHT", etWeight.getText().toString().trim());
        editor.apply();
    }

    private void loadUserData() {
        android.content.SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        String age = prefs.getString("USER_AGE", "");
        String gender = prefs.getString("USER_GENDER", "");
        String height = prefs.getString("USER_HEIGHT", "");
        String weight = prefs.getString("USER_WEIGHT", "");

        if (!TextUtils.isEmpty(age)) etAge.setText(age);
        if (!TextUtils.isEmpty(height)) etHeight.setText(height);
        if (!TextUtils.isEmpty(weight)) etWeight.setText(weight);

        if (!TextUtils.isEmpty(gender)) {
            ArrayAdapter<String> adapter = (ArrayAdapter<String>) spinnerGender.getAdapter();
            if (adapter != null) {
                int position = adapter.getPosition(gender);
                if (position >= 0) {
                    spinnerGender.setSelection(position);
                }
            }
        }
    }

    private boolean validateInputs() {
        String age = etAge.getText().toString().trim();
        String height = etHeight.getText().toString().trim();
        String weight = etWeight.getText().toString().trim();

        if (TextUtils.isEmpty(age)) {
            etAge.setError("Age is required");
            return false;
        }
        
        // Validate Gender logic (index 0 is placeholder)
        if (spinnerGender.getSelectedItemPosition() == 0) {
            Toast.makeText(this, "Please select a gender", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (TextUtils.isEmpty(height)) {
            etHeight.setError("Height is required");
            return false;
        }
        
        if (TextUtils.isEmpty(weight)) {
            etWeight.setError("Weight is required");
            return false;
        }

        return true;
    }

    private void setupStepper(EditText et, android.view.View btnUp, android.view.View btnDown, double step, double min, double max) {
        btnUp.setOnClickListener(v -> {
            String valStr = et.getText().toString().replace(',', '.');
            double val;
            if (TextUtils.isEmpty(valStr)) {
                val = min;
            } else {
                try {
                    val = Double.parseDouble(valStr);
                    val += step;
                } catch (NumberFormatException e) { val = min; }
            }
            
            if (val > max) val = max;
            if (val < min) val = min;
            
            val = Math.round(val * 10.0) / 10.0;
            
            if (val == Math.floor(val)) {
                et.setText(String.valueOf((int) val));
            } else {
                 et.setText(String.format(java.util.Locale.US, "%.1f", val));
            }
            et.setSelection(et.getText().length());
        });

        btnDown.setOnClickListener(v -> {
            String valStr = et.getText().toString().replace(',', '.');
            double val;
            if (TextUtils.isEmpty(valStr)) {
                val = min;
            } else {
                try {
                    val = Double.parseDouble(valStr);
                    val -= step;
                } catch (NumberFormatException e) { val = min; }
            }
            
            if (val < min) val = min;
            if (val > max) val = max;

            val = Math.round(val * 10.0) / 10.0;

            if (val == Math.floor(val)) {
                et.setText(String.valueOf((int) val));
            } else {
                 et.setText(String.format(java.util.Locale.US, "%.1f", val));
            }
            et.setSelection(et.getText().length());
        });
    }
}
