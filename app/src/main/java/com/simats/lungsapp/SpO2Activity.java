package com.simats.lungsapp;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class SpO2Activity extends AppCompatActivity {

    private TextView tvValueLarge, tvStatusLarge, tvCurrentValBlue, tvValDisplayTicks;
    private SeekBar seekbarSpo2;
    private ImageView iconHeart;

    private boolean hasUserInteracted = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_spo2);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize Views
        ImageView btnBack = findViewById(R.id.btn_back);
        tvValueLarge = findViewById(R.id.tv_value_large);
        tvStatusLarge = findViewById(R.id.tv_status_large);
        tvCurrentValBlue = findViewById(R.id.tv_current_val_blue);
        tvValDisplayTicks = findViewById(R.id.tv_val_display_ticks);
        seekbarSpo2 = findViewById(R.id.seekbar_spo2);
        iconHeart = findViewById(R.id.icon_heart);
        AppCompatButton btnContinue = findViewById(R.id.btn_continue);
        TextView btnSkip = findViewById(R.id.btn_skip);

        // Listeners
        btnBack.setOnClickListener(v -> finish());
        
        btnSkip.setOnClickListener(v -> navigateNext());

        btnContinue.setOnClickListener(v -> {
            if (hasUserInteracted) {
                navigateNext();
            } else {
                // Show hint or toast
                 android.widget.Toast.makeText(this, "Please select your SpO2 level or Skip",  android.widget.Toast.LENGTH_SHORT).show();
            }
        });

        seekbarSpo2.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                // Allow UI update even if not fromUser (e.g. init)
                hasUserInteracted = true;
                updateUI(progress + 70); 
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });
        
        // Initial state: Set to 97 (matches design)
        updateUI(97);
        seekbarSpo2.setProgress(27); // 27 + 70 = 97
    }



    private void updateUI(int value) {
        tvValueLarge.setText(String.valueOf(value));
        tvCurrentValBlue.setText(value + " %");
        tvValDisplayTicks.setText(String.valueOf(value));

        if (value >= 95) {
            tvStatusLarge.setText("Normal");
            tvStatusLarge.setTextColor(Color.parseColor("#4CAF50")); // Green
            iconHeart.setColorFilter(Color.parseColor("#4CAF50"));
        } else if (value >= 90) {
            tvStatusLarge.setText("Low");
            tvStatusLarge.setTextColor(Color.parseColor("#FF9800")); // Orange
            iconHeart.setColorFilter(Color.parseColor("#FF9800"));
        } else {
            tvStatusLarge.setText("Very Low");
            tvStatusLarge.setTextColor(Color.parseColor("#F44336")); // Red
            iconHeart.setColorFilter(Color.parseColor("#F44336"));
        }
    }

    private void navigateNext() {
        // Navigate to Step 6: Dyspnea Score
        Intent intent = new Intent(SpO2Activity.this, DyspneaScoreActivity.class);
        startActivity(intent);
        // finish();
    }
}
