package com.simats.lungsapp;

import android.content.Intent;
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
    private SeekBar seekbarBpm;
    private ImageButton btnPlay;
    private ImageButton btnReset;
    private ImageButton btnAdd;

    private int manualBreathCount = 0; // Top Counter: Starts at 0
    private int sliderBreathCount = 16; // Bottom Slider: Default 16
    private boolean isTimerRunning = false;
    private static final long TIMER_DURATION = 60000; // 60 seconds
    
    private Handler handler = new Handler(Looper.getMainLooper());
    private int secondsRemaining = 60;
    
    private Runnable timerRunnable = new Runnable() {
        @Override
        public void run() {
            if (secondsRemaining > 0) {
                secondsRemaining--;
                tvCounterLabel.setText("Time remaining: " + secondsRemaining + "s");
                handler.postDelayed(this, 1000);
            } else {
                stopTimer();
                tvCounterLabel.setText("Time's up!");
                Toast.makeText(RespiratoryRateActivity.this, "Measurement Complete", Toast.LENGTH_SHORT).show();
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_respiratory_rate);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize Views
        ImageButton btnBack = findViewById(R.id.btn_back);
        tvBreathCount = findViewById(R.id.tv_breath_count);
        tvCounterLabel = findViewById(R.id.tv_counter_label);
        tvBpmValue = findViewById(R.id.tv_bpm_value);
        seekbarBpm = findViewById(R.id.seekbar_bpm);
        btnPlay = findViewById(R.id.btn_play);
        btnReset = findViewById(R.id.btn_reset);
        btnAdd = findViewById(R.id.btn_add);
        AppCompatButton btnContinue = findViewById(R.id.btn_continue);

        // Update initial display
        updateManualDisplay();
        updateSliderDisplay();
        seekbarBpm.setProgress(sliderBreathCount); // Set slider to 16

        // Listeners
        btnBack.setOnClickListener(v -> finish());

        btnPlay.setOnClickListener(v -> toggleTimer());

        btnReset.setOnClickListener(v -> resetCounter());

        btnAdd.setOnClickListener(v -> {
            if (isTimerRunning) {
                manualBreathCount++;
                updateManualDisplay();
                // We do NOT sync with slider anymore, as per request
            } else {
                Toast.makeText(this, "Please press Play to start counting", Toast.LENGTH_SHORT).show();
            }
        });

        seekbarBpm.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                // Always update slider value (even if programmatic init)
                int val = progress;
                if (val < 8) {
                   if(val == 0 && fromUser) val = 8; // User clamp
                }
                // Allow 0 progress for initialization logic? No, default 16 is fine.
                // If progress is < 8, maybe hide or show warning? The slider min is 0 in XML?
                // Assuming seekbar range is 0-30.
                sliderBreathCount = Math.max(8, val); 
                updateSliderDisplay();
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        btnContinue.setOnClickListener(v -> {
            // Priority: Manual Count if > 0 (measured), else Slider Value (manual entry)
            int finalValue = (manualBreathCount > 0) ? manualBreathCount : sliderBreathCount;
            
            if (finalValue > 0) {
                // Navigate to Step 5: SpO2
                Intent intent = new Intent(RespiratoryRateActivity.this, SpO2Activity.class);
                intent.putExtra("READING_VALUE", finalValue); // Pass value if needed
                startActivity(intent);
            } else {
                 Toast.makeText(this, "Please measure or enter your respiratory rate", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void toggleTimer() {
        if (isTimerRunning) {
            stopTimer();
        } else {
            startTimer();
        }
    }

    private void startTimer() {
        isTimerRunning = true;
        btnPlay.setImageResource(R.drawable.ic_pause_white); 
        handler.postDelayed(timerRunnable, 1000);
    }

    private void stopTimer() {
        isTimerRunning = false;
        btnPlay.setImageResource(R.drawable.ic_play_white);
        handler.removeCallbacks(timerRunnable);
    }

    private void resetCounter() {
        stopTimer();
        secondsRemaining = 60;
        manualBreathCount = 0; // Only reset manual counter
        tvCounterLabel.setText("Breath Counter");
        updateManualDisplay();
        // Do NOT reset slider
    }

    private void updateManualDisplay() {
        tvBreathCount.setText(String.valueOf(manualBreathCount));
    }

    private void updateSliderDisplay() {
        tvBpmValue.setText(sliderBreathCount + " bpm");
    }
    
    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacks(timerRunnable);
    }
}
