package com.simats.lungsapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

public class ExitConfirmationActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_exit_confirmation);

        // Hide ActionBar
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        Button btnExit = findViewById(R.id.btn_exit_app);
        Button btnCancel = findViewById(R.id.btn_cancel);

        btnExit.setOnClickListener(v -> {
            // Close the app
            finishAffinity(); // Closes all activities
            System.exit(0);
        });

        btnCancel.setOnClickListener(v -> {
            // Go back
            finish();
        });
    }
}
