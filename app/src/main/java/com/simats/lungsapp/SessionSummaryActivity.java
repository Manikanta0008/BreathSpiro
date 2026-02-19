package com.simats.lungsapp;

import android.os.Bundle;
import android.widget.ImageView;
import androidx.appcompat.app.AppCompatActivity;

public class SessionSummaryActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_session_summary);

        ImageView btnBack = findViewById(R.id.btn_back);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }
        
        // Handle Continue button to go to Goal Achieved screen
        if (findViewById(R.id.btn_continue) != null) {
            findViewById(R.id.btn_continue).setOnClickListener(v -> {
                android.content.Intent intent = new android.content.Intent(this, GoalAchievedActivity.class);
                startActivity(intent);
            });
        }
        
        // Handle View Details button
         if (findViewById(R.id.btn_view_details) != null) {
            findViewById(R.id.btn_view_details).setOnClickListener(v -> {
                android.content.Intent intent = new android.content.Intent(this, PerformanceAnalysisActivity.class);
                startActivity(intent);
            });
        }
    }
}
