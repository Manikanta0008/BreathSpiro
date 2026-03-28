package com.simats.lungsapp;

import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.List;

public class DyspneaScoreActivity extends AppCompatActivity {

    private LinearLayout listContainer;
    private List<BorgItem> borgItems;
    private int selectedPosition = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_dyspnea_score);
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
        listContainer = findViewById(R.id.list_container);
        AppCompatButton btnContinue = findViewById(R.id.btn_continue);

        // Setup Data
        setupBorgItems();
        renderList();

        // Listeners
        btnBack.setOnClickListener(v -> finish());

        btnContinue.setOnClickListener(v -> {
            if (selectedPosition != -1) {
                navigateNext();
            } else {
                Toast.makeText(this, "Please select a rating", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupBorgItems() {
        borgItems = new ArrayList<>();
        borgItems.add(new BorgItem("0", "Nothing at all", "#4CAF50")); // Placeholder/Green
        borgItems.add(new BorgItem("0.5", "Very, very slight", "#4CAF50")); // Green
        borgItems.add(new BorgItem("1", "Very slight", "#8BC34A")); // Light Green
        borgItems.add(new BorgItem("2", "Slight", "#CDDC39")); // Lime Green
        borgItems.add(new BorgItem("3", "Moderate", "#FFEB3B")); // Yellow
        borgItems.add(new BorgItem("4", "Somewhat severe", "#FFC107")); // Amber
        borgItems.add(new BorgItem("5", "Severe", "#FF9800")); // Orange
        borgItems.add(new BorgItem("6", "Severe", "#FF9800")); // Orange
        borgItems.add(new BorgItem("7", "Very severe", "#F44336")); // Red
        borgItems.add(new BorgItem("8", "Very severe", "#F44336")); // Red
        borgItems.add(new BorgItem("9", "Very, very severe", "#D32F2F")); // Dark Red
        borgItems.add(new BorgItem("10", "Maximal", "#B71C1C")); // Darker Red
    }

    private void renderList() {
        listContainer.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(this);

        for (int i = 0; i < borgItems.size(); i++) {
            BorgItem item = borgItems.get(i);
            View itemView = inflater.inflate(R.layout.item_borg_scale, listContainer, false);

            TextView tvRating = itemView.findViewById(R.id.tv_rating);
            TextView tvDescription = itemView.findViewById(R.id.tv_description);
            View container = itemView.findViewById(R.id.card_container);

            tvRating.setText(item.rating);
            tvDescription.setText(item.description);
            tvRating.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor(item.colorCode)));

            // Selection State
            boolean isSelected = (i == selectedPosition);
            container.setSelected(isSelected);
            
            // Highlight selected item more if needed? Layout handles bg change

            int finalI = i;
            container.setOnClickListener(v -> {
                selectedPosition = finalI;
                renderList();
            });

            listContainer.addView(itemView);
        }
    }

    private void navigateNext() {
        // Save to Room Database
        try {
            if (selectedPosition != -1 && selectedPosition < borgItems.size()) {
                BorgItem selected = borgItems.get(selectedPosition);
                com.simats.lungsapp.data.AppDatabase db = com.simats.lungsapp.data.AppDatabase.getInstance(this);
                com.simats.lungsapp.data.UserProfileEntity profile = db.userProfileDao().getProfile();

                if (profile == null) {
                    profile = new com.simats.lungsapp.data.UserProfileEntity();
                    profile.dyspneaScore = selected.rating;
                    profile.dyspneaDescription = selected.description;
                    profile.createdAt = System.currentTimeMillis();
                    profile.updatedAt = System.currentTimeMillis();
                    db.userProfileDao().insertOrUpdate(profile);
                } else {
                    db.userProfileDao().updateDyspneaScore(profile.id, selected.rating, selected.description, System.currentTimeMillis());
                }
                android.util.Log.d("ROOM", "Dyspnea saved: " + selected.rating);
                // Data saved locally
            }
        } catch (Exception e) {
            android.util.Log.e("ROOM", "Error saving dyspnea: " + e.getMessage());
        }

        // Navigate to Step 7: Muscle Strength
        Intent intent = new Intent(DyspneaScoreActivity.this, MuscleStrengthActivity.class);
        startActivity(intent);
    }

    private static class BorgItem {
        String rating;
        String description;
        String colorCode;

        BorgItem(String rating, String description, String colorCode) {
            this.rating = rating;
            this.description = description;
            this.colorCode = colorCode;
        }
    }
}
