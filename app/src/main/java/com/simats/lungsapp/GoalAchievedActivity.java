package com.simats.lungsapp;

import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class GoalAchievedActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_goal_achieved);

        if (findViewById(R.id.btn_home) != null) {
            findViewById(R.id.btn_home).setOnClickListener(v -> {
                android.content.Intent intent = new android.content.Intent(this, MainActivity.class);
                intent.setFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK | android.content.Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
            });
        }

        if (findViewById(R.id.btn_share) != null) {
            findViewById(R.id.btn_share).setOnClickListener(v -> {
                Toast.makeText(this, "Sharing functionality coming soon!", Toast.LENGTH_SHORT).show();
            });
        }
    }
}
