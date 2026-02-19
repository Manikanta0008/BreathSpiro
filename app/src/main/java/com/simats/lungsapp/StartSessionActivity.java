package com.simats.lungsapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.CheckedTextView;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class StartSessionActivity extends AppCompatActivity {

    private CheckedTextView checkSeated, checkRelaxed, checkReady;
    private AppCompatButton btnBegin;
    private TextView tvHint;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        try {
            setContentView(R.layout.activity_start_session);

            // Initialize Views
            ImageView btnBack = findViewById(R.id.btn_back);
            checkSeated = findViewById(R.id.check_seated);
            checkRelaxed = findViewById(R.id.check_relaxed);
            checkReady = findViewById(R.id.check_ready);
            btnBegin = findViewById(R.id.btn_begin_training);
            tvHint = findViewById(R.id.tv_hint);
            View btnSettings = findViewById(R.id.btn_settings);

            if (btnSettings != null) {
                btnSettings.setOnClickListener(v -> {
                    Intent intent = new Intent(StartSessionActivity.this, TrainingSettingsActivity.class);
                    startActivity(intent);
                });
            }

            // View Guide Button - Routes to Info Page (Cycles/Ripples)
            View btnViewGuide = findViewById(R.id.btn_view_guide);
            if (btnViewGuide != null) {
                btnViewGuide.setOnClickListener(v -> {
                    startActivity(new Intent(StartSessionActivity.this, GuidedBreathingInfoActivity.class));
                });
            }

            // Back Navigation
            if (btnBack != null) {
                btnBack.setOnClickListener(v -> finish());
            }

            // Checklist Listeners
            View.OnClickListener checkListener = v -> {
                CheckedTextView ctv = (CheckedTextView) v;
                ctv.setChecked(!ctv.isChecked());
                validateChecklist();
            };

            if (checkSeated != null) checkSeated.setOnClickListener(checkListener);
            if (checkRelaxed != null) checkRelaxed.setOnClickListener(checkListener);
            if (checkReady != null) checkReady.setOnClickListener(checkListener);

            // Start Button Listener
            if (btnBegin != null) {
                btnBegin.setOnClickListener(v -> {
                    Toast.makeText(this, "Starting Session...", Toast.LENGTH_SHORT).show();
                    // Go to Interactive Page (Ring/Quick Session)
                    Intent intent = new Intent(StartSessionActivity.this, GuidedBreathingInteractiveActivity.class);
                    startActivity(intent);
                });
            }
            
            // Initial state validation
            validateChecklist();
            
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Error in StartSession: " + e.getMessage(), Toast.LENGTH_LONG).show();
            // Optional: finish() here if you want to close it safely, but keeping it open might show partial UI
        }
    }

    private void validateChecklist() {
        boolean allChecked = checkSeated.isChecked() && checkRelaxed.isChecked() && checkReady.isChecked();
        
        btnBegin.setEnabled(allChecked);
        // Change appearance to show disabled state visually if needed, though enabled=false usually handles it.
        // Keeping alpha change for clarity.
        btnBegin.setAlpha(allChecked ? 1.0f : 0.5f);
        tvHint.setVisibility(allChecked ? View.GONE : View.VISIBLE);
    }
}
