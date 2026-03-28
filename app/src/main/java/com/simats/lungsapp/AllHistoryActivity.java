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

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class AllHistoryActivity extends AppCompatActivity {

    private RecyclerView rvMonths;
    private LinearLayout emptyState;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_all_history);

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

        ImageView btnBack = findViewById(R.id.btn_back);
        if (btnBack != null) btnBack.setOnClickListener(v -> finish());

        rvMonths = findViewById(R.id.rv_months);
        emptyState = findViewById(R.id.empty_state);

        loadMonths();
    }

    private void loadMonths() {
        try {
            AppDatabase db = AppDatabase.getInstance(this);
            // Get all sessions ordered by timestamp descending
            List<TrainingSessionEntity> allSessions = db.trainingSessionDao().getAllSessions();

            if (allSessions == null || allSessions.isEmpty()) {
                rvMonths.setVisibility(View.GONE);
                emptyState.setVisibility(View.VISIBLE);
                return;
            }

            // Group by Month-Year (e.g., "October 2023")
            SimpleDateFormat sdf = new SimpleDateFormat("MMMM yyyy", Locale.getDefault());
            Map<String, MonthData> grouped = new LinkedHashMap<>();

            for (TrainingSessionEntity session : allSessions) {
                String monthYear = sdf.format(new Date(session.timestamp));
                if (!grouped.containsKey(monthYear)) {
                    MonthData md = new MonthData();
                    md.monthYearStr = monthYear;
                    md.sortTimestamp = getMonthStartTimestamp(session.timestamp); // Sort by month start
                    grouped.put(monthYear, md);
                }
                MonthData md = grouped.get(monthYear);
                md.sessionCount++;
                int score = (int) (((float)session.completedCycles / session.totalCycles) * 100);
                md.totalScore += score;
            }

            List<MonthAdapter.MonthItem> items = new ArrayList<>();
            for (MonthData md : grouped.values()) {
                int avgScore = md.totalScore / md.sessionCount;
                items.add(new MonthAdapter.MonthItem(md.monthYearStr, md.sessionCount, avgScore, md.sortTimestamp));
            }

            // Bind to RecyclerView
            rvMonths.setVisibility(View.VISIBLE);
            emptyState.setVisibility(View.GONE);
            rvMonths.setLayoutManager(new LinearLayoutManager(this));
            MonthAdapter adapter = new MonthAdapter(items, monthItem -> {
                // Navigate to MonthlyHistoryActivity passing the month string and sort timestamp
                Intent intent = new Intent(AllHistoryActivity.this, MonthlyHistoryActivity.class);
                intent.putExtra("MONTH_YEAR", monthItem.monthYearStr);
                intent.putExtra("MONTH_TIMESTAMP", monthItem.sortTimestamp);
                startActivity(intent);
            });
            rvMonths.setAdapter(adapter);

        } catch (Exception e) {
            android.util.Log.e("AllHistory", "Error grouping sessions: " + e.getMessage());
            rvMonths.setVisibility(View.GONE);
            emptyState.setVisibility(View.VISIBLE);
        }
    }

    private long getMonthStartTimestamp(long timestamp) {
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(timestamp);
        cal.set(Calendar.DAY_OF_MONTH, 1);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        return cal.getTimeInMillis();
    }

    // Helper class for grouping
    private static class MonthData {
        String monthYearStr;
        int sessionCount = 0;
        int totalScore = 0;
        long sortTimestamp;
    }
}
