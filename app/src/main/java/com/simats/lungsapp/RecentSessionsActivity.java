package com.simats.lungsapp;

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class RecentSessionsActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recent_sessions);
        
        ImageView btnBack = findViewById(R.id.btn_back);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }
        
        if (findViewById(R.id.btn_view_all) != null) {
            findViewById(R.id.btn_view_all).setOnClickListener(v -> {
                android.content.Intent intent = new android.content.Intent(this, AllHistoryActivity.class);
                startActivity(intent);
            });
        }

        // Setup click listeners for session items to navigate to Session Summary
        setupSessionItem(R.id.card_recent_1);
        setupSessionItem(R.id.card_recent_2);
        setupSessionItem(R.id.card_recent_3);
        setupSessionItem(R.id.card_recent_4);
    }

    private void setupSessionItem(int cardId) {
        android.view.View card = findViewById(cardId);
        if (card != null) {
            card.setOnClickListener(v -> {
                android.content.Intent intent = new android.content.Intent(this, SessionSummaryActivity.class);
                startActivity(intent);
            });
        }
    }
}
