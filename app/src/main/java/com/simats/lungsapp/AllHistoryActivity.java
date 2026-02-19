package com.simats.lungsapp;

import android.os.Bundle;
import android.widget.ImageView;
import androidx.appcompat.app.AppCompatActivity;

public class AllHistoryActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_all_history);

        ImageView btnBack = findViewById(R.id.btn_back);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        setupHistoryItem(R.id.card_oct, "October 2023");
        setupHistoryItem(R.id.card_sep, "September 2023");
        setupHistoryItem(R.id.card_aug, "August 2023");
    }

    private void setupHistoryItem(int cardId, String monthTitle) {
        android.view.View card = findViewById(cardId);
        if (card != null) {
            card.setOnClickListener(v -> {
                android.content.Intent intent = new android.content.Intent(this, RecentSessionsActivity.class);
                startActivity(intent);
            });
            card.setClickable(true);
        }
    }
}
