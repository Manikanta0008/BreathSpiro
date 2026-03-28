package com.simats.lungsapp;

import android.os.Bundle;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.ScaleAnimation;
import android.widget.ImageView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.activity.EdgeToEdge;

public class GuidedBreathingInfoActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        try {
            EdgeToEdge.enable(this);
            setContentView(R.layout.activity_guided_breathing_info);

            // Initialize Views
            ImageView btnClose = findViewById(R.id.btn_close);
            View btnReturn = findViewById(R.id.btn_return);
            View circleCenter = findViewById(R.id.circle_center);
            View rippleMiddle = findViewById(R.id.ripple_middle);
            View rippleOuter = findViewById(R.id.ripple_outer);

            // Close button (X) functionality
            if (btnClose != null) {
                btnClose.setOnClickListener(v -> finish());
            }

            // Return button functionality
            if (btnReturn != null) {
                btnReturn.setOnClickListener(v -> finish());
            }

            // Simple pulse animation for the visualizer
            setupAnimations(circleCenter, rippleMiddle, rippleOuter);
            
        } catch (Exception e) {
             e.printStackTrace();
             finish();
        }
    }

    private void setupAnimations(View circle, View middle, View outer) {
        ScaleAnimation pulse = new ScaleAnimation(0.95f, 1.05f, 0.95f, 1.05f, 
                Animation.RELATIVE_TO_SELF, 0.5f, Animation.RELATIVE_TO_SELF, 0.5f);
        pulse.setDuration(3000);
        pulse.setRepeatCount(Animation.INFINITE);
        pulse.setRepeatMode(Animation.REVERSE);
        
        if (circle != null) circle.startAnimation(pulse);
        
        if (middle != null) {
            ScaleAnimation pulseMiddle = new ScaleAnimation(0.9f, 1.1f, 0.9f, 1.1f, 
                    Animation.RELATIVE_TO_SELF, 0.5f, Animation.RELATIVE_TO_SELF, 0.5f);
            pulseMiddle.setDuration(3000);
            pulseMiddle.setRepeatCount(Animation.INFINITE);
            pulseMiddle.setRepeatMode(Animation.REVERSE);
            middle.startAnimation(pulseMiddle);
        }
    }
}
