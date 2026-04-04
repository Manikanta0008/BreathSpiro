package com.simats.lungsapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.content.Intent;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.List;

public class DiagnosisActivity extends AppCompatActivity {

    private LinearLayout listContainer;
    private List<ConditionItem> conditions;
    private int selectedPosition = -1; // -1 means none selected

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_diagnosis);
        // Fix: Use a more resilient inset listener that ADDs padding instead of overwriting it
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
        TextView btnContinue = findViewById(R.id.btn_continue);
        // Populate Data
        setupConditions();
        renderList();

        // Listeners
        btnBack.setOnClickListener(v -> finish());
        
        btnContinue.setOnClickListener(v -> {
            if (selectedPosition != -1) {
                saveDiagnosisData();
                navigateNext();
            } else {
                android.widget.Toast.makeText(this, "Please select a condition", android.widget.Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupConditions() {
        conditions = new ArrayList<>();
        conditions.add(new ConditionItem("COPD", "Chronic Obstructive Pulmonary Disease"));
        conditions.add(new ConditionItem("Asthma", "Bronchial asthma"));
        conditions.add(new ConditionItem("Post-COVID", "Recovery from COVID-19"));
        conditions.add(new ConditionItem("Post-Surgery", "Recovering from thoracic/abdominal surgery"));
        conditions.add(new ConditionItem("Neuromuscular", "Neuromuscular conditions"));
        conditions.add(new ConditionItem("General Wellness", "No specific condition"));
        conditions.add(new ConditionItem("Other", "Other respiratory condition"));
    }

    private void renderList() {
        listContainer.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(this);

        for (int i = 0; i < conditions.size(); i++) {
            ConditionItem item = conditions.get(i);
            View itemView = inflater.inflate(R.layout.item_condition_card, listContainer, false);

            TextView tvTitle = itemView.findViewById(R.id.tv_title);
            TextView tvSubtitle = itemView.findViewById(R.id.tv_subtitle);
            ImageView ivRadio = itemView.findViewById(R.id.iv_radio);
            View container = itemView.findViewById(R.id.card_container);

            tvTitle.setText(item.title);
            tvSubtitle.setText(item.subtitle);

            // Selection State
            boolean isSelected = (i == selectedPosition);
            container.setSelected(isSelected);
            ivRadio.setImageResource(isSelected ? R.drawable.ic_radio_checked : R.drawable.ic_radio_unchecked);

            int finalI = i;
            container.setOnClickListener(v -> {
                selectedPosition = finalI;
                renderList(); // Re-render to update UI (inefficient but simple for small list)
            });

            listContainer.addView(itemView);
        }
    }

    private void saveDiagnosisData() {
        if (selectedPosition != -1 && selectedPosition < conditions.size()) {
            String selectedCondition = conditions.get(selectedPosition).title;

            // Save to Room Database
            try {
                android.content.SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
                String username = prefs.getString("username", "");
                com.simats.lungsapp.data.AppDatabase db = com.simats.lungsapp.data.AppDatabase.getInstance(this);
                com.simats.lungsapp.data.UserProfileEntity profile = db.userProfileDao().getProfileByUsername(username);

                if (profile == null) {
                    profile = new com.simats.lungsapp.data.UserProfileEntity();
                    profile.username = username;
                    profile.condition = selectedCondition;
                    profile.createdAt = System.currentTimeMillis();
                    profile.updatedAt = System.currentTimeMillis();
                    db.userProfileDao().insertOrUpdate(profile);
                } else {
                    db.userProfileDao().updateCondition(profile.id, selectedCondition, System.currentTimeMillis());
                }

                android.util.Log.d("ROOM", "Condition saved: " + selectedCondition);
                // Data saved locally
            } catch (Exception e) {
                android.util.Log.e("ROOM", "Error saving condition: " + e.getMessage());
            }
        }
    }

    private void loadDiagnosisData() {
        android.content.SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        String savedCondition = prefs.getString("USER_CONDITION", null);
        
        if (savedCondition != null) {
            for (int i = 0; i < conditions.size(); i++) {
                if (conditions.get(i).title.equals(savedCondition)) {
                    selectedPosition = i;
                    break;
                }
            }
        }
    }

    private void navigateNext() {
        // Navigate to Step 3: Smoking History
        Intent intent = new Intent(DiagnosisActivity.this, SmokingHistoryActivity.class);
        startActivity(intent);
        // Do NOT finish properties if we want to allow back navigation without clearing stack, 
        // but typically forwards flow might clear recent history or keep it. 
        // Diagnosis -> Smoking. Back should work.
    }

    // Inner Class for Data
    private static class ConditionItem {
        String title;
        String subtitle;

        ConditionItem(String title, String subtitle) {
            this.title = title;
            this.subtitle = subtitle;
        }
    }
}
