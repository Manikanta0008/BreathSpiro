package com.simats.lungsapp;

import android.os.Bundle;
import android.widget.ImageView;
import androidx.appcompat.app.AppCompatActivity;

public class WeeklyOverviewActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_weekly_overview);

        // Hide ActionBar
        if (getSupportActionBar() != null) {
             getSupportActionBar().hide();
        }

        ImageView btnBack = findViewById(R.id.btn_back);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> {
                // Return to previous screen (ProgressFragment)
                finish();
            });
        }
    }
}
