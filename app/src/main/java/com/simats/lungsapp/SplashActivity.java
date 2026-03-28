package com.simats.lungsapp;

import android.view.View;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class SplashActivity extends AppCompatActivity {

    private Handler handler;
    private Runnable runnable;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // Load and Apply Dark Mode Preference
        android.content.SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
        boolean isDarkMode = prefs.getBoolean("is_dark_mode", false);
        if (isDarkMode) {
            androidx.appcompat.app.AppCompatDelegate.setDefaultNightMode(androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_YES);
        } else {
            androidx.appcompat.app.AppCompatDelegate.setDefaultNightMode(androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_NO);
        }
        
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_splash);
        
        // Generate or fetch Device ID
        String deviceId = prefs.getString("device_id", null);
        if (deviceId == null) {
            deviceId = "android_" + java.util.UUID.randomUUID().toString().substring(0, 8);
            prefs.edit().putString("device_id", deviceId).apply();
        }
        
        // Initialize/Update Local DB with Device ID
        final String finalDeviceId = deviceId;
        com.simats.lungsapp.data.AppDatabase db = com.simats.lungsapp.data.AppDatabase.getInstance(this);
        new Thread(() -> {
            com.simats.lungsapp.data.UserProfileEntity profile = db.userProfileDao().getProfile();
            if (profile == null) {
                profile = new com.simats.lungsapp.data.UserProfileEntity();
                profile.deviceId = finalDeviceId;
                profile.createdAt = System.currentTimeMillis();
                profile.updatedAt = System.currentTimeMillis();
                db.userProfileDao().insertOrUpdate(profile);
            } else if (profile.deviceId == null) {
                profile.deviceId = finalDeviceId;
                db.userProfileDao().insertOrUpdate(profile);
            }
        }).start();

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

        // Auto-login if "Remember Me" was checked
        boolean isRemembered = prefs.getBoolean("remember_me", false);
        String savedUsername = prefs.getString("username", null);

        handler = new Handler(Looper.getMainLooper());
        runnable = () -> {
            Intent intent;
            if (isRemembered && savedUsername != null) {
                // Skip LoginActivity and go to MainActivity (or Onboarding if first time)
                intent = new Intent(SplashActivity.this, MainActivity.class);
            } else {
                intent = new Intent(SplashActivity.this, LoginActivity.class);
            }
            startActivity(intent);
            finish();
        };
        handler.postDelayed(runnable, 2000);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (handler != null && runnable != null) {
            handler.removeCallbacks(runnable);
        }
    }
}
