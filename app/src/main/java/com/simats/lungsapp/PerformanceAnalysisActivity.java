package com.simats.lungsapp;

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.simats.lungsapp.data.AppDatabase;
import com.simats.lungsapp.data.TrainingSessionEntity;

import java.util.List;

public class PerformanceAnalysisActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_performance_analysis);

        ImageView btnBack = findViewById(R.id.btn_back);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        if (findViewById(R.id.btn_back_summary) != null) {
            findViewById(R.id.btn_back_summary).setOnClickListener(v -> finish());
        }

        loadPerformanceData();
    }

    private void loadPerformanceData() {
        int cycles = getIntent().getIntExtra("CYCLES", 0);
        int totalCycles = getIntent().getIntExtra("TOTAL_CYCLES", 3);
        int durationSec = getIntent().getIntExtra("DURATION", 0);
        int breaths = getIntent().getIntExtra("BREATHS", 0);
        
        // Get REAL accuracy scores from touch-based detection
        int inhaleAcc = getIntent().getIntExtra("INHALE_ACCURACY", -1);
        int holdAcc = getIntent().getIntExtra("HOLD_ACCURACY", -1);
        int exhaleAcc = getIntent().getIntExtra("EXHALE_ACCURACY", -1);
        int overallAcc = getIntent().getIntExtra("OVERALL_ACCURACY", -1);

        // If no data or accuracy data passed via intent, load from latest Room session
        if (cycles == 0 || inhaleAcc == -1) {
            try {
                android.content.SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
                String username = prefs.getString("username", "");

                AppDatabase db = AppDatabase.getInstance(this);
                List<TrainingSessionEntity> sessions = db.trainingSessionDao().getRecentSessions(username, 1);
                if (sessions != null && !sessions.isEmpty()) {
                    TrainingSessionEntity latest = sessions.get(0);
                    if (cycles == 0) cycles = latest.completedCycles;
                    totalCycles = latest.totalCycles;
                    if (durationSec == 0) durationSec = latest.sessionDurationSec;
                    breaths = latest.breathCount;
                    inhaleAcc = latest.inhaleAccuracy;
                    holdAcc = latest.holdAccuracy;
                    exhaleAcc = latest.exhaleAccuracy;
                    overallAcc = latest.overallAccuracy;
                }
            } catch (Exception e) {
                android.util.Log.e("PerfAnalysis", "Error loading session: " + e.getMessage());
            }
        }

        // Use REAL touch-based accuracy scores
        int completionRate = totalCycles > 0 ? (cycles * 100) / totalCycles : 0;
        
        // Metric 1: Inspiratory Strength — REAL inhale accuracy from touch detection
        int inspiratoryScore = (inhaleAcc >= 0) ? inhaleAcc : completionRate;
        setMetric(R.id.tv_metric1_val, R.id.pb_metric1, R.id.tv_metric1_desc, inspiratoryScore);

        // Metric 2: Expiratory Control — REAL exhale accuracy from touch detection
        int expiratoryScore = (exhaleAcc >= 0) ? exhaleAcc : completionRate;
        setMetric(R.id.tv_metric2_val, R.id.pb_metric2, R.id.tv_metric2_desc, expiratoryScore);

        // Metric 3: Breath Holding — REAL hold accuracy from touch detection
        int holdingScore = (holdAcc >= 0) ? holdAcc : completionRate;
        setMetric(R.id.tv_metric3_val, R.id.pb_metric3, R.id.tv_metric3_desc, holdingScore);

        // Metric 4: Rhythm Consistency — average of all three real scores
        int rhythmScore = (inhaleAcc >= 0 && holdAcc >= 0 && exhaleAcc >= 0) 
                ? (inhaleAcc + holdAcc + exhaleAcc) / 3 
                : completionRate;
        setMetric(R.id.tv_metric4_val, R.id.pb_metric4, R.id.tv_metric4_desc, rhythmScore);

        // Dynamic recommendation based on REAL overall accuracy
        int finalOverall = (overallAcc >= 0) ? overallAcc : completionRate;
        TextView tvRec = findViewById(R.id.tv_recommendation);
        if (tvRec != null) {
            if (finalOverall >= 90) {
                tvRec.setText("Excellent session! Your breathing accuracy was " + finalOverall + "%. Your technique is outstanding — keep it up!");
            } else if (finalOverall >= 70) {
                tvRec.setText("Good effort! Your breathing accuracy was " + finalOverall + "%. Focus on pressing during inhale and releasing during exhale for better scores.");
            } else if (finalOverall >= 50) {
                tvRec.setText("Your breathing accuracy was " + finalOverall + "%. Remember: PRESS the screen during Breathe In & Hold, RELEASE during Breathe Out.");
            } else {
                tvRec.setText("Your breathing accuracy was " + finalOverall + "%. Try engaging more with the screen: press and hold during inhale/hold phases, then release during exhale.");
            }
        }
    }

    private void setMetric(int valueId, int progressId, int descId, int score) {
        TextView tvVal = findViewById(valueId);
        ProgressBar pb = findViewById(progressId);
        TextView tvDesc = findViewById(descId);

        if (tvVal != null) tvVal.setText(score + " %");
        if (pb != null) pb.setProgress(score);
        if (tvDesc != null) {
            if (score >= 90) tvDesc.setText("Excellent performance");
            else if (score >= 75) tvDesc.setText("Good performance");
            else if (score >= 60) tvDesc.setText("Fair, keep practicing");
            else tvDesc.setText("Needs improvement");
        }
    }
}
