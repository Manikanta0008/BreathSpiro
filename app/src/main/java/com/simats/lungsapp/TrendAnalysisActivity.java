package com.simats.lungsapp;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import androidx.appcompat.app.AppCompatActivity;

import com.simats.lungsapp.data.AppDatabase;
import com.simats.lungsapp.data.TrainingSessionEntity;

import java.util.Calendar;
import java.util.List;

public class TrendAnalysisActivity extends AppCompatActivity {

    private TextView tvCurrentVolume, tvVolumeChange, tvVolumeVs;
    private TextView tvCurrentDuration, tvDurationChange, tvDurationVs;
    private TextView tvCurrentConsistency, tvConsistencyChange, tvConsistencyVs;
    private ImageView ivTrendVolume, ivTrendDuration, ivTrendConsistency;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_trend_analysis);

        View mainView = findViewById(R.id.trend_analysis_main);
        if (mainView != null) {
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
        }

        if (getSupportActionBar() != null) getSupportActionBar().hide();

        ImageView btnBack = findViewById(R.id.btn_back);
        if (btnBack != null) btnBack.setOnClickListener(v -> finish());

        // Volume (we'll just use totalCycles as a proxy for "Volume" for now since we don't store actual L)
        tvCurrentVolume = findViewById(R.id.tv_current_volume);
        tvVolumeChange = findViewById(R.id.tv_volume_change);
        tvVolumeVs = findViewById(R.id.tv_volume_vs);
        ivTrendVolume = findViewById(R.id.iv_trend_volume);

        // Duration
        tvCurrentDuration = findViewById(R.id.tv_current_duration);
        tvDurationChange = findViewById(R.id.tv_duration_change);
        tvDurationVs = findViewById(R.id.tv_duration_vs);
        ivTrendDuration = findViewById(R.id.iv_trend_duration);

        // Consistency (Completion Rate)
        tvCurrentConsistency = findViewById(R.id.tv_current_consistency);
        tvConsistencyChange = findViewById(R.id.tv_consistency_change);
        tvConsistencyVs = findViewById(R.id.tv_consistency_vs);
        ivTrendConsistency = findViewById(R.id.iv_trend_consistency);

        loadTrendData();
    }

    private void loadTrendData() {
        try {
            android.content.SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
            String username = prefs.getString("username", "");
            
            AppDatabase db = AppDatabase.getInstance(this);
            List<TrainingSessionEntity> allSessions = db.trainingSessionDao().getAllSessions(username);

            // Time boundaries
            Calendar cal = Calendar.getInstance();
            cal.set(Calendar.HOUR_OF_DAY, 23);
            cal.set(Calendar.MINUTE, 59);
            cal.set(Calendar.SECOND, 59);
            long nowMs = cal.getTimeInMillis();

            cal.add(Calendar.DAY_OF_YEAR, -30);
            cal.set(Calendar.HOUR_OF_DAY, 0);
            cal.set(Calendar.MINUTE, 0);
            cal.set(Calendar.SECOND, 0);
            long thirtyDaysAgoMs = cal.getTimeInMillis();

            cal.add(Calendar.DAY_OF_YEAR, -30);
            long sixtyDaysAgoMs = cal.getTimeInMillis();

            // Stats
            int currentTotalCycles = 0, currentTotalDuration = 0, currentTotalScore = 0, currentSessionCount = 0;
            int pastTotalCycles = 0, pastTotalDuration = 0, pastTotalScore = 0, pastSessionCount = 0;

            for (TrainingSessionEntity session : allSessions) {
                if (session.timestamp >= thirtyDaysAgoMs && session.timestamp <= nowMs) {
                    currentTotalCycles += session.totalCycles;
                    currentTotalDuration += session.sessionDurationSec;
                    currentTotalScore += (int) (((float)session.completedCycles / session.totalCycles) * 100);
                    currentSessionCount++;
                } else if (session.timestamp >= sixtyDaysAgoMs && session.timestamp < thirtyDaysAgoMs) {
                    pastTotalCycles += session.totalCycles;
                    pastTotalDuration += session.sessionDurationSec;
                    pastTotalScore += (int) (((float)session.completedCycles / session.totalCycles) * 100);
                    pastSessionCount++;
                }
            }

            // Pull goal volume for proxy calculation
            android.content.SharedPreferences trainPrefs = getSharedPreferences(
                    com.simats.lungsapp.TrainingSettingsActivity.PREFS_NAME, android.content.Context.MODE_PRIVATE);
            int targetVolumeMl = trainPrefs.getInt(com.simats.lungsapp.TrainingSettingsActivity.KEY_TARGET_VOLUME,
                    com.simats.lungsapp.TrainingSettingsActivity.DEFAULT_VOLUME);
            int goalCycles = trainPrefs.getInt(com.simats.lungsapp.TrainingSettingsActivity.KEY_BREATHS,
                    com.simats.lungsapp.TrainingSettingsActivity.DEFAULT_BREATHS);
            float volPerCycle = (targetVolumeMl / 1000f) / (float)Math.max(1, goalCycles);

            // Calculations
            float currentAvgVolL = currentSessionCount > 0 ? ((float) currentTotalCycles / currentSessionCount) * volPerCycle : 0f;
            float pastAvgVolL = pastSessionCount > 0 ? ((float) pastTotalCycles / pastSessionCount) * volPerCycle : 0f;

            int currentAvgDur = currentSessionCount > 0 ? (currentTotalDuration / currentSessionCount) / 60 : 0;
            int pastAvgDur = pastSessionCount > 0 ? (pastTotalDuration / pastSessionCount) / 60 : 0;

            int currentAvgScore = currentSessionCount > 0 ? (currentTotalScore / currentSessionCount) : 0;
            int pastAvgScore = pastSessionCount > 0 ? (pastTotalScore / pastSessionCount) : 0;

            // Render Volume (Liters via proxy)
            tvCurrentVolume.setText(String.format(java.util.Locale.getDefault(), "%.1f L", currentAvgVolL));
            tvVolumeVs.setText(String.format(java.util.Locale.getDefault(), "vs %.1f L", pastAvgVolL));
            setTrendDetails(currentAvgVolL, pastAvgVolL, tvVolumeChange, ivTrendVolume, false);

            // Render Duration
            tvCurrentDuration.setText(currentAvgDur + " min");
            tvDurationVs.setText("vs " + pastAvgDur + " min");
            setTrendDetails(currentAvgDur, pastAvgDur, tvDurationChange, ivTrendDuration, false);

            // Render Consistency (Score)
            tvCurrentConsistency.setText(currentAvgScore + "%");
            tvConsistencyVs.setText("vs " + pastAvgScore + "%");
            setTrendDetails(currentAvgScore, pastAvgScore, tvConsistencyChange, ivTrendConsistency, false);

        } catch (Exception e) {
            android.util.Log.e("TrendAnalysis", "Error calculating trends: " + e.getMessage());
        }
    }

    private void setTrendDetails(float current, float past, TextView tvChange, ImageView ivIcon, boolean isLowerBetter) {
        if (past == 0 && current == 0) {
            tvChange.setText("0%");
            tvChange.setTextColor(getResources().getColor(R.color.text_secondary));
            ivIcon.setVisibility(android.view.View.GONE);
            return;
        }
        
        ivIcon.setVisibility(android.view.View.VISIBLE);
        float diff;
        if (past == 0) {
            diff = 100f; // from 0 to something is a 100% increase
        } else {
            diff = ((current - past) / past) * 100f;
        }

        tvChange.setText(String.format(java.util.Locale.getDefault(), "%s%.0f%%", diff > 0 ? "+" : "", diff));

        if (diff > 0) {
            ivIcon.setImageResource(R.drawable.ic_trend_up);
            if (!isLowerBetter) {
                tvChange.setTextColor(getResources().getColor(R.color.brand_success));
                ivIcon.setColorFilter(getResources().getColor(R.color.brand_success));
            } else {
                tvChange.setTextColor(getResources().getColor(R.color.brand_error));
                ivIcon.setColorFilter(getResources().getColor(R.color.brand_error));
            }
        } else if (diff < 0) {
            ivIcon.setImageResource(R.drawable.ic_trend_down);
            if (!isLowerBetter) {
                tvChange.setTextColor(getResources().getColor(R.color.brand_error));
                ivIcon.setColorFilter(getResources().getColor(R.color.brand_error));
            } else {
                tvChange.setTextColor(getResources().getColor(R.color.brand_success));
                ivIcon.setColorFilter(getResources().getColor(R.color.brand_success));
            }
        } else {
            ivIcon.setVisibility(android.view.View.GONE);
            tvChange.setTextColor(getResources().getColor(R.color.text_secondary));
        }
    }
}
