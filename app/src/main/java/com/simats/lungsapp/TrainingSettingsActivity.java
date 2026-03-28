package com.simats.lungsapp;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

/**
 * Training Settings screen — customizes breathing session parameters.
 * All settings are saved to SharedPreferences and read by GuidedBreathingInteractiveActivity.
 */
public class TrainingSettingsActivity extends AppCompatActivity {

    // Preference keys (also used by GuidedBreathingInteractiveActivity)
    public static final String PREFS_NAME = "training_settings";
    public static final String KEY_TARGET_VOLUME = "target_volume_ml";   // 500–4000 ml
    public static final String KEY_RESISTANCE = "resistance_level";       // 1–5
    public static final String KEY_BREATHS = "breaths_per_set";          // 3–20
    public static final String KEY_REST_TIME = "rest_time_sec";          // 10–60 sec

    // Defaults
    public static final int DEFAULT_VOLUME = 2000;
    public static final int DEFAULT_RESISTANCE = 2;
    public static final int DEFAULT_BREATHS = 3;
    public static final int DEFAULT_INHALE = 4;
    public static final int DEFAULT_HOLD = 4;
    public static final int DEFAULT_EXHALE = 6;
    public static final int DEFAULT_HOLD_OUT = 2;
    public static final int DEFAULT_REST = 30;

    // UI refs
    private SeekBar seekVolume, seekResistance, seekRest;
    private TextView tvVolumeVal, tvResistanceVal, tvBreathsVal, tvRestVal;

    // Current values
    private int targetVolume = DEFAULT_VOLUME;
    private int resistanceLevel = DEFAULT_RESISTANCE;
    private int breathsPerSet = DEFAULT_BREATHS;
    private int restTimeSec = DEFAULT_REST;

    // Resistance labels
    private static final String[] RESISTANCE_LABELS = {"1 - Easy", "2 - Light", "3 - Medium", "4 - Hard", "5 - Max"};
    // Breaths options
    private static final int[] BREATHS_OPTIONS = {3, 5, 8, 10, 15, 20};
    private int breathsIndex = 0; // default = 3

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_training_settings);

        if (getSupportActionBar() != null) getSupportActionBar().hide();

        // Find views
        seekVolume = findViewById(R.id.seekbar_volume);
        seekResistance = findViewById(R.id.seekbar_resistance);
        seekRest = findViewById(R.id.seekbar_rest);
        tvVolumeVal = findViewById(R.id.tv_volume_value);
        tvResistanceVal = findViewById(R.id.tv_resistance_value);
        tvBreathsVal = findViewById(R.id.tv_breaths_value);
        tvRestVal = findViewById(R.id.tv_rest_value);

        // Load saved settings
        loadSettings();

        // Back button
        ImageView btnBack = findViewById(R.id.btn_back);
        if (btnBack != null) btnBack.setOnClickListener(v -> finish());

        // ==================== TARGET VOLUME (500-4000 ml) ====================
        if (seekVolume != null) {
            seekVolume.setMax(100);
            seekVolume.setProgress(volumeToProgress(targetVolume));
            tvVolumeVal.setText(String.valueOf(targetVolume));

            seekVolume.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                @Override public void onProgressChanged(SeekBar s, int progress, boolean fromUser) {
                    targetVolume = progressToVolume(progress);
                    tvVolumeVal.setText(String.valueOf(targetVolume));
                }
                @Override public void onStartTrackingTouch(SeekBar s) {}
                @Override public void onStopTrackingTouch(SeekBar s) {}
            });
        }

        // ==================== RESISTANCE LEVEL (1-5) ====================
        if (seekResistance != null) {
            seekResistance.setMax(4); // 0-4 → levels 1-5
            seekResistance.setProgress(resistanceLevel - 1);
            tvResistanceVal.setText(String.valueOf(resistanceLevel));

            seekResistance.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                @Override public void onProgressChanged(SeekBar s, int progress, boolean fromUser) {
                    resistanceLevel = progress + 1;
                    tvResistanceVal.setText(String.valueOf(resistanceLevel));
                }
                @Override public void onStartTrackingTouch(SeekBar s) {}
                @Override public void onStopTrackingTouch(SeekBar s) {}
            });
        }

        // ==================== BREATHS PER SET (Explicit Buttons) ====================
        android.widget.Button btn3 = findViewById(R.id.btn_cycles_3);
        android.widget.Button btn5 = findViewById(R.id.btn_cycles_5);
        android.widget.Button btn10 = findViewById(R.id.btn_cycles_10);

        View.OnClickListener breathListener = v -> {
            if (v.getId() == R.id.btn_cycles_3) breathsPerSet = 3;
            else if (v.getId() == R.id.btn_cycles_5) breathsPerSet = 5;
            else if (v.getId() == R.id.btn_cycles_10) breathsPerSet = 10;
            
            updateBreathSelectionUI(btn3, btn5, btn10);
        };

        if (btn3 != null) btn3.setOnClickListener(breathListener);
        if (btn5 != null) btn5.setOnClickListener(breathListener);
        if (btn10 != null) btn10.setOnClickListener(breathListener);

        // Initial UI state
        updateBreathSelectionUI(btn3, btn5, btn10);

        // ==================== REST TIME (10-60 sec) ====================
        if (seekRest != null) {
            seekRest.setMax(100);
            seekRest.setProgress(restToProgress(restTimeSec));
            tvRestVal.setText(String.valueOf(restTimeSec));

            seekRest.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                @Override public void onProgressChanged(SeekBar s, int progress, boolean fromUser) {
                    restTimeSec = progressToRest(progress);
                    tvRestVal.setText(String.valueOf(restTimeSec));
                }
                @Override public void onStartTrackingTouch(SeekBar s) {}
                @Override public void onStopTrackingTouch(SeekBar s) {}
            });
        }

        // ==================== APPLY SETTINGS ====================
        View btnApply = findViewById(R.id.btn_apply_settings);
        if (btnApply != null) {
            btnApply.setOnClickListener(v -> {
                saveSettings();
                Toast.makeText(this, "Settings Applied ✓\n" +
                    "Volume: " + targetVolume + "ml | " +
                    "Resistance: " + resistanceLevel + " | " +
                    "Cycles: " + breathsPerSet + " | " +
                    "Rest: " + restTimeSec + "s", Toast.LENGTH_LONG).show();

                android.content.Intent intent = new android.content.Intent(this, StartSessionActivity.class);
                intent.setFlags(android.content.Intent.FLAG_ACTIVITY_CLEAR_TOP | android.content.Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
                finish();
            });
        }

        // ==================== USE RECOMMENDED ====================
        View btnRecommended = findViewById(R.id.btn_use_recommended);
        if (btnRecommended != null) {
            btnRecommended.setOnClickListener(v -> {
                // Reset to defaults
                targetVolume = DEFAULT_VOLUME;
                resistanceLevel = DEFAULT_RESISTANCE;
                breathsPerSet = DEFAULT_BREATHS;
                restTimeSec = DEFAULT_REST;

                // Update UI
                if (seekVolume != null) seekVolume.setProgress(volumeToProgress(targetVolume));
                if (tvVolumeVal != null) tvVolumeVal.setText(String.valueOf(targetVolume));
                if (seekResistance != null) seekResistance.setProgress(resistanceLevel - 1);
                if (tvResistanceVal != null) tvResistanceVal.setText(String.valueOf(resistanceLevel));
                breathsIndex = 0;
                if (tvBreathsVal != null) tvBreathsVal.setText(breathsPerSet + " breaths");
                if (seekRest != null) seekRest.setProgress(restToProgress(restTimeSec));
                if (tvRestVal != null) tvRestVal.setText(String.valueOf(restTimeSec));

                saveSettings();
                Toast.makeText(this, "Recommended Settings Applied", Toast.LENGTH_SHORT).show();

                android.content.Intent intent = new android.content.Intent(this, StartSessionActivity.class);
                intent.setFlags(android.content.Intent.FLAG_ACTIVITY_CLEAR_TOP | android.content.Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
                finish();
            });
        }
    }

    // ==================== Save / Load ====================

    private void saveSettings() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        prefs.edit()
            .putInt(KEY_TARGET_VOLUME, targetVolume)
            .putInt(KEY_RESISTANCE, resistanceLevel)
            .putInt(KEY_BREATHS, breathsPerSet)
            .putInt(KEY_REST_TIME, restTimeSec)
            .apply();
    }

    private void loadSettings() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        targetVolume = prefs.getInt(KEY_TARGET_VOLUME, DEFAULT_VOLUME);
        resistanceLevel = prefs.getInt(KEY_RESISTANCE, DEFAULT_RESISTANCE);
        breathsPerSet = prefs.getInt(KEY_BREATHS, DEFAULT_BREATHS);
        restTimeSec = prefs.getInt(KEY_REST_TIME, DEFAULT_REST);

        // Update Button UI
        updateBreathSelectionUI(
            findViewById(R.id.btn_cycles_3),
            findViewById(R.id.btn_cycles_5),
            findViewById(R.id.btn_cycles_10)
        );
    }

    private void updateBreathSelectionUI(View b3, View b5, View b10) {
        if (tvBreathsVal != null) tvBreathsVal.setText(breathsPerSet + " breaths");

        // Simple highlight logic: change background/text
        int activeBg = R.drawable.bg_button_primary;
        int inactiveBg = R.drawable.bg_button_outline_blue_rounded;
        int activeText = android.graphics.Color.WHITE;
        int inactiveText = getResources().getColor(R.color.brand_primary);

        if (b3 != null) {
            b3.setBackgroundResource(breathsPerSet == 3 ? activeBg : inactiveBg);
            ((android.widget.Button)b3).setTextColor(breathsPerSet == 3 ? activeText : inactiveText);
        }
        if (b5 != null) {
            b5.setBackgroundResource(breathsPerSet == 5 ? activeBg : inactiveBg);
            ((android.widget.Button)b5).setTextColor(breathsPerSet == 5 ? activeText : inactiveText);
        }
        if (b10 != null) {
            b10.setBackgroundResource(breathsPerSet == 10 ? activeBg : inactiveBg);
            ((android.widget.Button)b10).setTextColor(breathsPerSet == 10 ? activeText : inactiveText);
        }
    }

    // ==================== SeekBar ↔ Value Conversions ====================

    /** Volume: 500–4000 ml mapped to progress 0–100 */
    private int volumeToProgress(int volume) {
        return (int) (((volume - 500) / 3500.0) * 100);
    }
    private int progressToVolume(int progress) {
        int raw = (int) (500 + (progress / 100.0) * 3500);
        return (raw / 100) * 100; // Round to nearest 100
    }

    /** Rest time: 10–60 sec mapped to progress 0–100 */
    private int restToProgress(int sec) {
        return (int) (((sec - 10) / 50.0) * 100);
    }
    private int progressToRest(int progress) {
        int raw = (int) (10 + (progress / 100.0) * 50);
        return (raw / 5) * 5; // Round to nearest 5
    }
}
