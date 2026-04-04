package com.simats.lungsapp;

import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.view.MotionEvent;
import android.view.View;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class TrainingActivity extends AppCompatActivity {

    private TextView tvSessionTimer, tvCountdown, tvInstruction, tvCycleCount, tvCyclePercent;
    private TextView tvCurrentVolume, tvTargetVolume;
    private ProgressBar progressSession, progressCircle;
    private ImageView btnPause, btnClose;
    private View trainingRoot;
    private boolean isPaused = false;
    private int currentCycle = 1;
    private int totalCycles = 10;
    private int sessionSeconds = 0;
    private int targetVolumeMl = 2000;

    private Handler sessionHandler = new Handler();
    private Runnable sessionRunnable;
    private CountDownTimer breathTimer;

    // ========== TOUCH-BASED BREATHING DETECTION ==========
    private boolean isScreenPressed = false;
    private String currentPhaseName = "";
    
    // Per-phase touch tracking
    private long phaseCorrectMs = 0;
    private long phaseTotalMs = 0;
    private long lastTouchCheckTime = 0;
    
    // Accuracy accumulators across ALL cycles
    private long totalInhaleCorrectMs = 0, totalInhaleMs = 0;
    private long totalHoldCorrectMs = 0, totalHoldMs = 0;
    private long totalExhaleCorrectMs = 0, totalExhaleMs = 0;

    // ========== TOUCH DETECTION — Intercepts ALL screen touches ==========
    @Override
    public boolean dispatchTouchEvent(MotionEvent event) {
        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                isScreenPressed = true;
                break;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                isScreenPressed = false;
                break;
        }
        return super.dispatchTouchEvent(event);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        try {
            setContentView(R.layout.activity_training);
            
            initViews();
            loadSettings();
            setupListeners();
            startSession();
            
        } catch (Exception e) {
            e.printStackTrace();
            finish();
        }
    }

    private void initViews() {
        tvSessionTimer = findViewById(R.id.tv_session_timer);
        tvCountdown = findViewById(R.id.tv_countdown);
        tvCycleCount = findViewById(R.id.tv_cycle_count);
        tvCyclePercent = findViewById(R.id.tv_cycle_percent);
        tvCurrentVolume = findViewById(R.id.tv_current_volume_val);
        tvTargetVolume = findViewById(R.id.tv_target_volume_val);

        progressSession = findViewById(R.id.progress_session);
        progressCircle = findViewById(R.id.progress_circle);
        btnPause = findViewById(R.id.btn_pause);
        btnClose = findViewById(R.id.btn_close);
        trainingRoot = findViewById(R.id.training_root);
        tvInstruction = findViewById(R.id.id_instruction_badge);
    }

    private void loadSettings() {
        android.content.SharedPreferences prefs = getSharedPreferences(com.simats.lungsapp.TrainingSettingsActivity.PREFS_NAME, MODE_PRIVATE);
        totalCycles = prefs.getInt(com.simats.lungsapp.TrainingSettingsActivity.KEY_BREATHS, 10);
        targetVolumeMl = prefs.getInt(com.simats.lungsapp.TrainingSettingsActivity.KEY_TARGET_VOLUME, 2000);

        if (tvTargetVolume != null) tvTargetVolume.setText(targetVolumeMl + " ml");
        updateCycleUI();
    }

    private void setupListeners() {
        if (btnClose != null) btnClose.setOnClickListener(v -> finish());
        if (btnPause != null) btnPause.setOnClickListener(v -> togglePause());

        View btnGuide = findViewById(R.id.btn_guide);
        if (btnGuide != null) {
            btnGuide.setOnClickListener(v -> {
                Intent intent = new Intent(this, GuidedBreathingInfoActivity.class);
                startActivity(intent);
            });
        }
    }

    private void startSession() {
        sessionRunnable = new Runnable() {
            @Override
            public void run() {
                if (!isPaused) {
                    sessionSeconds++;
                    int min = sessionSeconds / 60;
                    int sec = sessionSeconds % 60;
                    if (tvSessionTimer != null) tvSessionTimer.setText(String.format("%d:%02d", min, sec));
                }
                sessionHandler.postDelayed(this, 1000);
            }
        };
        sessionHandler.post(sessionRunnable);
        startBreathCycle();
    }

    private void startBreathCycle() {
        if (currentCycle > totalCycles) {
            finishSession();
            return;
        }

        updateCycleUI();
        updateVolumeUI();

        runPhase("Breathe In", "👆 Press & hold screen", 4, () -> {
            runPhase("Hold", "👆 Keep pressing", 4, () -> {
                runPhase("Breathe Out", "✋ Release the screen", 6, () -> {
                    runPhase("Hold Out", "✋ Keep released", 2, () -> {
                        currentCycle++;
                        startBreathCycle();
                    });
                });
            });
        });
    }

    private void runPhase(String instruction, String touchHint, int durationSec, Runnable onComplete) {
        if (isDestroyed() || isFinishing()) return;
        currentPhaseName = instruction;
        if (tvInstruction != null) {
            tvInstruction.setText(instruction + "\n" + touchHint);
        }
        
        // Reset per-phase tracking
        phaseCorrectMs = 0;
        phaseTotalMs = 0;
        lastTouchCheckTime = System.currentTimeMillis();
        
        if (breathTimer != null) breathTimer.cancel();
        
        breathTimer = new CountDownTimer(durationSec * 1000L, 50) {
            @Override
            public void onTick(long millisUntilFinished) {
                if (isPaused) return;
                
                // ========== REAL-TIME TOUCH ACCURACY TRACKING ==========
                long now = System.currentTimeMillis();
                long delta = now - lastTouchCheckTime;
                lastTouchCheckTime = now;
                phaseTotalMs += delta;
                
                boolean shouldPress = currentPhaseName.equals("Breathe In") || currentPhaseName.equals("Hold");
                boolean correctAction = (shouldPress == isScreenPressed);
                
                if (correctAction) {
                    phaseCorrectMs += delta;
                }
                
                // ========== LIVE VISUAL FEEDBACK — VERY OBVIOUS ==========
                if (tvInstruction != null && trainingRoot != null) {
                    if (correctAction) {
                        tvInstruction.setText(instruction + "\n✅ PERFECT");
                        trainingRoot.setBackgroundColor(0x334CAF50); // Semi-transparent Green
                        if (progressCircle != null) progressCircle.setAlpha(1.0f);
                    } else {
                        String msg = shouldPress ? "❌ PRESS SCREEN" : "❌ RELEASE SCREEN";
                        tvInstruction.setText(instruction + "\n" + msg);
                        trainingRoot.setBackgroundColor(0x33F44336); // Semi-transparent Red
                        if (progressCircle != null) progressCircle.setAlpha(0.5f);
                    }
                }
                
                int secondsLeft = (int) Math.ceil(millisUntilFinished / 1000.0);
                if (tvCountdown != null) tvCountdown.setText(String.valueOf(secondsLeft));
                int progress = (int) (((durationSec * 1000L - millisUntilFinished) * 100) / (durationSec * 1000L));
                if (progressCircle != null) progressCircle.setProgress(progress);
            }

            @Override
            public void onFinish() {
                // Record accuracy for this phase
                long now = System.currentTimeMillis();
                long delta = now - lastTouchCheckTime;
                phaseTotalMs += delta;
                boolean shouldPress = currentPhaseName.equals("Breathe In") || currentPhaseName.equals("Hold");
                if (shouldPress == isScreenPressed) phaseCorrectMs += delta;
                
                // Accumulate into category totals
                if (currentPhaseName.equals("Breathe In")) {
                    totalInhaleCorrectMs += phaseCorrectMs;
                    totalInhaleMs += phaseTotalMs;
                } else if (currentPhaseName.equals("Hold") || currentPhaseName.equals("Hold Out")) {
                    totalHoldCorrectMs += phaseCorrectMs;
                    totalHoldMs += phaseTotalMs;
                } else if (currentPhaseName.equals("Breathe Out")) {
                    totalExhaleCorrectMs += phaseCorrectMs;
                    totalExhaleMs += phaseTotalMs;
                }
                
                // Reset visual feedback for next phase transition
                if (trainingRoot != null) trainingRoot.setBackgroundColor(android.graphics.Color.TRANSPARENT);
                if (progressCircle != null) progressCircle.setAlpha(1.0f);
                
                if (onComplete != null) onComplete.run();
            }
        }.start();
    }

    private void updateCycleUI() {
        if (tvCycleCount != null) tvCycleCount.setText("Cycle " + Math.min(currentCycle, totalCycles) + " of " + totalCycles);
        int percent = (int) (((float)Math.min(currentCycle, totalCycles) / totalCycles) * 100);
        if (tvCyclePercent != null) tvCyclePercent.setText(percent + "%");
        if (progressSession != null) progressSession.setProgress(percent);
    }

    private void updateVolumeUI() {
        int currentVol = (int) (((float)Math.min(currentCycle, totalCycles) / totalCycles) * targetVolumeMl);
        if (tvCurrentVolume != null) tvCurrentVolume.setText(currentVol + " ml");
    }

    private void finishSession() {
        // Calculate real accuracy scores with a 5% buffer for human reaction time latency
        int rawInhale = totalInhaleMs > 0 ? (int)((totalInhaleCorrectMs * 100) / totalInhaleMs) : 0;
        int rawHold = totalHoldMs > 0 ? (int)((totalHoldCorrectMs * 100) / totalHoldMs) : 0;
        int rawExhale = totalExhaleMs > 0 ? (int)((totalExhaleCorrectMs * 100) / totalExhaleMs) : 0;
        
        // Add 5% buffer and cap at 100% to allow users to score perfectly
        int inhaleAcc = rawInhale > 0 ? Math.min(100, rawInhale + 5) : 0;
        int holdAcc = rawHold > 0 ? Math.min(100, rawHold + 5) : 0;
        int exhaleAcc = rawExhale > 0 ? Math.min(100, rawExhale + 5) : 0;
        int overallAcc = (inhaleAcc + holdAcc + exhaleAcc) / 3;
        
        saveSessionToDb(inhaleAcc, holdAcc, exhaleAcc, overallAcc);
        
        Intent intent = new Intent(this, CycleResultActivity.class);
        intent.putExtra("ACHIEVED_ML", targetVolumeMl);
        intent.putExtra("TARGET_ML", targetVolumeMl);
        intent.putExtra("SESSION_COMPLETE", true);
        intent.putExtra("CYCLES", totalCycles);
        intent.putExtra("DURATION", sessionSeconds);
        intent.putExtra("INHALE_ACCURACY", inhaleAcc);
        intent.putExtra("HOLD_ACCURACY", holdAcc);
        intent.putExtra("EXHALE_ACCURACY", exhaleAcc);
        intent.putExtra("OVERALL_ACCURACY", overallAcc);
        startActivity(intent);
        finish();
    }

    private void saveSessionToDb(int inhaleAcc, int holdAcc, int exhaleAcc, int overallAcc) {
        final int completed = totalCycles;
        final int total = totalCycles;
        final int duration = sessionSeconds;
        final int breaths = totalCycles;

        // Save locally to Room Database (100% offline) with real accuracy
        new Thread(() -> {
            try {
                android.content.SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
                String username = prefs.getString("username", "");
                
                com.simats.lungsapp.data.AppDatabase db = com.simats.lungsapp.data.AppDatabase.getInstance(this);
                com.simats.lungsapp.data.TrainingSessionEntity session = new com.simats.lungsapp.data.TrainingSessionEntity();
                session.username = username;
                session.sessionDurationSec = duration;
                session.breathCount = breaths;
                session.completedCycles = completed;
                session.totalCycles = total;
                session.timestamp = System.currentTimeMillis();
                session.inhaleAccuracy = inhaleAcc;
                session.holdAccuracy = holdAcc;
                session.exhaleAccuracy = exhaleAcc;
                session.overallAccuracy = overallAcc;
                db.trainingSessionDao().insert(session);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    private void togglePause() {
        isPaused = true;
        android.app.Dialog dialog = new android.app.Dialog(this, android.R.style.Theme_Black_NoTitleBar_Fullscreen);
        dialog.setContentView(R.layout.dialog_session_paused);
        dialog.setCancelable(false);

        TextView tvCycles = dialog.findViewById(R.id.tv_dialog_cycles);
        TextView tvTime = dialog.findViewById(R.id.tv_dialog_time);
        TextView tvVolume = dialog.findViewById(R.id.tv_dialog_volume);
        
        if (tvCycles != null) tvCycles.setText(String.valueOf(currentCycle));
        int min = sessionSeconds / 60;
        int sec = sessionSeconds % 60;
        if (tvTime != null) tvTime.setText(String.format("%d:%02d", min, sec));
        
        int currentVol = (int) (((float)Math.min(currentCycle, totalCycles) / totalCycles) * targetVolumeMl);
        if (tvVolume != null) tvVolume.setText(String.format("%.1fL", currentVol / 1000.0));

        dialog.findViewById(R.id.btn_resume).setOnClickListener(v -> {
            isPaused = false;
            dialog.dismiss();
        });

        dialog.findViewById(R.id.btn_restart).setOnClickListener(v -> {
            dialog.dismiss();
            resetSession();
        });

        dialog.findViewById(R.id.btn_end_session).setOnClickListener(v -> {
            dialog.dismiss();
            finish();
        });

        dialog.show();
    }

    private void resetSession() {
        isPaused = false;
        currentCycle = 1;
        sessionSeconds = 0;
        totalInhaleCorrectMs = 0; totalInhaleMs = 0;
        totalHoldCorrectMs = 0; totalHoldMs = 0;
        totalExhaleCorrectMs = 0; totalExhaleMs = 0;
        if (breathTimer != null) breathTimer.cancel();
        startBreathCycle();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (sessionHandler != null) sessionHandler.removeCallbacks(sessionRunnable);
        if (breathTimer != null) breathTimer.cancel();
    }
}
