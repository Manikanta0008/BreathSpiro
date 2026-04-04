package com.simats.lungsapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.simats.lungsapp.data.AppDatabase;
import com.simats.lungsapp.data.TrainingSessionEntity;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MonthlyHistoryActivity extends AppCompatActivity {

    private RecyclerView rvSessions;
    private LinearLayout emptyState;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_monthly_history);

        View mainView = findViewById(R.id.main);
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

        // Get Month/Year intent data passed from AllHistoryActivity
        Intent intent = getIntent();
        String monthYearTitle = intent.getStringExtra("MONTH_YEAR");
        if (monthYearTitle == null) monthYearTitle = "Training History";

        // Set title
        TextView tvTitle = findViewById(R.id.tv_page_title);
        if (tvTitle != null) tvTitle.setText(monthYearTitle);

        ImageView btnBack = findViewById(R.id.btn_back);
        if (btnBack != null) btnBack.setOnClickListener(v -> finish());

        rvSessions = findViewById(R.id.rv_sessions);
        emptyState = findViewById(R.id.empty_state);

        loadSessionsForMonth(monthYearTitle);
    }

    private void loadSessionsForMonth(String monthYearTitle) {
        try {
            android.content.SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
            String username = prefs.getString("username", "");
            
            AppDatabase db = AppDatabase.getInstance(this);
            // Get all sessions for this user and filter by month
            List<TrainingSessionEntity> allSessions = db.trainingSessionDao().getAllSessions(username);
            List<TrainingSessionEntity> filteredSessions = new ArrayList<>();

            SimpleDateFormat sdf = new SimpleDateFormat("MMMM yyyy", Locale.getDefault());
            for (TrainingSessionEntity session : allSessions) {
                String sessionMonth = sdf.format(new Date(session.timestamp));
                if (sessionMonth.equals(monthYearTitle)) {
                    filteredSessions.add(session);
                }
            }

            if (filteredSessions.isEmpty()) {
                rvSessions.setVisibility(View.GONE);
                emptyState.setVisibility(View.VISIBLE);
                return;
            }

            // Bind to existing SessionAdapter (same styling as Recent Sessions)
            rvSessions.setVisibility(View.VISIBLE);
            emptyState.setVisibility(View.GONE);
            rvSessions.setLayoutManager(new LinearLayoutManager(this));
            
            SessionAdapter adapter = new SessionAdapter(filteredSessions, session -> {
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

        } catch (Exception e) {
            android.util.Log.e("MonthlyHistory", "Error filtering sessions: " + e.getMessage());
            rvSessions.setVisibility(View.GONE);
            emptyState.setVisibility(View.VISIBLE);
        }
    }
}
