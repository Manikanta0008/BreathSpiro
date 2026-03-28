package com.simats.lungsapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class CycleResultActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cycle_result);

        // We no longer use achieved/target volume. We use real touch accuracy!
        int cycles = getIntent().getIntExtra("CYCLES", 0);
        int durationSec = getIntent().getIntExtra("DURATION", 0);
        int inhaleAcc = getIntent().getIntExtra("INHALE_ACCURACY", 0);
        int holdAcc = getIntent().getIntExtra("HOLD_ACCURACY", 0);
        int exhaleAcc = getIntent().getIntExtra("EXHALE_ACCURACY", 0);
        int overallAcc = getIntent().getIntExtra("OVERALL_ACCURACY", 0);

        ProgressBar pbCycle = findViewById(R.id.progress_cycle);
        TextView tvPercent = findViewById(R.id.tv_percent_center);
        TextView tvAchieved = findViewById(R.id.tv_achieved_val);
        TextView tvTarget = findViewById(R.id.tv_target_val);
        TextView tvGoodJob = findViewById(R.id.tv_good_job);
        
        View btnContinue = findViewById(R.id.btn_continue_cycle);
        View btnEnd = findViewById(R.id.btn_end_session);
        View btnBack = findViewById(R.id.btn_back);
        View btnAnalysis = findViewById(R.id.btn_view_analysis);

        if (pbCycle != null) pbCycle.setProgress(overallAcc);
        if (tvPercent != null) tvPercent.setText(overallAcc + "%");
        if (tvAchieved != null) tvAchieved.setText(String.valueOf(inhaleAcc));
        if (tvTarget != null) tvTarget.setText(String.valueOf(exhaleAcc));
        
        if (tvGoodJob != null) {
            if (overallAcc == 100) {
                tvGoodJob.setText("Perfect Session!");
            } else if (overallAcc >= 80) {
                tvGoodJob.setText("Good job!");
            } else {
                tvGoodJob.setText("Keep practicing!");
            }
        }

        // Setup "View Detailed Analysis" button
        if (btnAnalysis != null) {
            btnAnalysis.setOnClickListener(v -> {
                Intent intent = new Intent(this, PerformanceAnalysisActivity.class);
                intent.putExtra("CYCLES", cycles);
                intent.putExtra("TOTAL_CYCLES", cycles); // For cycle count display
                intent.putExtra("DURATION", durationSec);
                intent.putExtra("BREATHS", cycles);
                intent.putExtra("INHALE_ACCURACY", inhaleAcc);
                intent.putExtra("HOLD_ACCURACY", holdAcc);
                intent.putExtra("EXHALE_ACCURACY", exhaleAcc);
                intent.putExtra("OVERALL_ACCURACY", overallAcc);
                startActivity(intent);
            });
        }

        if (btnContinue != null) {
            btnContinue.setOnClickListener(v -> {
                Intent intent = new Intent(this, RecentSessionsActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
                finish();
            });
        }
        
        if (btnEnd != null) {
            btnEnd.setOnClickListener(v -> {
                Intent intent = new Intent(this, MainActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
                finish();
            });
        }

        if (btnBack != null) btnBack.setOnClickListener(v -> finish());
    }
}
