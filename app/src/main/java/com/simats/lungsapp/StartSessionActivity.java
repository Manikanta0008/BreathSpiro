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
    private TextView tvDuration, tvTarget, tvCycles;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        try {
            EdgeToEdge.enable(this);
            setContentView(R.layout.activity_start_session);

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
            ImageView btnBack = findViewById(R.id.btn_back);
            checkSeated = findViewById(R.id.check_seated);
            checkRelaxed = findViewById(R.id.check_relaxed);
            checkReady = findViewById(R.id.check_ready);
            btnBegin = findViewById(R.id.btn_begin_training);
            tvHint = findViewById(R.id.tv_hint);
            View btnSettings = findViewById(R.id.btn_settings);

            tvDuration = findViewById(R.id.tv_start_duration);
            tvTarget = findViewById(R.id.tv_start_target);
            tvCycles = findViewById(R.id.tv_start_cycles);

            if (btnSettings != null) {
                btnSettings.setOnClickListener(v -> {
                    Intent intent = new Intent(StartSessionActivity.this, TrainingSettingsActivity.class);
                    startActivity(intent);
                });
            }

            // View Guide Button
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

            // Start Button Listener - Goes to TrainingActivity (the cycles page)
            if (btnBegin != null) {
                btnBegin.setOnClickListener(v -> {
                    Intent intent = new Intent(StartSessionActivity.this, TrainingActivity.class);
                    startActivity(intent);
                    finish(); // Usually we don't want to come back to the checklist
                });
            }
            
            // Initial state validation
            validateChecklist();
            
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Error in StartSession: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void validateChecklist() {
        boolean allChecked = checkSeated.isChecked() && checkRelaxed.isChecked() && checkReady.isChecked();
        
        btnBegin.setEnabled(allChecked);
        btnBegin.setAlpha(allChecked ? 1.0f : 0.5f);
        tvHint.setVisibility(allChecked ? View.GONE : View.VISIBLE);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadSessionData();
    }

    private void loadSessionData() {
        android.content.SharedPreferences trainPrefs = getSharedPreferences(
                TrainingSettingsActivity.PREFS_NAME, MODE_PRIVATE);

        int totalCycles = trainPrefs.getInt(TrainingSettingsActivity.KEY_BREATHS,
                TrainingSettingsActivity.DEFAULT_BREATHS);
        int targetVolume = trainPrefs.getInt(TrainingSettingsActivity.KEY_TARGET_VOLUME,
                TrainingSettingsActivity.DEFAULT_VOLUME);

        // rough time estimate
        int totalMin = Math.max(1, (totalCycles * 16) / 60);

        if (tvDuration != null) tvDuration.setText(totalMin + " min");
        if (tvTarget != null) tvTarget.setText(targetVolume + " ml");
        if (tvCycles != null) tvCycles.setText(String.valueOf(totalCycles));
    }
}
