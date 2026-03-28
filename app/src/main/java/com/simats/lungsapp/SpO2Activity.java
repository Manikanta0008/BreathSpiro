package com.simats.lungsapp;

import android.view.View;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.SeekBar;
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

public class SpO2Activity extends AppCompatActivity {

    private TextView tvValueLarge, tvStatusLarge, tvCurrentValBlue, tvCycleCount;
    private SeekBar seekbarSpo2;
    private ImageView iconHeart;
    private View dot1, dot2, dot3;

    private boolean hasUserInteracted = false;
    private int currentCycle = 1;
    private final int maxCycles = 3;
    private List<Integer> readings = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_spo2);
        View mainView = findViewById(R.id.main);

        ViewCompat.setOnApplyWindowInsetsListener(mainView, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize Views
        ImageView btnBack = findViewById(R.id.btn_back);
        tvValueLarge = findViewById(R.id.tv_value_large);
        tvStatusLarge = findViewById(R.id.tv_status_large);
        tvCurrentValBlue = findViewById(R.id.tv_current_val_blue);
        tvCycleCount = findViewById(R.id.tv_cycle_count);
        seekbarSpo2 = findViewById(R.id.seekbar_spo2);
        iconHeart = findViewById(R.id.icon_heart);
        AppCompatButton btnContinue = findViewById(R.id.btn_continue);
        TextView btnSkip = findViewById(R.id.btn_skip);
        
        dot1 = findViewById(R.id.dot1);
        dot2 = findViewById(R.id.dot2);
        dot3 = findViewById(R.id.dot3);

        // Initial state
        setInitialState();

        btnBack.setOnClickListener(v -> finish());
        
        btnSkip.setOnClickListener(v -> navigateNext(true));

        btnContinue.setOnClickListener(v -> {
            if (hasUserInteracted) {
                int value = seekbarSpo2.getProgress() + 70;
                readings.add(value);
                
                if (currentCycle < maxCycles) {
                    currentCycle++;
                    hasUserInteracted = false;
                    updateCycleUI();
                    setInitialState();
                    Toast.makeText(this, "Reading " + (currentCycle-1) + " saved. Please take next reading.", Toast.LENGTH_SHORT).show();
                } else {
                    navigateNext(false);
                }
            } else {
                Toast.makeText(this, "Please slide to enter your SpO2 for Cycle " + currentCycle, Toast.LENGTH_SHORT).show();
            }
        });

        seekbarSpo2.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser) {
                    hasUserInteracted = true;
                    updateValueUI(progress + 70); 
                }
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });
    }

    private void updateCycleUI() {
        tvCycleCount.setText("Cycle " + currentCycle + " of " + maxCycles);
        dot1.setBackgroundResource(currentCycle >= 1 ? R.drawable.dot_pager_active : R.drawable.dot_pager_inactive);
        dot2.setBackgroundResource(currentCycle >= 2 ? R.drawable.dot_pager_active : R.drawable.dot_pager_inactive);
        dot3.setBackgroundResource(currentCycle >= 3 ? R.drawable.dot_pager_active : R.drawable.dot_pager_inactive);
        
        // Highlight active dot specifically if needed, but here active = completed + current
        if (currentCycle == 1) {
            dot1.setBackgroundResource(R.drawable.dot_pager_active);
            dot2.setBackgroundResource(R.drawable.dot_pager_inactive);
            dot3.setBackgroundResource(R.drawable.dot_pager_inactive);
        } else if (currentCycle == 2) {
            dot2.setBackgroundResource(R.drawable.dot_pager_active);
        } else if (currentCycle == 3) {
            dot3.setBackgroundResource(R.drawable.dot_pager_active);
        }
    }

    private void setInitialState() {
        tvValueLarge.setText("--");
        tvCurrentValBlue.setText("-- %");
        tvStatusLarge.setText("Not entered");
        tvStatusLarge.setTextColor(Color.GRAY);
        iconHeart.setColorFilter(Color.GRAY);
        seekbarSpo2.setProgress(27); 
    }

    private void updateValueUI(int value) {
        tvValueLarge.setText(String.valueOf(value));
        tvCurrentValBlue.setText(value + " %");

        if (value >= 95) {
            tvStatusLarge.setText("Normal");
            tvStatusLarge.setTextColor(Color.parseColor("#4CAF50"));
            iconHeart.setColorFilter(Color.parseColor("#4CAF50"));
        } else if (value >= 90) {
            tvStatusLarge.setText("Low");
            tvStatusLarge.setTextColor(Color.parseColor("#FF9800"));
            iconHeart.setColorFilter(Color.parseColor("#FF9800"));
        } else {
            tvStatusLarge.setText("Very Low");
            tvStatusLarge.setTextColor(Color.parseColor("#F44336"));
            iconHeart.setColorFilter(Color.parseColor("#F44336"));
        }
    }

    private void navigateNext(boolean skipped) {
        if (!skipped && !readings.isEmpty()) {
            try {
                // Calculate average SpO2 from the cycles
                int sum = 0;
                for (int r : readings) sum += r;
                int avgSpo2 = sum / readings.size();

                com.simats.lungsapp.data.AppDatabase db = com.simats.lungsapp.data.AppDatabase.getInstance(this);
                com.simats.lungsapp.data.UserProfileEntity profile = db.userProfileDao().getProfile();

                if (profile == null) {
                    profile = new com.simats.lungsapp.data.UserProfileEntity();
                    profile.spo2Level = avgSpo2;
                    profile.createdAt = System.currentTimeMillis();
                    db.userProfileDao().insertOrUpdate(profile);
                } else {
                    db.userProfileDao().updateSpO2(profile.id, avgSpo2, System.currentTimeMillis());
                }
                // Data saved locally
            } catch (Exception e) {
                android.util.Log.e("ROOM", "Error saving SpO2: " + e.getMessage());
            }
        }

        startActivity(new Intent(this, DyspneaScoreActivity.class));
        finish();
    }
}
