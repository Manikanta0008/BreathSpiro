package com.simats.lungsapp;

import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.os.Looper;
import android.view.MotionEvent;
import android.view.animation.Animation;
import android.view.animation.ScaleAnimation;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import com.simats.lungsapp.api.SessionRequest;
import com.simats.lungsapp.api.RetrofitClient;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class GuidedBreathingInteractiveActivity extends AppCompatActivity {

    private TextView tvSessionTimer, tvBreathInstruction, tvTimerSeconds, tvCycleCount, tvCyclePercent;
    private TextView tvInstructionMain, tvInstructionSub, tvStatusLegend;
    private View statusDot;
    private android.widget.Button btnAction;
    private android.widget.ProgressBar progressBreathCircle, progressSession;
    private CountDownTimer guideTimer, sessionTimer;
    private int currentCycle = 1;
    private int totalCycles = 10;
    private int sessionSeconds = 0;
    private boolean isPaused = false;
    
    // Sound Effects
    private com.simats.lungsapp.utils.SoundEffectManager soundManager;
    
    // Phase Management
    private int currentPhase = 0; 
    private static final int PHASE_INHALE = 0;
    private static final int PHASE_HOLD = 1;
    private static final int PHASE_EXHALE = 2;
    private static final int PHASE_HOLD_OUT = 3;
    
    // Phase Durations
    private int inhaleDuration = 4;
    private int holdDuration = 4;
    private int exhaleDuration = 6;
    private int holdOutDuration = 2;
    private int phaseCount = 4; // Standard 4-4-6-2 pattern

    // ========== TOUCH-BASED BREATHING DETECTION ==========
    private boolean isScreenPressed = false;
    
    // Per-phase touch tracking (milliseconds user correctly interacted)
    private long phaseCorrectMs = 0;
    private long phaseTotalMs = 0;
    private long lastTouchCheckTime = 0;
    
    // Per-cycle accuracy accumulators
    private long totalInhaleCorrectMs = 0, totalInhaleMs = 0;
    private long totalHoldCorrectMs = 0, totalHoldMs = 0;
    private long totalExhaleCorrectMs = 0, totalExhaleMs = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        try {
            EdgeToEdge.enable(this);
            setContentView(R.layout.activity_guided_breathing_interactive);
            
            View mainView = findViewById(R.id.main);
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
            
            // Initialize sound effects
            soundManager = new com.simats.lungsapp.utils.SoundEffectManager(this);
            
            android.content.SharedPreferences trainPrefs = getSharedPreferences(
                    TrainingSettingsActivity.PREFS_NAME, MODE_PRIVATE);
            int savedCycles = trainPrefs.getInt(TrainingSettingsActivity.KEY_BREATHS, 10);
            totalCycles = getIntent().getIntExtra("TOTAL_CYCLES", savedCycles);
            
            inhaleDuration = getIntent().getIntExtra("INHALE_SEC", 4);
            holdDuration = getIntent().getIntExtra("HOLD_SEC", 4);
            exhaleDuration = getIntent().getIntExtra("EXHALE_SEC", 6);
            holdOutDuration = getIntent().getIntExtra("HOLD_OUT_SEC", 2);
            
            initViews();
            updateDots(PHASE_INHALE);
            startSessionTimer();
            startPhase(PHASE_INHALE); 
            
        } catch (Exception e) {
             e.printStackTrace();
             finish();
        }
    }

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
        return super.dispatchTouchEvent(event); // Let buttons still work normally
    }

    private void updateDots(int activeIndex) {
        int[] dotIds = {R.id.dot1, R.id.dot2, R.id.dot3, R.id.dot4};
        for (int i = 0; i < dotIds.length; i++) {
            View dot = findViewById(dotIds[i]);
            if (dot != null) {
                if (i == activeIndex) {
                    dot.setBackgroundResource(R.drawable.dot_pager_active);
                } else {
                    dot.setBackgroundResource(R.drawable.dot_pager_inactive);
                }
            }
        }
    }

    private void initViews() {
        android.widget.ImageButton btnClose = findViewById(R.id.btn_close); 
        android.widget.ImageButton btnPause = findViewById(R.id.btn_pause);
        btnAction = findViewById(R.id.btn_action);
        
        tvSessionTimer = findViewById(R.id.tv_session_timer);
        tvBreathInstruction = findViewById(R.id.tv_breath_instruction);
        tvTimerSeconds = findViewById(R.id.tv_timer_seconds);
        tvCycleCount = findViewById(R.id.tv_cycle_count);
        tvCyclePercent = findViewById(R.id.tv_cycle_percent);
        
        tvInstructionMain = findViewById(R.id.tv_instruction_main);
        tvInstructionSub = findViewById(R.id.tv_instruction_sub);
        tvStatusLegend = findViewById(R.id.tv_status_legend);
        statusDot = findViewById(R.id.status_dot);
        
        progressBreathCircle = findViewById(R.id.progress_breath_circle);
        progressSession = findViewById(R.id.progress_session);

        if (btnClose != null)
            btnClose.setOnClickListener(v -> finish());
            
        if (btnAction != null)
            btnAction.setOnClickListener(v -> skipPhase());
            
        View.OnClickListener pauseListener = v -> togglePause();
        if (btnPause != null) btnPause.setOnClickListener(pauseListener);
    }

    private long timeLeftInPhase = 0;
    private int phaseDuration = 0;

    private void startPhase(int phase) {
        if (isPaused) return; 
        currentPhase = phase;
        updateDots(phase);

        tvCycleCount.setText("Cycle " + currentCycle + " of " + totalCycles);
        
        if (guideTimer != null) guideTimer.cancel();
        
        // Reset per-phase touch tracking
        phaseCorrectMs = 0;
        phaseTotalMs = 0;
        lastTouchCheckTime = System.currentTimeMillis();
        
        if (timeLeftInPhase <= 0) {
            switch (phase) {
            case PHASE_INHALE:
                phaseDuration = inhaleDuration;
                updatePhaseUI("Breathe In", "Press & hold the screen while breathing in", "Fill your lungs completely", "Expanding", R.drawable.dot_status_blue, "Skip to Next Phase");
                applyTheme(0);
                if (soundManager != null) soundManager.playInhale();
                break;
            case PHASE_HOLD:
                phaseDuration = holdDuration; 
                updatePhaseUI("Hold", "Keep pressing — hold your breath", "Keep your chest expanded", "Holding", R.drawable.dot_status_green, "Skip to Next Phase");
                applyTheme(1);
                if (soundManager != null) soundManager.playHold();
                break;
            case PHASE_EXHALE:
                phaseDuration = exhaleDuration; 
                updatePhaseUI("Breathe Out", "Release the screen while exhaling", "Empty your lungs completely", "Releasing", R.drawable.dot_status_orange, "Skip to Next Phase");
                applyTheme(2);
                if (soundManager != null) soundManager.playExhale();
                break;
            case PHASE_HOLD_OUT:
                phaseDuration = holdOutDuration;
                updatePhaseUI("Hold Out", "Keep released — wait for next breath", "Stay relaxed", "Waiting", R.drawable.dot_status_orange, currentCycle >= totalCycles ? "Skip to Results" : "Skip to Next Phase");
                applyTheme(1); // Use neutral hold theme
                break;
            }
            timeLeftInPhase = phaseDuration * 1000L;
            if (progressBreathCircle != null) progressBreathCircle.setMax(phaseDuration * 100);
        }

        final int maxDurationVal = (phaseDuration > 0) ? phaseDuration : 4;
        
        guideTimer = new CountDownTimer(timeLeftInPhase, 50) {
            @Override
            public void onTick(long millisUntilFinished) {
               if (isPaused) { 
                   timeLeftInPhase = millisUntilFinished;
                   cancel(); 
                   return; 
               }
               timeLeftInPhase = millisUntilFinished;
               
               // ========== REAL-TIME TOUCH ACCURACY TRACKING ==========
               long now = System.currentTimeMillis();
               long delta = now - lastTouchCheckTime;
               lastTouchCheckTime = now;
               phaseTotalMs += delta;
               
               // Check if user is doing the RIGHT thing for the current phase
               boolean correctAction = false;
               switch (currentPhase) {
                   case PHASE_INHALE:
                       correctAction = isScreenPressed;  // Should PRESS during inhale
                       break;
                   case PHASE_HOLD:
                       correctAction = isScreenPressed;  // Should HOLD (keep pressing)
                       break;
                   case PHASE_EXHALE:
                       correctAction = !isScreenPressed;  // Should RELEASE during exhale
                       break;
               }
               if (correctAction) {
                   phaseCorrectMs += delta;
               }
               // ========== END TOUCH TRACKING ==========
               
               // ========== LIVE VISUAL FEEDBACK ==========
               if (tvInstructionSub != null) {
                   if (correctAction) {
                       tvInstructionSub.setText("✅ Correct — keep going!");
                       tvInstructionSub.setTextColor(0xFF4CAF50); // Green
                   } else {
                       switch (currentPhase) {
                           case PHASE_INHALE:
                               tvInstructionSub.setText("❌ Press the screen now!");
                               break;
                           case PHASE_HOLD:
                               tvInstructionSub.setText("❌ Keep pressing the screen!");
                               break;
                           case PHASE_EXHALE:
                               tvInstructionSub.setText("❌ Release the screen now!");
                               break;
                       }
                       tvInstructionSub.setTextColor(0xFFF44336); // Red
                   }
               }
               // ========== END VISUAL FEEDBACK ==========
               
               int secondsLeft = (int) Math.ceil(millisUntilFinished / 1000.0);
               tvTimerSeconds.setText(secondsLeft + "s");
               
               long elapsed = (maxDurationVal * 1000L) - millisUntilFinished;
               int progress = (int) ((elapsed / (float)(maxDurationVal * 1000L)) * (maxDurationVal * 100));
               if (progressBreathCircle != null) progressBreathCircle.setProgress(progress);
            }

            @Override
            public void onFinish() {
                if (isPaused) return;
                timeLeftInPhase = 0;
                
                // Record final accuracy for this phase
                recordPhaseAccuracy();
                
                advancePhase();
            }
        }.start();
    }
    
    private void recordPhaseAccuracy() {
        // Add remaining time to total
        long now = System.currentTimeMillis();
        long delta = now - lastTouchCheckTime;
        phaseTotalMs += delta;
        
        boolean correctAction = false;
        switch (currentPhase) {
            case PHASE_INHALE: correctAction = isScreenPressed; break;
            case PHASE_HOLD: correctAction = isScreenPressed; break;
            case PHASE_EXHALE: correctAction = !isScreenPressed; break;
            case PHASE_HOLD_OUT: correctAction = !isScreenPressed; break;
        }
        if (correctAction) phaseCorrectMs += delta;
        
        // Accumulate into per-category totals
        switch (currentPhase) {
            case PHASE_INHALE:
                totalInhaleCorrectMs += phaseCorrectMs;
                totalInhaleMs += phaseTotalMs;
                break;
            case PHASE_HOLD:
                totalHoldCorrectMs += phaseCorrectMs;
                totalHoldMs += phaseTotalMs;
                break;
            case PHASE_EXHALE:
                totalExhaleCorrectMs += phaseCorrectMs;
                totalExhaleMs += phaseTotalMs;
                break;
            case PHASE_HOLD_OUT:
                // We'll add 'Hold Out' to 'Hold' category or keep separate? 
                // Let's add it to totalHold for simplicity or keep it separate.
                // Standard app uses Overall Accuracy anyway.
                totalHoldCorrectMs += phaseCorrectMs;
                totalHoldMs += phaseTotalMs;
                break;
        }
    }
    
    private void updatePhaseUI(String instruction, String main, String sub, String legend, int dotRes, String actionText) {
        if (tvBreathInstruction != null) tvBreathInstruction.setText(instruction);
        if (tvInstructionMain != null) tvInstructionMain.setText(main);
        if (tvInstructionSub != null) tvInstructionSub.setText(sub);
        if (tvStatusLegend != null) tvStatusLegend.setText(legend);
        if (statusDot != null) statusDot.setBackgroundResource(dotRes);
        if (btnAction != null) btnAction.setText(actionText);
    }
    
    private void advancePhase() {
        if (currentPhase == PHASE_INHALE) {
            startPhase(PHASE_HOLD);
        } else if (currentPhase == PHASE_HOLD) {
            startPhase(PHASE_EXHALE);
        } else if (currentPhase == PHASE_EXHALE) {
            startPhase(PHASE_HOLD_OUT);
        } else {
            nextCycle();
        }
    }
    
    private void skipPhase() {
        // Record accuracy even when skipping (will be low since phase cut short)
        recordPhaseAccuracy();
        timeLeftInPhase = 0;
        if (guideTimer != null) guideTimer.cancel();
        advancePhase();
    }

    private void nextCycle() {
        if (currentCycle >= totalCycles) {
            if (soundManager != null) soundManager.playComplete();
            
            // Calculate final accuracy scores with 5% human reaction buffer
            int inhaleAcc = totalInhaleMs > 0 ? Math.min(100, (int)(((totalInhaleCorrectMs * 100.0) / totalInhaleMs) + 5)) : 0;
            int holdAcc = totalHoldMs > 0 ? Math.min(100, (int)(((totalHoldCorrectMs * 100.0) / totalHoldMs) + 5)) : 0;
            int exhaleAcc = totalExhaleMs > 0 ? Math.min(100, (int)(((totalExhaleCorrectMs * 100.0) / totalExhaleMs) + 5)) : 0;
            int overallAcc = (inhaleAcc + holdAcc + exhaleAcc) / 3;
            
            // Save session and navigate AFTER sync completes
            saveSession(currentCycle, () -> {
                Intent intent = new Intent(this, SessionSummaryActivity.class);
                intent.putExtra("CYCLES", currentCycle);
                intent.putExtra("TOTAL_CYCLES", totalCycles);
                intent.putExtra("DURATION", sessionSeconds);
                intent.putExtra("BREATHS", currentCycle);
                intent.putExtra("INHALE_ACCURACY", inhaleAcc);
                intent.putExtra("HOLD_ACCURACY", holdAcc);
                intent.putExtra("EXHALE_ACCURACY", exhaleAcc);
                intent.putExtra("OVERALL_ACCURACY", overallAcc);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
                finish();
            });
            return;
        }
        currentCycle++;
        startPhase(PHASE_INHALE);
    }
    
    private void applyTheme(int phaseType) {
        View main = findViewById(R.id.main);
        if (main == null) return;
        
        int colorRes;
        switch (phaseType) {
            case 0: colorRes = R.color.bg_tint_blue; break;
            case 1: colorRes = R.color.bg_tint_green; break;
            case 2: colorRes = R.color.bg_tint_orange; break;
            default: colorRes = R.color.bg_screen; break;
        }
        main.setBackgroundColor(androidx.core.content.ContextCompat.getColor(this, colorRes));
        
        // Update Progress Bar Drawable based on phase
        if (progressBreathCircle != null) {
            int drawableRes;
            switch (phaseType) {
                case 0: drawableRes = R.drawable.circular_progress_blue_large; break;
                case 1: drawableRes = R.drawable.circular_progress_green_large; break;
                case 2: drawableRes = R.drawable.circular_progress_orange_large; break;
                default: drawableRes = R.drawable.circular_progress_blue_large; break;
            }
            progressBreathCircle.setProgressDrawable(androidx.core.content.ContextCompat.getDrawable(this, drawableRes));
        }
    }
    
    private void startSessionTimer() {
        if (sessionTimer != null) sessionTimer.cancel();
        sessionTimer = new CountDownTimer(3600000, 1000) {
            @Override
            public void onTick(long l) {
                if (!isPaused) {
                     sessionSeconds++;
                     int min = sessionSeconds / 60;
                     int sec = sessionSeconds % 60;
                     if (tvSessionTimer != null) tvSessionTimer.setText(String.format("%d:%02d", min, sec));
                }
            }
            @Override
            public void onFinish() { }
        }.start();
    }

    private void togglePause() {
        isPaused = true;
        if (guideTimer != null) guideTimer.cancel();
        
        android.app.Dialog dialog = new android.app.Dialog(this, android.R.style.Theme_Black_NoTitleBar_Fullscreen);
        dialog.setContentView(R.layout.dialog_session_paused);
        dialog.setCancelable(false);

        TextView tvCycles = dialog.findViewById(R.id.tv_dialog_cycles);
        TextView tvTime = dialog.findViewById(R.id.tv_dialog_time);
        if (tvCycles != null) tvCycles.setText(String.valueOf(currentCycle));
        int min = sessionSeconds / 60;
        int sec = sessionSeconds % 60;
        if (tvTime != null) tvTime.setText(String.format("%d:%02d", min, sec));

        dialog.findViewById(R.id.btn_resume).setOnClickListener(v -> {
            isPaused = false;
            dialog.dismiss();
            startPhase(currentPhase);
        });

        dialog.findViewById(R.id.btn_restart).setOnClickListener(v -> {
            dialog.dismiss();
            resetSession();
        });

        dialog.findViewById(R.id.btn_end_session).setOnClickListener(v -> {
            dialog.dismiss();
            navigateToHome();
        });

        dialog.show();
    }
    
    private void resetSession() {
        Intent intent = new Intent(this, StartSessionActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent);
        finish();
    }
    
    private void navigateToHome() {
        saveSession(currentCycle - 1, () -> {
            Intent intent = new Intent(this, StartSessionActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });
    }
    
    private void saveSession(int cyclesDone, Runnable onComplete) {
        if (cyclesDone <= 0) {
            if (onComplete != null) onComplete.run();
            return;
        }
        try {
            // Calculate real accuracy scores with 5% buffer
            int inhaleAcc = totalInhaleMs > 0 ? Math.min(100, (int)(((totalInhaleCorrectMs * 100.0) / totalInhaleMs) + 5)) : 0;
            int holdAcc = totalHoldMs > 0 ? Math.min(100, (int)(((totalHoldCorrectMs * 100.0) / totalHoldMs) + 5)) : 0;
            int exhaleAcc = totalExhaleMs > 0 ? Math.min(100, (int)(((totalExhaleCorrectMs * 100.0) / totalExhaleMs) + 5)) : 0;
            int overallAcc = (inhaleAcc + holdAcc + exhaleAcc) / 3;
            
            // Save to local Room DB
            com.simats.lungsapp.data.AppDatabase db = com.simats.lungsapp.data.AppDatabase.getInstance(this);
            com.simats.lungsapp.data.TrainingSessionEntity session = new com.simats.lungsapp.data.TrainingSessionEntity();
            session.sessionDurationSec = sessionSeconds;
            session.breathCount = cyclesDone; 
            session.completedCycles = cyclesDone;
            session.totalCycles = totalCycles;
            session.timestamp = System.currentTimeMillis();
            session.inhaleAccuracy = inhaleAcc;
            session.holdAccuracy = holdAcc;
            session.exhaleAccuracy = exhaleAcc;
            session.overallAccuracy = overallAcc;
            db.trainingSessionDao().insert(session);

            // ========== REMOTE SYNC TO DJANGO BACKEND ==========
            android.content.SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
            String currentUsername = prefs.getString("username", "anonymous");
            String deviceId = prefs.getString("device_id", "android_unknown");
            
            SessionRequest remoteReq = new SessionRequest();
            remoteReq.username = currentUsername;
            remoteReq.deviceId = deviceId;
            remoteReq.completedCycles = cyclesDone;
            remoteReq.breathCount = cyclesDone;
            remoteReq.totalCycles = totalCycles;
            remoteReq.sessionDurationSec = sessionSeconds;
            remoteReq.inhaleAccuracy = inhaleAcc;
            remoteReq.holdAccuracy = holdAcc;
            remoteReq.exhaleAccuracy = exhaleAcc;
            remoteReq.overallAccuracy = overallAcc;

            Toast.makeText(this, "Syncing to Cloud...", Toast.LENGTH_SHORT).show();

            // Safety timeout: navigate even if network hangs
            Handler timeoutHandler = new Handler(Looper.getMainLooper());
            final boolean[] handled = {false};
            Runnable timeoutRunnable = () -> {
                if (!handled[0]) {
                    handled[0] = true;
                    android.util.Log.w("SYNC", "Sync timed out, navigating anyway");
                    if (onComplete != null) onComplete.run();
                }
            };
            timeoutHandler.postDelayed(timeoutRunnable, 3000); // 3 second timeout

            RetrofitClient.getApiService().postSession(remoteReq).enqueue(new Callback<Void>() {
                @Override
                public void onResponse(Call<Void> call, Response<Void> response) {
                    if (handled[0]) return;
                    handled[0] = true;
                    timeoutHandler.removeCallbacks(timeoutRunnable);
                    new Handler(Looper.getMainLooper()).post(() -> {
                        if (response.isSuccessful()) {
                            android.util.Log.d("SYNC", "Session synced successfully!");
                            Toast.makeText(GuidedBreathingInteractiveActivity.this, "☁️ Cloud Sync: Success!", Toast.LENGTH_SHORT).show();
                        } else {
                            android.util.Log.e("SYNC", "Sync failed: " + response.code());
                            Toast.makeText(GuidedBreathingInteractiveActivity.this, "Cloud Sync Failed: " + response.code(), Toast.LENGTH_LONG).show();
                        }
                        if (onComplete != null) onComplete.run();
                    });
                }

                @Override
                public void onFailure(Call<Void> call, Throwable t) {
                    if (handled[0]) return;
                    handled[0] = true;
                    timeoutHandler.removeCallbacks(timeoutRunnable);
                    new Handler(Looper.getMainLooper()).post(() -> {
                        android.util.Log.e("SYNC", "Network error: " + t.getMessage());
                        Toast.makeText(GuidedBreathingInteractiveActivity.this, "Network Error: " + t.getMessage(), Toast.LENGTH_LONG).show();
                        if (onComplete != null) onComplete.run();
                    });
                }
            });

        } catch (Exception e) {
            android.util.Log.e("SESSION", "Save session exception: " + e.getMessage());
            if (onComplete != null) onComplete.run();
        }
    }

    @Override
    public void onBackPressed() {
        if (!isPaused) togglePause();
        else togglePause();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (guideTimer != null) guideTimer.cancel();
        if (sessionTimer != null) sessionTimer.cancel();
        if (soundManager != null) soundManager.release();
    }
}
