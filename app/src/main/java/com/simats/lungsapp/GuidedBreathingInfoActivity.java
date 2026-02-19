package com.simats.lungsapp;

import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.ScaleAnimation;
import android.widget.TextView;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class GuidedBreathingInfoActivity extends AppCompatActivity {

    private TextView tvCycleHeader, tvMainStatus, tvTimerBig, tvInstructionMain, tvInstructionSub, tvStatusLegend;
    private View rootLayout, circleCenter, rippleMiddle, rippleOuter, statusDot;
    private View dotPager1, dotPager2, dotPager3;
    
    private CountDownTimer phaseTimer;
    private int currentCycle = 1;
    private int totalCycles = 10;
    
    // Phase Management
    private int currentPhase = 0; 
    private static final int PHASE_INHALE = 0;
    private static final int PHASE_HOLD = 1;
    private static final int PHASE_EXHALE = 2;

    private boolean isPaused = false;
    private long timeLeftInPhase = 0;
    private int phaseDuration = 0;
    
    // Session Time Tracking
    private int sessionSeconds = 0;
    private CountDownTimer sessionTimer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        try {
            setContentView(R.layout.activity_guided_breathing_info);
            
            initViews();
            setupAnimations();
            startSessionTimer();
            startPhase(PHASE_INHALE);
            
        } catch (Exception e) {
             e.printStackTrace();
             finish();
        }
    }
    
    private void startSessionTimer() {
        if (sessionTimer != null) sessionTimer.cancel();
        // Run essentially forever (1 hour) for tracking
        sessionTimer = new CountDownTimer(3600000, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                if (!isPaused) {
                    sessionSeconds++;
                }
            }
            @Override
            public void onFinish() { }
        }.start();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 100 && resultCode == RESULT_OK) {
             // Continue to next cycle after result shown, or finish if all done
             if (currentCycle < totalCycles) {
                 currentCycle++;
                 timeLeftInPhase = 0; // Reset time for next cycle
                 startPhase(PHASE_INHALE);
             } else {
                 finish();
             }
        }
    }

    private void initViews() {
        rootLayout = findViewById(R.id.root_layout);
        tvCycleHeader = findViewById(R.id.tv_cycle_header);
        tvMainStatus = findViewById(R.id.tv_main_status);
        tvTimerBig = findViewById(R.id.tv_timer_big);
        tvInstructionMain = findViewById(R.id.tv_instruction_main);
        tvInstructionSub = findViewById(R.id.tv_instruction_sub);
        tvStatusLegend = findViewById(R.id.tv_status_legend);
        
        statusDot = findViewById(R.id.status_dot);
        circleCenter = findViewById(R.id.circle_center);
        rippleMiddle = findViewById(R.id.ripple_middle);
        rippleOuter = findViewById(R.id.ripple_outer);
        
        dotPager1 = findViewById(R.id.dot_pager_1);
        dotPager2 = findViewById(R.id.dot_pager_2);
        dotPager3 = findViewById(R.id.dot_pager_3);

        View btnClose = findViewById(R.id.btn_close);
        View btnPause = findViewById(R.id.btn_pause);
        TextView btnSkip = findViewById(R.id.btn_skip_phase); // Cast to TextView/Button

        if (btnClose != null) btnClose.setOnClickListener(v -> finish());
        
        if (btnSkip != null) btnSkip.setOnClickListener(v -> {
            if (currentPhase == PHASE_EXHALE) {
               showResults();
            } else {
               timeLeftInPhase = 0; // Reset
               advancePhase(); 
            }
        });
        
        if (btnPause != null) {
            btnPause.setOnClickListener(v -> togglePause());
        }
    }

    private void togglePause() {
        try {
            isPaused = true;
            if (phaseTimer != null) phaseTimer.cancel();
            // Don't need to cancel sessionTimer explicitly as isPaused flag stops increment
            
            android.app.Dialog dialog = new android.app.Dialog(this, android.R.style.Theme_Black_NoTitleBar_Fullscreen);
            dialog.setContentView(R.layout.dialog_session_paused);
            dialog.setCancelable(false);

            TextView tvCycles = dialog.findViewById(R.id.tv_dialog_cycles);
            TextView tvTime = dialog.findViewById(R.id.tv_dialog_time);
            
            if (tvCycles != null) tvCycles.setText(String.valueOf(currentCycle));
            
            // Format Session Seconds into MM:SS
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
                    resetSession();
                });
            }

            View btnEnd = dialog.findViewById(R.id.btn_end_session);
            if (btnEnd != null) {
                btnEnd.setOnClickListener(v -> {
                     dialog.dismiss();
                     finish();
                });
            }

            dialog.show();
            
        } catch (Exception e) {
            Toast.makeText(this, "Error pausing: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            e.printStackTrace();
        }
    }

    private void resumePhase() {
        startPhase(currentPhase);
    }
    
    private void resetSession() {
        currentCycle = 1;
        timeLeftInPhase = 0;
        startPhase(PHASE_INHALE);
    }

    private void setupAnimations() {
        ScaleAnimation pulse = new ScaleAnimation(0.9f, 1.1f, 0.9f, 1.1f, 
                Animation.RELATIVE_TO_SELF, 0.5f, Animation.RELATIVE_TO_SELF, 0.5f);
        pulse.setDuration(2000);
        pulse.setRepeatCount(Animation.INFINITE);
        pulse.setRepeatMode(Animation.REVERSE);
        
        if (circleCenter != null) circleCenter.startAnimation(pulse);
        if (rippleMiddle != null) rippleMiddle.startAnimation(pulse);
    }

    private void startPhase(int phase) {
        if (isPaused) return;

        currentPhase = phase;
        if (phaseTimer != null) phaseTimer.cancel();
        
        tvCycleHeader.setText("Cycle " + currentCycle + " of " + totalCycles);
        updatePagerDots(phase);
        
        int duration = 4;
        String skipText = "Skip to Next Phase";
        
        // Determine duration based on phase type (only if fresh start)
        // If resuming, use saved duration/time
        if (timeLeftInPhase <= 0) {
            switch (phase) {
                case PHASE_INHALE:
                    duration = 4;
                    applyTheme(0);
                    updateUI("Breathe In", "Breathe in slowly through your nose", "Fill your lungs completely", "Expanding");
                    break;
                case PHASE_HOLD:
                    duration = 3;
                    applyTheme(1);
                    updateUI("Hold", "Hold your breath gently", "Keep your chest expanded", "Holding");
                    break;
                case PHASE_EXHALE:
                    duration = 5;
                    applyTheme(2);
                    updateUI("Breathe Out", "Exhale slowly through pursed lips", "Empty your lungs completely", "Releasing");
                    skipText = "Skip to Results";
                    break;
            }
            phaseDuration = duration;
            timeLeftInPhase = duration * 1000L;
        } else {
             // Resuming: Keep UI but use time left
             // Need to call applyTheme to restore visuals? Likely yes if view reused.
             // But simpler: just run timer.
        }
        
        TextView btnSkip = findViewById(R.id.btn_skip_phase);
        if (btnSkip != null) btnSkip.setText(skipText);
        
        // Timer Logic
        phaseTimer = new CountDownTimer(timeLeftInPhase, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                if (isPaused) {
                    timeLeftInPhase = millisUntilFinished;
                    cancel();
                    return;
                }
                timeLeftInPhase = millisUntilFinished;
                Long sec = (millisUntilFinished / 1000) + 1;
                if (tvTimerBig != null) tvTimerBig.setText(sec + "s");
            }

            @Override
            public void onFinish() {
                if (isPaused) return;
                timeLeftInPhase = 0;
                advancePhase();
            }
        }.start();
    }
    
    private void advancePhase() {
        if (currentPhase == PHASE_INHALE) {
            startPhase(PHASE_HOLD);
        } else if (currentPhase == PHASE_HOLD) {
            startPhase(PHASE_EXHALE);
        } else {
            // End of Cycle
            showResults();
        }
    }
    
    private void showResults() {
        if (phaseTimer != null) phaseTimer.cancel();
        Intent intent = new Intent(this, CycleResultActivity.class);
        startActivityForResult(intent, 100);
    }
    
    private void updateUI(String main, String instruction, String sub, String status) {
        tvMainStatus.setText(main);
        tvInstructionMain.setText(instruction);
        tvInstructionSub.setText(sub);
        tvStatusLegend.setText(status);
    }
    
    private void updatePagerDots(int phase) {
        dotPager1.setBackgroundResource(R.drawable.dot_pager_inactive);
        dotPager2.setBackgroundResource(R.drawable.dot_pager_inactive);
        dotPager3.setBackgroundResource(R.drawable.dot_pager_inactive);
        
        if (phase == 0) dotPager1.setBackgroundResource(R.drawable.dot_pager_active);
        else if (phase == 1) dotPager2.setBackgroundResource(R.drawable.dot_pager_active);
        else dotPager3.setBackgroundResource(R.drawable.dot_pager_active);
    }

    private void applyTheme(int type) {
        int bgColor = 0xFFE3F2FD; // Blue (Inhale)
        int circleDrawable = R.drawable.bg_circle_blue_solid;
        int statusDotRes = R.drawable.dot_status_blue;
        
        if (type == 1) { // Green (Hold)
            bgColor = 0xFFE8F5E9; 
            circleDrawable = R.drawable.bg_circle_green_solid;
            statusDotRes = R.drawable.dot_status_green;
        } else if (type == 2) { // Orange (Exhale)
            bgColor = 0xFFFFF3E0;
            circleDrawable = R.drawable.bg_circle_orange_solid;
            statusDotRes = R.drawable.dot_status_orange;
        }
        
        if (rootLayout != null) rootLayout.setBackgroundColor(bgColor);
        if (circleCenter != null) circleCenter.setBackgroundResource(circleDrawable);
        if (statusDot != null) statusDot.setBackgroundResource(statusDotRes);
    }
    
    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (phaseTimer != null) phaseTimer.cancel();
    }
}
