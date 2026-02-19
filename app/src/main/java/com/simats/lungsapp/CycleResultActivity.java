package com.simats.lungsapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class CycleResultActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cycle_result);

        Button btnNext = findViewById(R.id.btn_continue_cycle);
        
        if (btnNext != null) {
            btnNext.setOnClickListener(v -> {
                setResult(RESULT_OK);
                finish();
            });
        }
        
        View btnEnd = findViewById(R.id.btn_end_session);
        if (btnEnd != null) {
            btnEnd.setOnClickListener(v -> {
                // Navigate to Training History (Recent Sessions) on end session
                Intent intent = new Intent(this, RecentSessionsActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
                finish();
            });
        }
        
        View btnBack = findViewById(R.id.btn_back);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> {
                finish();
            });
        }
    }
}
