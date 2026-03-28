package com.simats.lungsapp;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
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

public class MuscleStrengthActivity extends AppCompatActivity {

    private LinearLayout layoutSimpleView;
    private LinearLayout layoutAdvancedView;
    private TextView tabSimple;
    private TextView tabAdvanced;
    
    // Simple Mode Data
    private List<StrengthItem> strengthItems;
    private int selectedPosition = -1;

    // Advanced Mode Data
    private EditText etMip;
    private EditText etMep;

    private boolean isSimpleMode = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_muscle_strength);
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
        layoutSimpleView = findViewById(R.id.layout_simple_view);
        layoutAdvancedView = findViewById(R.id.layout_advanced_view);
        tabSimple = findViewById(R.id.tab_simple);
        tabAdvanced = findViewById(R.id.tab_advanced);
        etMip = findViewById(R.id.et_mip);
        etMep = findViewById(R.id.et_mep);
        AppCompatButton btnComplete = findViewById(R.id.btn_complete);

        // Setup Data and UI
        setupStrengthItems();
        renderSimpleList();
        updateToggleState();

        // Listeners
        btnBack.setOnClickListener(v -> finish());

        tabSimple.setOnClickListener(v -> {
            if (!isSimpleMode) {
                isSimpleMode = true;
                updateToggleState();
            }
        });

        tabAdvanced.setOnClickListener(v -> {
            if (isSimpleMode) {
                isSimpleMode = false;
                updateToggleState();
            }
        });

        btnComplete.setOnClickListener(v -> {
            if (validateInput()) {
                completeSetup();
            }
        });
    }

    private void updateToggleState() {
        if (isSimpleMode) {
            tabSimple.setBackgroundResource(R.drawable.bg_toggle_active);
            tabSimple.setTextColor(Color.WHITE);
            tabAdvanced.setBackgroundResource(R.drawable.bg_toggle_inactive);
            tabAdvanced.setTextColor(getColor(R.color.brand_text_secondary)); // or parseColor("#757575")

            layoutSimpleView.setVisibility(View.VISIBLE);
            layoutAdvancedView.setVisibility(View.GONE);
        } else {
            tabSimple.setBackgroundResource(R.drawable.bg_toggle_inactive);
            tabSimple.setTextColor(getColor(R.color.brand_text_secondary));
            tabAdvanced.setBackgroundResource(R.drawable.bg_toggle_active);
            tabAdvanced.setTextColor(Color.WHITE);

            layoutSimpleView.setVisibility(View.GONE);
            layoutAdvancedView.setVisibility(View.VISIBLE);
        }
    }

    private void setupStrengthItems() {
        strengthItems = new ArrayList<>();
        strengthItems.add(new StrengthItem("1", "Very Weak", "Significant difficulty breathing", "#F44336"));
        strengthItems.add(new StrengthItem("2", "Weak", "Noticeable breathing difficulty", "#FF9800"));
        strengthItems.add(new StrengthItem("3", "Moderate", "Some effort required", "#FFC107"));
        strengthItems.add(new StrengthItem("4", "Good", "Comfortable breathing", "#8BC34A"));
        strengthItems.add(new StrengthItem("5", "Strong", "Easy, effortless breathing", "#4CAF50"));
    }

    private void renderSimpleList() {
        layoutSimpleView.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(this);

        for (int i = 0; i < strengthItems.size(); i++) {
            StrengthItem item = strengthItems.get(i);
            View itemView = inflater.inflate(R.layout.item_strength_level, layoutSimpleView, false);

            TextView tvLevel = itemView.findViewById(R.id.tv_level_number);
            TextView tvTitle = itemView.findViewById(R.id.tv_title);
            TextView tvSubtitle = itemView.findViewById(R.id.tv_subtitle);
            View container = itemView.findViewById(R.id.card_container);

            tvLevel.setText(item.level);
            tvTitle.setText(item.title);
            tvSubtitle.setText(item.subtitle);
            tvLevel.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor(item.colorCode)));

            boolean isSelected = (i == selectedPosition);
            container.setSelected(isSelected);

            int finalI = i;
            container.setOnClickListener(v -> {
                selectedPosition = finalI;
                renderSimpleList();
            });

            layoutSimpleView.addView(itemView);
        }
    }

    private boolean validateInput() {
        if (isSimpleMode) {
            if (selectedPosition == -1) {
                Toast.makeText(this, "Please select a strength level", Toast.LENGTH_SHORT).show();
                return false;
            }
        } else {
           // Advanced mode validation (optional)
           // For now, let's say inputs can be empty or we just warn?
           // The user design shows inputs placeholder. Let's enforce non-empty for realism?
           // "Complete Setup" usually implies valid data.
           /*
           if (etMip.getText().toString().isEmpty() || etMep.getText().toString().isEmpty()) {
               Toast.makeText(this, "Please enter MIP/MEP values", Toast.LENGTH_SHORT).show();
               return false;
           }
           */
        }
        return true;
    }

    private void completeSetup() {
        // Save to Room Database
        try {
            com.simats.lungsapp.data.AppDatabase db = com.simats.lungsapp.data.AppDatabase.getInstance(this);
            com.simats.lungsapp.data.UserProfileEntity profile = db.userProfileDao().getProfile();

            String level = "";
            String title = "";
            float mip = 0;
            float mep = 0;

            if (isSimpleMode && selectedPosition >= 0 && selectedPosition < strengthItems.size()) {
                StrengthItem item = strengthItems.get(selectedPosition);
                level = item.level;
                title = item.title;
            } else if (!isSimpleMode) {
                String mipStr = etMip.getText().toString().trim();
                String mepStr = etMep.getText().toString().trim();
                if (!mipStr.isEmpty()) mip = Float.parseFloat(mipStr);
                if (!mepStr.isEmpty()) mep = Float.parseFloat(mepStr);
                level = "Advanced";
                title = "MIP/MEP";
            }

            if (profile == null) {
                profile = new com.simats.lungsapp.data.UserProfileEntity();
                profile.muscleStrengthLevel = level;
                profile.muscleStrengthTitle = title;
                profile.mipValue = mip;
                profile.mepValue = mep;
                profile.createdAt = System.currentTimeMillis();
                profile.updatedAt = System.currentTimeMillis();
                db.userProfileDao().insertOrUpdate(profile);
            } else {
                db.userProfileDao().updateMuscleStrength(profile.id, level, title, mip, mep, System.currentTimeMillis());
            }
            android.util.Log.d("ROOM", "Muscle strength saved: " + level + " " + title);
            // Data saved locally
        } catch (Exception e) {
            android.util.Log.e("ROOM", "Error saving muscle strength: " + e.getMessage());
        }

        // Navigate to Main Dashboard
        Intent intent = new Intent(MuscleStrengthActivity.this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private static class StrengthItem {
        String level;
        String title;
        String subtitle;
        String colorCode;

        StrengthItem(String level, String title, String subtitle, String colorCode) {
            this.level = level;
            this.title = title;
            this.subtitle = subtitle;
            this.colorCode = colorCode;
        }
    }
}
