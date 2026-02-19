package com.simats.lungsapp;

import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class MonthlyHistoryActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_monthly_history);

        ImageView btnBack = findViewById(R.id.btn_back);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        // Set title based on intent or static
        // We now rely on the XML to show "Recent Sessions" as per user request
        // TextView titleView = findViewById(R.id.tv_page_title);
        // if (titleView != null) {
        //      titleView.setText("Training History");
        // }
        // Setup click listeners for session items
        setupSessionItem(R.id.card_session_1);
        setupSessionItem(R.id.card_session_2);
        setupSessionItem(R.id.card_session_3);
        setupSessionItem(R.id.card_session_4);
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
