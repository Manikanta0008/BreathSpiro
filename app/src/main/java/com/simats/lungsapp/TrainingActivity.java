package com.simats.lungsapp;

import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.view.View;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class TrainingActivity extends AppCompatActivity {

    private TextView tvSessionTimer, tvCountdown, tvInstruction, tvCycleCount, tvCyclePercent;
    private ProgressBar progressSession, progressCircle;
    private ImageView btnPause, btnClose;
    private boolean isPaused = false;
    private int currentCycle = 1;
    private int totalCycles = 10;
    private int sessionSeconds = 0;
    
    // Timer handlers
    private Handler sessionHandler = new Handler();
    private Runnable sessionRunnable;
    private CountDownTimer breathTimer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        try {
            setContentView(R.layout.activity_training);
            
            initViews();
            setupListeners();
            startSession();
            
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Error starting training: " + e.getMessage(), Toast.LENGTH_LONG).show();
            finish();
        }
    }

    private void initViews() {
        tvSessionTimer = findViewById(R.id.tv_session_timer);
        tvCountdown = findViewById(R.id.tv_countdown);
        tvInstruction = findViewById(R.id.tv_instruction);
        tvCycleCount = findViewById(R.id.tv_cycle_count);
        tvCyclePercent = findViewById(R.id.tv_cycle_percent);
        progressSession = findViewById(R.id.progress_session);
        progressCircle = findViewById(R.id.progress_circle);
        btnPause = findViewById(R.id.btn_pause);
        btnClose = findViewById(R.id.btn_close);
    }

    private void setupListeners() {
        btnClose.setOnClickListener(v -> closeSession());
        btnPause.setOnClickListener(v -> togglePause());
        findViewById(R.id.btn_guide).setOnClickListener(v -> {
            startActivity(new android.content.Intent(this, GuidedBreathingInfoActivity.class));
        });
    }

    private void startSession() {
        // Start Session Timer
        sessionRunnable = new Runnable() {
            @Override
            public void run() {
                if (!isPaused) {
                    sessionSeconds++;
                    int min = sessionSeconds / 60;
                    int sec = sessionSeconds % 60;
                    tvSessionTimer.setText(String.format("%d:%02d", min, sec));
                }
                sessionHandler.postDelayed(this, 1000);
            }
        };
        sessionHandler.post(sessionRunnable);

        // Start Breathing Cycle
        startBreathCycle();
    }

    private void startBreathCycle() {
        if (currentCycle > totalCycles) {
            Toast.makeText(this, "Session Complete!", Toast.LENGTH_LONG).show();
            // Go to Recent Sessions (Training History) Summary
            android.content.Intent intent = new android.content.Intent(this, RecentSessionsActivity.class);
            intent.addFlags(android.content.Intent.FLAG_ACTIVITY_CLEAR_TOP | android.content.Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
            return;
        }

        updateCycleUI();
        
        // 4 seconds Inhale
        runPhase("Breathe In", 4, () -> {
            // 3 seconds Hold
            runPhase("Hold", 3, () -> {
                // 5 seconds Exhale
                runPhase("Breathe Out", 5, () -> {
                    currentCycle++;
                    startBreathCycle();
                });
            });
        });
    }

    private void runPhase(String instruction, int durationSec, Runnable onComplete) {
        if (isDestroyed() || isFinishing()) return;

        tvInstruction.setText(instruction);
        // Change color based on phase if needed
        
        if (breathTimer != null) breathTimer.cancel();
        
        breathTimer = new CountDownTimer(durationSec * 1000L, 100) {
            @Override
            public void onTick(long millisUntilFinished) {
                if (isPaused) return; // Simple pause handling mechanism needed for CountDownTimer, but for safety lets keep running
                
                int secondsLeft = (int) (millisUntilFinished / 1000) + 1;
                tvCountdown.setText(String.valueOf(secondsLeft));
                
                // Update progress circle logic
                int totalMillis = durationSec * 1000;
                int progress = (int) (((totalMillis - millisUntilFinished) * 100) / totalMillis);
                progressCircle.setProgress(progress);
            }

            @Override
            public void onFinish() {
                if (onComplete != null) onComplete.run();
            }
        }.start();
    }

    private void updateCycleUI() {
        tvCycleCount.setText("Cycle " + currentCycle + " of " + totalCycles);
        int percent = (int) (((float)currentCycle / totalCycles) * 100);
        tvCyclePercent.setText(percent + "%");
        progressSession.setProgress(percent);
    }

    private void togglePause() {
        isPaused = true; // Pause the underlying logic
        
        // Show Full Screen Pause Dialog
        android.app.Dialog dialog = new android.app.Dialog(this, android.R.style.Theme_Black_NoTitleBar_Fullscreen);
        dialog.setContentView(R.layout.dialog_session_paused);
        dialog.setCancelable(false); // Force user to choose an action

        // Init Views
        TextView tvCycles = dialog.findViewById(R.id.tv_dialog_cycles);
        TextView tvTime = dialog.findViewById(R.id.tv_dialog_time);
        TextView tvVolume = dialog.findViewById(R.id.tv_dialog_volume);
        
        // Calculate and Set Stats
        tvCycles.setText(String.valueOf(currentCycle));
        
        int min = sessionSeconds / 60;
        int sec = sessionSeconds % 60;
        tvTime.setText(String.format("%d:%02d", min, sec));
        
        // Mock volume calculation (e.g. 500ml per cycle)
        double volumeLiters = (currentCycle * 500) / 1000.0;
        tvVolume.setText(String.format("%.1fL", volumeLiters));

        // Listeners
        dialog.findViewById(R.id.btn_resume).setOnClickListener(v -> {
            isPaused = false;
            dialog.dismiss();
            Toast.makeText(this, "Resuming...", Toast.LENGTH_SHORT).show();
        });

        dialog.findViewById(R.id.btn_restart).setOnClickListener(v -> {
            dialog.dismiss();
            showResetDialog();
        });

        dialog.findViewById(R.id.btn_end_session).setOnClickListener(v -> {
            dialog.dismiss();
            finish(); // Return to previous screen
        });

        dialog.show();
    }

    private void closeSession() {
        // Show Reset Dialog instead of closing immediately
        showResetDialog();
    }

    private void showResetDialog() {
        android.app.Dialog dialog = new android.app.Dialog(this);
        dialog.setContentView(R.layout.dialog_reset_session);
        dialog.getWindow().setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT));

        // Init Dialog Views
        View btnCloseDialog = dialog.findViewById(R.id.btn_dialog_close);
        View btnReset = dialog.findViewById(R.id.btn_reset_confirm);
        View btnContinue = dialog.findViewById(R.id.btn_continue);

        // Listeners
        btnCloseDialog.setOnClickListener(v -> dialog.dismiss());
        
        btnContinue.setOnClickListener(v -> dialog.dismiss());
        
        btnReset.setOnClickListener(v -> {
            // Reset Logic
            resetSession();
            dialog.dismiss();
            Toast.makeText(this, "Session Reset", Toast.LENGTH_SHORT).show();
        });

        dialog.show();
    }

    private void resetSession() {
        // Reset timers and counters
        isPaused = false;
        currentCycle = 1;
        sessionSeconds = 0;
        
        if (sessionHandler != null) sessionHandler.removeCallbacks(sessionRunnable);
        if (breathTimer != null) breathTimer.cancel();
        
        startSession(); // Re-start
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (sessionHandler != null) sessionHandler.removeCallbacks(sessionRunnable);
        if (breathTimer != null) breathTimer.cancel();
    }
}
