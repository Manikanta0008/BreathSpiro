package com.simats.lungsapp;

import android.view.View;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.ImageButton;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class RespiratoryRateActivity extends AppCompatActivity {

    private TextView tvBreathCount;
    private TextView tvCounterLabel;
    private TextView tvBpmValue;
    private TextView tvBpmStatus; 
    private SeekBar seekbarBpm;
    private ImageButton btnPlay;
    private ImageButton btnReset;
    private ImageButton btnAdd;

    private int breathCount = 0;        
    private int calculatedBpm = 0;      
    private int sliderBpm = 16;         
    private boolean isTimerRunning = false;
    private boolean measurementDone = false;
    private boolean sliderTouched = false;  

    private Handler handler = new Handler(Looper.getMainLooper());
    private int secondsRemaining = 30;  

    private Runnable timerRunnable = new Runnable() {
        @Override
        public void run() {
            if (secondsRemaining > 0) {
                secondsRemaining--;
                tvCounterLabel.setText("Time remaining: " + secondsRemaining + "s");
                handler.postDelayed(this, 1000);
            } else {
                stopTimer();
                calculatedBpm = breathCount * 2;  
                measurementDone = true;
                tvCounterLabel.setText("Measured: " + calculatedBpm + " bpm");
                tvCounterLabel.setTextColor(Color.parseColor("#4CAF50")); // Green for success
                
                tvBpmValue.setText(calculatedBpm + " bpm");
                updateBpmStatus(calculatedBpm, false);
                
                Toast.makeText(RespiratoryRateActivity.this,
                        "Measurement Complete: " + calculatedBpm + " bpm", Toast.LENGTH_LONG).show();
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_respiratory_rate);
        View mainView = findViewById(R.id.main);
        
        ViewCompat.setOnApplyWindowInsetsListener(mainView, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize Views
        ImageButton btnBack = findViewById(R.id.btn_back);
        tvBreathCount = findViewById(R.id.tv_breath_count);
        tvCounterLabel = findViewById(R.id.tv_counter_label);
        tvBpmValue = findViewById(R.id.tv_bpm_value);
        tvBpmStatus = findViewById(R.id.tv_bpm_status); 
        seekbarBpm = findViewById(R.id.seekbar_bpm);
        btnPlay = findViewById(R.id.btn_play);
        btnReset = findViewById(R.id.btn_reset);
        btnAdd = findViewById(R.id.btn_add);
        AppCompatButton btnContinue = findViewById(R.id.btn_continue);

        // Initial setup
        updateBreathDisplay();
        tvBpmValue.setText("-- bpm");
        tvBpmStatus.setText("Waiting for input...");
        tvBpmStatus.setTextColor(Color.GRAY);
        seekbarBpm.setProgress(16);

        btnBack.setOnClickListener(v -> finish());

        btnPlay.setOnClickListener(v -> {
            if (isTimerRunning) {
                stopTimer();
                tvCounterLabel.setText("Paused. Reset to start over.");
            } else {
                startTimer();
            }
        });

        btnReset.setOnClickListener(v -> resetCounter());

        btnAdd.setOnClickListener(v -> {
            if (isTimerRunning) {
                breathCount++;
                updateBreathDisplay();
            } else {
                Toast.makeText(this, "Press Play to start counting", Toast.LENGTH_SHORT).show();
            }
        });

        seekbarBpm.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser) {
                    sliderBpm = Math.max(8, progress);
                    tvBpmValue.setText(sliderBpm + " bpm");
                    updateBpmStatus(sliderBpm, true); // true = manual entry
                    
                    sliderTouched = true;
                    measurementDone = false; 
                    tvCounterLabel.setText("Manual Entry Mode");
                    tvCounterLabel.setTextColor(Color.parseColor("#757575")); // Grey
                }
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        btnContinue.setOnClickListener(v -> {
            if (!measurementDone && !sliderTouched) {
                Toast.makeText(this, "Please count your breaths or enter manually", Toast.LENGTH_SHORT).show();
                return;
            }

            int finalBpm = measurementDone ? calculatedBpm : sliderBpm;
            saveAndContinue(finalBpm);
        });
    }

    private void updateBpmStatus(int bpm, boolean isManual) {
        if (tvBpmStatus == null) return;
        
        String statusPrefix = isManual ? "(Manual) " : "";
        if (bpm < 12) {
            tvBpmStatus.setText(statusPrefix + "Slow (Bradypnea)");
            tvBpmStatus.setTextColor(Color.parseColor("#FF9800"));
        } else if (bpm <= 20) {
            tvBpmStatus.setText(statusPrefix + "Normal");
            tvBpmStatus.setTextColor(Color.parseColor("#4CAF50"));
        } else {
            tvBpmStatus.setText(statusPrefix + "Fast (Tachypnea)");
            tvBpmStatus.setTextColor(Color.parseColor("#F44336"));
        }
    }

    private void startTimer() {
        isTimerRunning = true;
        measurementDone = false;
        sliderTouched = false;
        seekbarBpm.setEnabled(false); // Lock slider while measuring
        btnPlay.setImageResource(R.drawable.ic_pause_white);
        tvCounterLabel.setText("Counting...");
        tvCounterLabel.setTextColor(Color.BLACK);
        handler.postDelayed(timerRunnable, 1000);
    }

    private void stopTimer() {
        isTimerRunning = false;
        seekbarBpm.setEnabled(true); // Unlock slider when stopped
        btnPlay.setImageResource(R.drawable.ic_play_white);
        handler.removeCallbacks(timerRunnable);
    }

    private void resetCounter() {
        stopTimer();
        secondsRemaining = 30;
        breathCount = 0;
        calculatedBpm = 0;
        measurementDone = false;
        sliderTouched = false;
        tvCounterLabel.setText("Breath Counter");
        tvCounterLabel.setTextColor(Color.GRAY);
        tvBpmValue.setText("-- bpm");
        tvBpmStatus.setText("Waiting for input...");
        tvBpmStatus.setTextColor(Color.GRAY);
        updateBreathDisplay();
    }

    private void updateBreathDisplay() {
        tvBreathCount.setText(String.valueOf(breathCount));
    }

    private void saveAndContinue(int bpm) {
        try {
            android.content.SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
            String username = prefs.getString("username", "");
            com.simats.lungsapp.data.AppDatabase db = com.simats.lungsapp.data.AppDatabase.getInstance(this);
            com.simats.lungsapp.data.UserProfileEntity profile = db.userProfileDao().getProfileByUsername(username);

            if (profile == null) {
                profile = new com.simats.lungsapp.data.UserProfileEntity();
                profile.username = username;
                profile.respiratoryRate = bpm;
                profile.createdAt = System.currentTimeMillis();
                db.userProfileDao().insertOrUpdate(profile);
            } else {
                db.userProfileDao().updateRespiratoryRate(profile.id, bpm, System.currentTimeMillis());
            }
            // Data saved locally
        } catch (Exception e) {
            android.util.Log.e("ROOM", "Error saving rate: " + e.getMessage());
        }

        startActivity(new Intent(this, SpO2Activity.class));
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacks(timerRunnable);
    }
}
