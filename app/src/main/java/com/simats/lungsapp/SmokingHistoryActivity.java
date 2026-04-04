package com.simats.lungsapp;

import android.view.View;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class SmokingHistoryActivity extends AppCompatActivity {

    private LinearLayout cardNever, cardFormer, cardCurrent, containerPackYears;
    private EditText etPackYears;
    private String selectedStatus = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_smoking_history);
        View mainView = findViewById(R.id.main);
        int initialPaddingTop = mainView.getPaddingTop();
        int initialPaddingBottom = mainView.getPaddingBottom();
        int initialPaddingLeft = mainView.getPaddingLeft();
        int initialPaddingRight = mainView.getPaddingRight();

        ViewCompat.setOnApplyWindowInsetsListener(mainView, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(
                initialPaddingLeft + systemBars.left,
                initialPaddingTop + systemBars.top,
                initialPaddingRight + systemBars.right,
                initialPaddingBottom + systemBars.bottom
            );
            return insets;
        });

        // Initialize Views
        ImageButton btnBack = findViewById(R.id.btn_back);
        cardNever = findViewById(R.id.card_never_smoked);
        cardFormer = findViewById(R.id.card_former_smoker);
        cardCurrent = findViewById(R.id.card_current_smoker);
        containerPackYears = findViewById(R.id.container_pack_years);
        etPackYears = findViewById(R.id.et_pack_years);
        AppCompatButton btnContinue = findViewById(R.id.btn_continue);

        // Selection Logic
        View.OnClickListener selectionListener = v -> {
            // Reset all
            cardNever.setSelected(false);
            cardFormer.setSelected(false);
            cardCurrent.setSelected(false);

            // Set selected
            v.setSelected(true);

            if (v.getId() == R.id.card_never_smoked) {
                selectedStatus = "Never";
                containerPackYears.setVisibility(View.GONE);
            } else if (v.getId() == R.id.card_former_smoker) {
                selectedStatus = "Former";
                containerPackYears.setVisibility(View.VISIBLE);
            } else if (v.getId() == R.id.card_current_smoker) {
                selectedStatus = "Current";
                containerPackYears.setVisibility(View.VISIBLE);
            }
        };

        cardNever.setOnClickListener(selectionListener);
        cardFormer.setOnClickListener(selectionListener);
        cardCurrent.setOnClickListener(selectionListener);

        // Default selection (optional, or force user to select)
        // Currently no default selected

        // Listeners
        btnBack.setOnClickListener(v -> finish());

        btnContinue.setOnClickListener(v -> {
            if (selectedStatus.isEmpty()) {
                android.widget.Toast.makeText(this, "Please select your smoking status", android.widget.Toast.LENGTH_SHORT).show();
            } else {
                // Save to Room Database
                try {
                    String packYearsStr = etPackYears.getText().toString().trim();
                    android.content.SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
                    String username = prefs.getString("username", "");
                    com.simats.lungsapp.data.AppDatabase db = com.simats.lungsapp.data.AppDatabase.getInstance(this);
                    com.simats.lungsapp.data.UserProfileEntity profile = db.userProfileDao().getProfileByUsername(username);

                    if (profile == null) {
                        profile = new com.simats.lungsapp.data.UserProfileEntity();
                        profile.username = username;
                        profile.smokingStatus = selectedStatus;
                        profile.packYears = packYearsStr;
                        profile.createdAt = System.currentTimeMillis();
                        profile.updatedAt = System.currentTimeMillis();
                        db.userProfileDao().insertOrUpdate(profile);
                    } else {
                        db.userProfileDao().updateSmokingHistory(profile.id, selectedStatus, packYearsStr, System.currentTimeMillis());
                    }
                    android.util.Log.d("ROOM", "Smoking saved: " + selectedStatus);
                    // Data saved locally
                } catch (Exception e) {
                    android.util.Log.e("ROOM", "Error saving smoking: " + e.getMessage());
                }

                // Navigate to Step 4: Respiratory Rate
                Intent intent = new Intent(SmokingHistoryActivity.this, RespiratoryRateActivity.class);
                startActivity(intent);
            }
        });
    }
}
