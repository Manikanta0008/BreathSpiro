package com.simats.lungsapp;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;

import java.util.Locale;

public class BaselineAssessmentActivity extends AppCompatActivity {

    private boolean isTesting = false;
    private int seconds = 0;
    private Handler handler;
    private Runnable timerRunnable;
    private TextView timerText, statusText;
    private MaterialButton btnStartTest;
    private Button btnContinue;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_baseline_assessment);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize Views
        ImageButton btnBack = findViewById(R.id.btn_back);
        timerText = findViewById(R.id.timer_text);
        statusText = findViewById(R.id.status_text);
        btnStartTest = findViewById(R.id.btn_start_test);
        btnContinue = findViewById(R.id.btn_continue);

        handler = new Handler(Looper.getMainLooper());

        btnBack.setOnClickListener(v -> finish());

        btnStartTest.setOnClickListener(v -> {
            if (!isTesting) {
                startTest();
            } else {
                stopTest();
            }
        });

        btnContinue.setOnClickListener(v -> {
            // Navigate to Main Activity (Assessment Complete)
            Intent intent = new Intent(BaselineAssessmentActivity.this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }

    private void startTest() {
        isTesting = true;
        seconds = 0;
        btnStartTest.setText("Stop");
        btnStartTest.setBackgroundTintList(getColorStateList(android.R.color.holo_red_light));
        statusText.setText("Holding Breath...");
        btnContinue.setEnabled(false);
        btnContinue.setAlpha(0.5f);
        
        // Start Timer
        timerRunnable = new Runnable() {
            @Override
            public void run() {
                updateTimerUI();
                seconds++;
                handler.postDelayed(this, 1000);
            }
        };
        handler.post(timerRunnable);
    }

    private void stopTest() {
        isTesting = false;
        handler.removeCallbacks(timerRunnable);
        
        btnStartTest.setText("Retake");
        btnStartTest.setBackgroundTintList(getColorStateList(R.color.brand_primary_blue));
        statusText.setText("Assessment Complete!");
        
        btnContinue.setEnabled(true);
        btnContinue.setAlpha(1.0f);
    }

    private void updateTimerUI() {
        int minutes = seconds / 60;
        int secs = seconds % 60;
        String timeString = String.format(Locale.getDefault(), "%02d:%02d", minutes, secs);
        timerText.setText(timeString);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (handler != null && timerRunnable != null) {
            handler.removeCallbacks(timerRunnable);
        }
    }
}
