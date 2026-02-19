package com.simats.lungsapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.ImageButton;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class SafetyDisclaimerActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_safety_disclaimer);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        ImageButton btnBack = findViewById(R.id.btn_back);
        btnBack.setOnClickListener(v -> finish());

        CheckBox checkBoxAgree = findViewById(R.id.checkbox_agree);
        Button btnUnderstand = findViewById(R.id.btn_understand);

        // Initial state
        btnUnderstand.setEnabled(false);
        btnUnderstand.setAlpha(0.5f);

        // Checkbox listener
        checkBoxAgree.setOnCheckedChangeListener((buttonView, isChecked) -> {
            btnUnderstand.setEnabled(isChecked);
            btnUnderstand.setAlpha(isChecked ? 1.0f : 0.5f);
        });

        btnUnderstand.setOnClickListener(v -> {
            Intent intent = new Intent(SafetyDisclaimerActivity.this, GetStartedActivity.class);
            startActivity(intent);
        });
    }
}
