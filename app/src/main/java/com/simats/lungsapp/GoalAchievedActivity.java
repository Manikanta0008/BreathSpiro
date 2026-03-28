package com.simats.lungsapp;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class GoalAchievedActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_goal_achieved);

        // Get intents from Session Activity
        int cycles = getIntent().getIntExtra("CYCLES", 0);
        int durationSec = getIntent().getIntExtra("DURATION", 0);
        
        // Approximate Volume (Total cycles * ~0.5L for visually appealing stats unless strict hardware is added)
        float estVolume = cycles * 0.5f;
        int durationMin = durationSec / 60;
        int remainingSec = durationSec % 60;

        // Assign to UI
        TextView tvCycles = findViewById(R.id.tv_stat_cycles);
        TextView tvVolume = findViewById(R.id.tv_stat_volume);
        TextView tvTime = findViewById(R.id.tv_stat_time);

        if (tvCycles != null) tvCycles.setText(String.valueOf(cycles));
        if (tvVolume != null) tvVolume.setText(String.format(java.util.Locale.getDefault(), "%.1fL", estVolume));
        if (tvTime != null) {
            if (durationMin > 0) {
                tvTime.setText(durationMin + "m");
            } else {
                tvTime.setText(remainingSec + "s");
            }
        }

        if (findViewById(R.id.btn_home) != null) {
            findViewById(R.id.btn_home).setOnClickListener(v -> {
                android.content.Intent intent = new android.content.Intent(this, MainActivity.class);
                intent.setFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK | android.content.Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
            });
        }

        if (findViewById(R.id.btn_share) != null) {
            findViewById(R.id.btn_share).setOnClickListener(v -> {
                String shareText = "I've just achieved my daily breathing training goal!\n\n" +
                                 "Stats:\n" +
                                 "• Cycles: " + cycles + "\n" +
                                 "• Volume: " + String.format(java.util.Locale.getDefault(), "%.1fL", estVolume) + "\n" +
                                 "• Time: " + (durationMin > 0 ? durationMin + "m" : remainingSec + "s") + "\n\n" +
                                 "Join me in improving respiratory health with LungsApp!";
                
                android.content.Intent shareIntent = new android.content.Intent(android.content.Intent.ACTION_SEND);
                shareIntent.setType("text/plain");
                shareIntent.putExtra(android.content.Intent.EXTRA_SUBJECT, "My Breathing Training Achievement");
                shareIntent.putExtra(android.content.Intent.EXTRA_TEXT, shareText);
                startActivity(android.content.Intent.createChooser(shareIntent, "Share Achievement via"));
            });
        }
    }
}
