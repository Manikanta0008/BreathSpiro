package com.simats.lungsapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;

import androidx.activity.EdgeToEdge;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.simats.lungsapp.data.AppDatabase;
import com.simats.lungsapp.data.TrainingSessionEntity;

import java.util.List;

public class RecentSessionsActivity extends AppCompatActivity {

    private RecyclerView rvSessions;
    private LinearLayout emptyState;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_recent_sessions);

        View mainView = findViewById(R.id.recent_sessions_main);
        if (mainView != null) {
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
        }

        // Views
        ImageView btnBack = findViewById(R.id.btn_back);
        rvSessions = findViewById(R.id.rv_sessions);
        emptyState = findViewById(R.id.empty_state);

        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        if (findViewById(R.id.btn_view_all) != null) {
            findViewById(R.id.btn_view_all).setOnClickListener(v -> {
                Intent intent = new Intent(this, AllHistoryActivity.class);
                startActivity(intent);
            });
        }

        // Load sessions from Room DB
        loadSessions();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadSessions(); // Refresh when coming back
    }
    private void loadSessions() {
        try {
            android.content.SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
            String username = prefs.getString("username", "");
            
            AppDatabase db = AppDatabase.getInstance(this);
            List<TrainingSessionEntity> sessions = db.trainingSessionDao().getRecentSessions(username, 10);

            if (sessions != null && !sessions.isEmpty()) {
                // Show sessions
                rvSessions.setVisibility(View.VISIBLE);
                emptyState.setVisibility(View.GONE);

                rvSessions.setLayoutManager(new LinearLayoutManager(this));
                SessionAdapter adapter = new SessionAdapter(sessions, session -> {
                    // Click on a session → go to session summary
                    Intent intent = new Intent(this, SessionSummaryActivity.class);
                    intent.putExtra("SESSION_ID", session.id);
                    intent.putExtra("CYCLES", session.completedCycles);
                    intent.putExtra("TOTAL_CYCLES", session.totalCycles);
                    intent.putExtra("DURATION", session.sessionDurationSec);
                    intent.putExtra("BREATHS", session.breathCount);
                    intent.putExtra("TIMESTAMP", session.timestamp);
                    startActivity(intent);
                });
                rvSessions.setAdapter(adapter);
            } else {
                // No sessions — show empty state
                rvSessions.setVisibility(View.GONE);
                emptyState.setVisibility(View.VISIBLE);
            }
        } catch (Exception e) {
            android.util.Log.e("RecentSessions", "Error loading sessions: " + e.getMessage());
            rvSessions.setVisibility(View.GONE);
            emptyState.setVisibility(View.VISIBLE);
        }
    }
}
