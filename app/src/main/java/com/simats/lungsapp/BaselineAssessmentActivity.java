package com.simats.lungsapp;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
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
        View mainView = findViewById(android.R.id.content);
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
            // Save to Room Database
            try {
                com.simats.lungsapp.data.AppDatabase db = com.simats.lungsapp.data.AppDatabase.getInstance(this);
                com.simats.lungsapp.data.UserProfileEntity profile = db.userProfileDao().getProfile();

                if (profile == null) {
                    profile = new com.simats.lungsapp.data.UserProfileEntity();
                    profile.baselineHoldTimeSec = seconds;
                    profile.createdAt = System.currentTimeMillis();
                    profile.updatedAt = System.currentTimeMillis();
                    db.userProfileDao().insertOrUpdate(profile);
                } else {
                    db.userProfileDao().updateBaselineAssessment(profile.id, seconds, System.currentTimeMillis());
                }
                android.util.Log.d("ROOM", "Baseline saved: " + seconds + "s");

                // ========== SYNC FULL PROFILE TO DJANGO BACKEND ==========
                // Re-read the updated profile with ALL fields
                profile = db.userProfileDao().getProfile();
                
                android.content.SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
                String deviceId = prefs.getString("device_id", "android_unknown");
                String username = prefs.getString("username", "");

                com.google.gson.JsonObject profileJson = new com.google.gson.JsonObject();
                profileJson.addProperty("device_id", deviceId);
                profileJson.addProperty("username", username);
                if (profile.age > 0) profileJson.addProperty("age", profile.age);
                if (profile.gender != null) profileJson.addProperty("gender", profile.gender);
                if (profile.height > 0) profileJson.addProperty("height", (int) profile.height);
                if (profile.weight > 0) profileJson.addProperty("weight", (int) profile.weight);
                if (profile.condition != null) profileJson.addProperty("condition", profile.condition);
                profileJson.addProperty("baseline_hold_time_sec", seconds);

                android.widget.Toast.makeText(this, "Syncing profile to Cloud...", android.widget.Toast.LENGTH_SHORT).show();

                // Safety timeout
                final boolean[] handled = {false};
                Runnable navigateToMain = () -> {
                    if (!handled[0]) {
                        handled[0] = true;
                        Intent intent = new Intent(BaselineAssessmentActivity.this, MainActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                        finish();
                    }
                };
                handler.postDelayed(navigateToMain, 3000); // 3s safety timeout

                com.simats.lungsapp.api.RetrofitClient.getApiService().postProfile(profileJson).enqueue(
                    new retrofit2.Callback<Void>() {
                        @Override
                        public void onResponse(retrofit2.Call<Void> call, retrofit2.Response<Void> response) {
                            handler.removeCallbacks(navigateToMain);
                            handler.post(() -> {
                                if (response.isSuccessful()) {
                                    android.util.Log.d("SYNC", "Full profile synced successfully!");
                                    android.widget.Toast.makeText(BaselineAssessmentActivity.this, "☁️ Profile Synced!", android.widget.Toast.LENGTH_SHORT).show();
                                } else {
                                    android.util.Log.e("SYNC", "Profile sync failed: " + response.code());
                                    android.widget.Toast.makeText(BaselineAssessmentActivity.this, "Profile sync failed: " + response.code(), android.widget.Toast.LENGTH_LONG).show();
                                }
                                navigateToMain.run();
                            });
                        }

                        @Override
                        public void onFailure(retrofit2.Call<Void> call, Throwable t) {
                            handler.removeCallbacks(navigateToMain);
                            handler.post(() -> {
                                android.util.Log.e("SYNC", "Profile sync error: " + t.getMessage());
                                android.widget.Toast.makeText(BaselineAssessmentActivity.this, "Network Error: " + t.getMessage(), android.widget.Toast.LENGTH_LONG).show();
                                navigateToMain.run();
                            });
                        }
                    }
                );

            } catch (Exception e) {
                android.util.Log.e("ROOM", "Error saving baseline: " + e.getMessage());
                // Navigate even if there's an error
                Intent intent = new Intent(BaselineAssessmentActivity.this, MainActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            }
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
        btnStartTest.setBackgroundTintList(getColorStateList(R.color.brand_primary));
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
