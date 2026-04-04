package com.simats.lungsapp;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import com.simats.lungsapp.data.AppDatabase;
import com.simats.lungsapp.data.TrainingSessionEntity;
import java.util.List;

import androidx.appcompat.app.AppCompatActivity;
import androidx.activity.EdgeToEdge;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.graphics.Insets;

public class SessionSummaryActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        EdgeToEdge.enable(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_session_summary);

        View mainView = findViewById(R.id.root_summary_layout);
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

        ImageView btnBack = findViewById(R.id.btn_back);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        // Handle Continue button
        if (findViewById(R.id.btn_continue) != null) {
            findViewById(R.id.btn_continue).setOnClickListener(v -> {
                saveClinicalNotes();
                
                android.content.Intent intent = new android.content.Intent(this, GoalAchievedActivity.class);
                intent.putExtra("CYCLES", getIntent().getIntExtra("CYCLES", 0));
                intent.putExtra("DURATION", getIntent().getIntExtra("DURATION", 0));
                startActivity(intent);
            });
        }

        // Handle View Details button — pass session data forward
        if (findViewById(R.id.btn_view_details) != null) {
            findViewById(R.id.btn_view_details).setOnClickListener(v -> {
                saveClinicalNotes(); // Also save if details are clicked
                
                android.content.Intent intent = new android.content.Intent(this, PerformanceAnalysisActivity.class);
                intent.putExtra("CYCLES", getIntent().getIntExtra("CYCLES", 0));
                intent.putExtra("TOTAL_CYCLES", getIntent().getIntExtra("TOTAL_CYCLES", 3));
                intent.putExtra("DURATION", getIntent().getIntExtra("DURATION", 0));
                intent.putExtra("BREATHS", getIntent().getIntExtra("BREATHS", 0));
                startActivity(intent);
            });
        }

        // Load real session data from intent extras
        loadSessionData();
    }

    private void saveClinicalNotes() {
        EditText etNotes = findViewById(R.id.et_session_notes);
        if (etNotes == null) return;
        
        String notesText = etNotes.getText().toString().trim();
        // Even if empty, we might want to "clear" it or just skip. 
        // But if user typed something, we must save.
        if (notesText.isEmpty()) return;

        new Thread(() -> {
            try {
                android.content.SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
                String username = prefs.getString("username", "");
                
                AppDatabase db = AppDatabase.getInstance(this);
                List<TrainingSessionEntity> sessions = db.trainingSessionDao().getRecentSessions(username, 1);
                if (sessions != null && !sessions.isEmpty()) {
                    TrainingSessionEntity latest = sessions.get(0);
                    latest.notes = notesText;
                    db.trainingSessionDao().update(latest);
                }
            } catch (Exception e) {
                android.util.Log.e("SessionSummary", "Error saving notes: " + e.getMessage());
            }
        }).start();
    }

    private void loadSessionData() {
        int cycles = getIntent().getIntExtra("CYCLES", 0);
        int totalCycles = getIntent().getIntExtra("TOTAL_CYCLES", 3);
        int durationSec = getIntent().getIntExtra("DURATION", 0);
        int breaths = getIntent().getIntExtra("BREATHS", 0);

        int overallAcc = -1;
        int inhaleAcc = -1;
        int holdAcc = -1;
        int exhaleAcc = -1;

        // If no data passed OR we need DB metrics, load latest session
        try {
            android.content.SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
            String username = prefs.getString("username", "");

            AppDatabase db = AppDatabase.getInstance(this);
            List<TrainingSessionEntity> sessions = db.trainingSessionDao().getRecentSessions(username, 1);
            if (sessions != null && !sessions.isEmpty()) {
                TrainingSessionEntity latest = sessions.get(0);
                if (cycles == 0) cycles = latest.completedCycles;
                if (totalCycles == 0) totalCycles = latest.totalCycles;
                if (durationSec == 0) durationSec = latest.sessionDurationSec;
                if (breaths == 0) breaths = latest.breathCount;
                
                overallAcc = latest.overallAccuracy;
                inhaleAcc = latest.inhaleAccuracy;
                holdAcc = latest.holdAccuracy;
                exhaleAcc = latest.exhaleAccuracy;
            }
        } catch (Exception e) {
            android.util.Log.e("SessionSummary", "Error loading session: " + e.getMessage());
        }

        // Calculate score based on REAL touch accuracy
        int cycleCompletion = totalCycles > 0 ? (int) ((cycles * 100.0) / totalCycles) : 0;
        int score = (overallAcc >= 0) ? overallAcc : cycleCompletion;

        // Update Score Card
        TextView tvScorePercent = findViewById(R.id.tv_score_percent);
        ProgressBar progressScore = findViewById(R.id.progress_score);
        TextView tvScoreLabel = findViewById(R.id.tv_score_label);
        TextView tvScoreTitle = findViewById(R.id.tv_score_title);
        TextView tvScoreDesc = findViewById(R.id.tv_score_desc);

        if (tvScorePercent != null) tvScorePercent.setText(score + "%");
        if (progressScore != null) progressScore.setProgress(score);

        if (tvScoreLabel != null) {
            if (score >= 90) {
                tvScoreLabel.setText("EXCELLENT");
            } else if (score >= 70) {
                tvScoreLabel.setText("GOOD");
            } else if (score >= 50) {
                tvScoreLabel.setText("FAIR");
            } else {
                tvScoreLabel.setText("NEEDS WORK");
            }
        }

        if (tvScoreTitle != null) {
            if (score >= 90) {
                tvScoreTitle.setText("Great consistency!");
            } else if (score >= 70) {
                tvScoreTitle.setText("Good effort!");
            } else {
                tvScoreTitle.setText("Keep practicing!");
            }
        }

        if (tvScoreDesc != null) {
            tvScoreDesc.setText("You completed " + cycles + " out of " + totalCycles + " breathing cycles.");
        }

        // Update Volume -> Now Inhale Accuracy
        TextView tvVolume = findViewById(R.id.tv_volume);
        if (tvVolume != null) {
            // Display REAL Inhale Accuracy
            int finalInhale = (inhaleAcc >= 0) ? inhaleAcc : cycleCompletion;
            tvVolume.setText(finalInhale + " %");
        }

        // Update Cycles
        TextView tvCycles = findViewById(R.id.tv_cycles);
        TextView tvCyclesLabel = findViewById(R.id.tv_cycles_label);
        if (tvCycles != null) tvCycles.setText(cycles + "/" + totalCycles);
        if (tvCyclesLabel != null) {
            int finalHold = (holdAcc >= 0) ? holdAcc : cycleCompletion;
            tvCyclesLabel.setText("Hold: " + finalHold + "%");
        }

        // Update Duration
        TextView tvDuration = findViewById(R.id.tv_duration);
        TextView tvDurationLabel = findViewById(R.id.tv_duration_label);
        if (tvDuration != null) {
            int min = durationSec / 60;
            int sec = durationSec % 60;
            tvDuration.setText(String.format("%d:%02d", min, sec));
        }
        if (tvDurationLabel != null) tvDurationLabel.setText("Minutes");

        // Update Flow -> Now Exhale Accuracy
        TextView tvBreaths = findViewById(R.id.tv_breaths);
        TextView tvBreathsLabel = findViewById(R.id.tv_breaths_label);
        if (tvBreaths != null) {
            int finalExhale = (exhaleAcc >= 0) ? exhaleAcc : cycleCompletion;
            tvBreaths.setText(finalExhale + " %");
        }
        if (tvBreathsLabel != null) tvBreathsLabel.setText("Exhale Acc");
    }
}
