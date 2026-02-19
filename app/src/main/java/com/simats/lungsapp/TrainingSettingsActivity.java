package com.simats.lungsapp;

import android.os.Bundle;
import android.widget.ImageView;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class TrainingSettingsActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_training_settings);

        // Hide ActionBar
        if (getSupportActionBar() != null) {
             getSupportActionBar().hide();
        }

        // Back Button
        ImageView btnBack = findViewById(R.id.btn_back);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        // Apply Button
        View btnApply = findViewById(R.id.btn_apply_settings);
        if (btnApply != null) {
            btnApply.setOnClickListener(v -> {
                Toast.makeText(this, "Settings Applied Successfully", Toast.LENGTH_SHORT).show();
                android.content.Intent intent = new android.content.Intent(TrainingSettingsActivity.this, StartSessionActivity.class);
                intent.setFlags(android.content.Intent.FLAG_ACTIVITY_CLEAR_TOP | android.content.Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
                finish();
            });
        }

        // Use Recommended Settings Button
        View btnRecommended = findViewById(R.id.btn_use_recommended);
        if (btnRecommended != null) {
            btnRecommended.setOnClickListener(v -> {
                Toast.makeText(this, "Recommended Settings Applied", Toast.LENGTH_SHORT).show();
                // Navigate to StartSessionActivity (Training Session Page / Prep)
                android.content.Intent intent = new android.content.Intent(TrainingSettingsActivity.this, StartSessionActivity.class);
                intent.setFlags(android.content.Intent.FLAG_ACTIVITY_CLEAR_TOP | android.content.Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
                finish();
            });
        }
    }
}
