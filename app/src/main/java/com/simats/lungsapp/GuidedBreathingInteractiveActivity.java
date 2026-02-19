package com.simats.lungsapp;

import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.animation.Animation;
import android.view.animation.ScaleAnimation;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class GuidedBreathingInteractiveActivity extends AppCompatActivity {

    private TextView tvSessionTimer, tvBreathInstruction, tvTimerSeconds, tvCycleCount, tvCyclePercent;
    private android.widget.ProgressBar progressBreathCircle, progressSession;
    private CountDownTimer guideTimer, sessionTimer;
    private int currentCycle = 1;
    private int totalCycles = 10;
    private int sessionSeconds = 0;
    private boolean isPaused = false;
    
    // Phase Management
    private int currentPhase = 0; // 0=Inhale, 1=Hold, 2=Exhale
    private static final int PHASE_INHALE = 0;
    private static final int PHASE_HOLD = 1;
    private static final int PHASE_EXHALE = 2;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        try {
            EdgeToEdge.enable(this);
            setContentView(R.layout.activity_guided_breathing_interactive);
            
            ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content), (v, insets) -> {
                Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
                return insets;
            });
            
            initViews();
            startSessionTimer();
            startPhase(PHASE_INHALE); // Start with Inhale
            
        } catch (Exception e) {
             e.printStackTrace();
             finish();
        }
    }

    private void initViews() {
        android.widget.ImageButton btnClose = findViewById(R.id.btn_close); 
        android.widget.ImageButton btnPause = findViewById(R.id.btn_pause);
        TextView btnGuide = findViewById(R.id.btn_guide); // "Show Breathing Guide" button, acts as skip/function for now?
        
        tvSessionTimer = findViewById(R.id.tv_session_timer);
        tvBreathInstruction = findViewById(R.id.tv_breath_instruction);
        tvTimerSeconds = findViewById(R.id.tv_timer_seconds);
        tvCycleCount = findViewById(R.id.tv_cycle_count);
        tvCyclePercent = findViewById(R.id.tv_cycle_percent);
        
        progressBreathCircle = findViewById(R.id.progress_breath_circle);
        progressSession = findViewById(R.id.progress_session);

        // Listeners
        if (btnClose != null)
            btnClose.setOnClickListener(v -> finish());
            
        if (btnGuide != null)
            btnGuide.setOnClickListener(v -> showBreathingGuideDialog());
            
        // Enhanced Pause Logic: Multiple trigger points
        View.OnClickListener pauseListener = v -> togglePause();

        if (btnPause != null) {
            btnPause.setOnClickListener(pauseListener);
            android.util.Log.d("LungsApp", "Pause Button Initialized: " + btnPause.toString());
        } else {
            android.util.Log.e("LungsApp", "CRITICAL ERROR: Pause Button (btn_pause) NOT FOUND in View Hierarchy");
            Toast.makeText(this, "Debug: Pause Button Missing from Layout!", Toast.LENGTH_LONG).show();
        }

        // Tap Center Circle or Timer to Pause (Fallback for Accessibility/Touch issues)
        if (progressBreathCircle != null) progressBreathCircle.setOnClickListener(pauseListener);
        if (tvTimerSeconds != null) tvTimerSeconds.setOnClickListener(pauseListener);
        if (tvBreathInstruction != null) tvBreathInstruction.setOnClickListener(pauseListener);
    }

    private void showBreathingGuideDialog() {
        // 1. Manually pause session (Stop timers, but DO NOT show Pause Dialog)
        isPaused = true;
        if (guideTimer != null) guideTimer.cancel();
        
        android.app.Dialog guideDialog = new android.app.Dialog(this, android.R.style.Theme_Black_NoTitleBar_Fullscreen);
        guideDialog.setContentView(R.layout.dialog_breathing_guide);
        if (guideDialog.getWindow() != null)
            guideDialog.getWindow().setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(0xFF101820));

        // Init Dialog Views
        View btnClose = guideDialog.findViewById(R.id.btn_guide_close);
        View btnReturn = guideDialog.findViewById(R.id.btn_return_training);
        View centerCircle = guideDialog.findViewById(R.id.guide_circle_center);
        View middleRipple = guideDialog.findViewById(R.id.guide_ripple_middle);
        
        // Setup Animation
        ScaleAnimation pulse = new ScaleAnimation(0.8f, 1.2f, 0.8f, 1.2f, 
                Animation.RELATIVE_TO_SELF, 0.5f, Animation.RELATIVE_TO_SELF, 0.5f);
        pulse.setDuration(2000);
        pulse.setRepeatCount(Animation.INFINITE);
        pulse.setRepeatMode(Animation.REVERSE);
        
        if (centerCircle != null) centerCircle.startAnimation(pulse);
        if (middleRipple != null) middleRipple.startAnimation(pulse);

        // Listeners
        View.OnClickListener closeListener = v -> {
            guideDialog.dismiss();
            
            // 2. Auto-Resume Session (Time & Training)
            isPaused = false;
            Toast.makeText(this, "Resuming Training...", Toast.LENGTH_SHORT).show();
            resumePhase(); 
        };
        
        if (btnClose != null) btnClose.setOnClickListener(closeListener);
        if (btnReturn != null) btnReturn.setOnClickListener(closeListener);
        
        guideDialog.show();
    }

    private long timeLeftInPhase = 0; // Remaining time for current phase
    private int phaseDuration = 0; // Original duration of the phase in seconds

    // Phase Logic
    private void startPhase(int phase) {
        if (isPaused) return; // Don't start if paused
        currentPhase = phase;
        
        tvCycleCount.setText("Cycle " + currentCycle + " of " + totalCycles);
        int percent = (int)(((float)currentCycle / totalCycles) * 100);
        tvCyclePercent.setText(percent + "%");
        if (progressSession != null) progressSession.setProgress(percent);
        
        // Cancel existing phase timer
        if (guideTimer != null) guideTimer.cancel();
        
        // Determine duration only if NOT resuming (timeLeftInPhase <= 0 implies fresh start)
        if (timeLeftInPhase <= 0) {
            switch (phase) {
                case PHASE_INHALE:
                    phaseDuration = 4;
                    updateUI("Breathe In", R.drawable.bg_pill_blue);
                    break;
                case PHASE_HOLD:
                    phaseDuration = 3; 
                    updateUI("Hold", R.drawable.bg_pill_green);
                    break;
                case PHASE_EXHALE:
                    phaseDuration = 5; 
                    updateUI("Breathe Out", R.drawable.bg_pill_orange);
                    break;
            }
            timeLeftInPhase = phaseDuration * 1000L;
            if (progressBreathCircle != null) progressBreathCircle.setMax(phaseDuration * 100);
        }

        final int maxDurationVal = (phaseDuration > 0) ? phaseDuration : 4; // Safety
        
        // Start Timer with remaining time
        guideTimer = new CountDownTimer(timeLeftInPhase, 50) {
            @Override
            public void onTick(long millisUntilFinished) {
               if (isPaused) { 
                   // Capture remaining time when pausing
                   timeLeftInPhase = millisUntilFinished;
                   cancel(); 
                   return; 
               }
               timeLeftInPhase = millisUntilFinished;
               
               int secondsLeft = (int) Math.ceil(millisUntilFinished / 1000.0);
               tvTimerSeconds.setText(String.valueOf(secondsLeft));
               
               // Progress interpolation
               long elapsed = (maxDurationVal * 1000L) - millisUntilFinished;
               int progress = (int) ((elapsed / (float)(maxDurationVal * 1000L)) * (maxDurationVal * 100));
               if (progressBreathCircle != null) progressBreathCircle.setProgress(progress);
            }

            @Override
            public void onFinish() {
                if (isPaused) return;
                timeLeftInPhase = 0; // Reset for next phase
                advancePhase();
            }
        }.start();
    }
    
    private void updateUI(String text, int bgResId) {
        tvBreathInstruction.setText(text);
        
        // Dynamic background tinting if we don't have all drawables
        // For now, assuming we use blue pill for all or simple changes
        // But better to set tint if resource exists
        // tvBreathInstruction.setBackgroundResource(bgResId); 
    }
    
    // Activity Result Launcher Code normally needed, but we use simple startActivityForResult for legacy or new API
    // Let's use simple logic: When user clicks "Skip to Result" (which corresponds to Cycle End in this context)
    
    private void advancePhase() {
        if (currentPhase == PHASE_INHALE) {
            startPhase(PHASE_HOLD);
        } else if (currentPhase == PHASE_HOLD) {
            startPhase(PHASE_EXHALE);
        } else {
            // End of Cycle -> DIRECTLY go to next cycle (Skip Result Screen)
            nextCycle();
        }
    }
    
    private void skipPhase() {
        // Robust check using state instead of UI text
        if (currentPhase == PHASE_EXHALE) {
             nextCycle();
        } else {
            Toast.makeText(this, "Skipping to next phase...", Toast.LENGTH_SHORT).show();
            advancePhase();
        }
    }
    
    private void showCycleResult() {
        // Deprecated: We now skip this and go straight to next cycle
        nextCycle();
    }
    
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        // No longer needed for cycle results
    }

    private void nextCycle() {
        if (currentCycle >= totalCycles) {
            android.widget.Toast.makeText(this, "Session Complete!", android.widget.Toast.LENGTH_LONG).show();
            // Go to Recent Sessions (Training History) Summary
            Intent intent = new Intent(this, RecentSessionsActivity.class);
            // Clear previous activities so user cannot go back to training session
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
            return;
        }
        currentCycle++;
        startPhase(PHASE_INHALE);
    }
    
    // --- UI Updates ---
    
    // updateTimerDisplay removed as it's handled within timer
    
    // applyTheme removed as we use simple colors now
    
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
        try {
            android.widget.Toast.makeText(this, "Pause Clicked", android.widget.Toast.LENGTH_SHORT).show(); // Debug
            
            isPaused = true;
            if (guideTimer != null) {
                 guideTimer.cancel();
            }
            
            android.app.Dialog dialog = new android.app.Dialog(this, android.R.style.Theme_Black_NoTitleBar_Fullscreen);
            dialog.setContentView(R.layout.dialog_session_paused);
            dialog.setCancelable(false);
    
            TextView tvCycles = dialog.findViewById(R.id.tv_dialog_cycles);
            TextView tvTime = dialog.findViewById(R.id.tv_dialog_time);
            
            if (tvCycles != null) tvCycles.setText(String.valueOf(currentCycle));
            
            int min = sessionSeconds / 60;
            int sec = sessionSeconds % 60;
            if (tvTime != null) tvTime.setText(String.format("%d:%02d", min, sec));
    
            View btnResume = dialog.findViewById(R.id.btn_resume);
            if (btnResume != null) {
                btnResume.setOnClickListener(v -> {
                    isPaused = false;
                    dialog.dismiss();
                    resumePhase();
                });
            }
    
            View btnRestart = dialog.findViewById(R.id.btn_restart);
            if (btnRestart != null) {
                btnRestart.setOnClickListener(v -> {
                    dialog.dismiss();
                    showResetDialog();
                });
            }
    
            View btnEnd = dialog.findViewById(R.id.btn_end_session);
            if (btnEnd != null) {
                btnEnd.setOnClickListener(v -> {
                     dialog.dismiss();
                    navigateToHome();
                });
            }
    
            dialog.show();
            
        } catch (Exception e) {
            android.util.Log.e("GuideBreath", "Error in togglePause: " + e.getMessage(), e);
            android.widget.Toast.makeText(this, "Error showing pause: " + e.getMessage(), android.widget.Toast.LENGTH_LONG).show();
        }
    }
    
    private void resumePhase() {
        // Resume from where left off (timeLeftInPhase holds remaining time)
        startPhase(currentPhase);
    }
    
    private void showResetDialog() {
        android.app.Dialog dialog = new android.app.Dialog(this);
        dialog.setContentView(R.layout.dialog_reset_session);
        dialog.getWindow().setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT));

        dialog.findViewById(R.id.btn_dialog_close).setOnClickListener(v -> dialog.dismiss());
        dialog.findViewById(R.id.btn_continue).setOnClickListener(v -> dialog.dismiss());
        
        dialog.findViewById(R.id.btn_reset_confirm).setOnClickListener(v -> {
            dialog.dismiss();
            resetSession();
        });

        dialog.show();
    }
    
    private void resetSession() {
        Toast.makeText(this, "Restarting Training Session...", Toast.LENGTH_SHORT).show();
        // Force navigate back to Checklist (Start Session Activity)
        Intent intent = new Intent(this, StartSessionActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent);
        finish();
    }
    
    private void navigateToHome() {
         Toast.makeText(this, "Session Ended, Returning to Checklist...", Toast.LENGTH_SHORT).show();
        // Go to Preparation Checklist (Start Session Activity)
        Intent intent = new Intent(this, StartSessionActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent);
        finish();
    }

    @Override
    public void onBackPressed() {
        // Intercept back button to pause session instead of exiting directly
        if (!isPaused) {
            togglePause();
        } else {
            // If already paused (dialog shown or logic state), let user decide via dialog buttons
            // However, since dialog is non-cancelable, this might not be reached if dialog has focus
            // If dialog is dismissed but isPaused=true (weird state), show dialog again
             togglePause();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (guideTimer != null) guideTimer.cancel();
        if (sessionTimer != null) sessionTimer.cancel();
    }
}
