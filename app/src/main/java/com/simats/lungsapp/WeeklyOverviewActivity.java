package com.simats.lungsapp;

import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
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

import com.simats.lungsapp.data.AppDatabase;
import com.simats.lungsapp.data.TrainingSessionEntity;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class WeeklyOverviewActivity extends AppCompatActivity {

    private TextView tvDateRange, tvActiveDays, tvGoalCompletion;
    private LinearLayout containerDaily;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_weekly_overview);

        View mainView = findViewById(R.id.weekly_overview_main);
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

        if (getSupportActionBar() != null) getSupportActionBar().hide();

        ImageView btnBack = findViewById(R.id.btn_back);
        if (btnBack != null) btnBack.setOnClickListener(v -> finish());

        tvDateRange = findViewById(R.id.tv_date_range);
        tvActiveDays = findViewById(R.id.tv_active_days);
        tvGoalCompletion = findViewById(R.id.tv_goal_completion);
        containerDaily = findViewById(R.id.container_daily_breakdown);

        loadWeeklyStats();
    }

    private void loadWeeklyStats() {
        try {
            android.content.SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
            String username = prefs.getString("username", "");
            
            AppDatabase db = AppDatabase.getInstance(this);
            List<TrainingSessionEntity> allSessions = db.trainingSessionDao().getAllSessions(username);

            // Calculate past 7 days
            Calendar cal = Calendar.getInstance();
            cal.set(Calendar.HOUR_OF_DAY, 23);
            cal.set(Calendar.MINUTE, 59);
            cal.set(Calendar.SECOND, 59);
            long endMs = cal.getTimeInMillis();

            cal.add(Calendar.DAY_OF_YEAR, -6);
            cal.set(Calendar.HOUR_OF_DAY, 0);
            cal.set(Calendar.MINUTE, 0);
            cal.set(Calendar.SECOND, 0);
            long startMs = cal.getTimeInMillis();

            SimpleDateFormat sdfRange = new SimpleDateFormat("MMM d", Locale.getDefault());
            if (tvDateRange != null) {
                tvDateRange.setText(sdfRange.format(new Date(startMs)) + " - " + sdfRange.format(new Date(endMs)));
            }

            // Map each of the 7 days to stats
            Map<String, DailyStat> weeklyData = new LinkedHashMap<>();
            SimpleDateFormat sdfDay = new SimpleDateFormat("EEEE", Locale.getDefault());

            // Initialize all 7 days with zero so the layout shows them
            Calendar tempCal = Calendar.getInstance();
            tempCal.setTimeInMillis(startMs);
            for (int i = 0; i < 7; i++) {
                String dayName = sdfDay.format(tempCal.getTime());
                weeklyData.put(dayName, new DailyStat(dayName));
                tempCal.add(Calendar.DAY_OF_YEAR, 1);
            }

            int activeDaysCount = 0;
            int totalScore = 0;
            int sessionCount = 0;

            for (TrainingSessionEntity session : allSessions) {
                if (session.timestamp >= startMs && session.timestamp <= endMs) {
                    String dayName = sdfDay.format(new Date(session.timestamp));
                    DailyStat stat = weeklyData.get(dayName);
                    if (stat != null) {
                        stat.durationSec += session.sessionDurationSec;
                        int score = (int) (((float)session.completedCycles / session.totalCycles) * 100);
                        stat.scoreSum += score;
                        stat.sessionCount++;
                    }
                }
            }

            // Render stats
            containerDaily.removeAllViews();
            for (DailyStat stat : weeklyData.values()) {
                if (stat.sessionCount > 0) {
                    activeDaysCount++;
                    totalScore += (stat.scoreSum / stat.sessionCount);
                    sessionCount++;
                }

                // Add Row
                LinearLayout row = new LinearLayout(this);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setBackgroundResource(R.drawable.bg_daily_item);
                row.setPadding(40, 40, 40, 40);
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                params.setMargins(0, 0, 0, 20);
                row.setLayoutParams(params);
                row.setGravity(Gravity.CENTER_VERTICAL);

                // Day Name
                TextView tvDay = new TextView(this);
                tvDay.setText(stat.dayName);
                tvDay.setTextColor(Color.parseColor("#E0E0E0"));
                tvDay.setTextSize(16);
                LinearLayout.LayoutParams dayParams = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
                tvDay.setLayoutParams(dayParams);

                // Duration
                TextView tvDur = new TextView(this);
                int min = stat.durationSec / 60;
                tvDur.setText(stat.sessionCount > 0 ? min + "m" : "-");
                tvDur.setTextColor(Color.parseColor("#9E9E9E"));
                tvDur.setTextSize(14);
                LinearLayout.LayoutParams durParams = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                durParams.setMargins(0, 0, 40, 0);
                tvDur.setLayoutParams(durParams);

                // Score
                TextView tvScore = new TextView(this);
                int avgScore = stat.sessionCount > 0 ? (stat.scoreSum / stat.sessionCount) : 0;
                tvScore.setText(stat.sessionCount > 0 ? String.valueOf(avgScore) : "-");
                tvScore.setTextColor(stat.sessionCount > 0 ? Color.parseColor("#4CAF50") : Color.parseColor("#9E9E9E"));
                tvScore.setTextSize(16);
                tvScore.setTypeface(null, android.graphics.Typeface.BOLD);

                row.addView(tvDay);
                row.addView(tvDur);
                row.addView(tvScore);

                containerDaily.addView(row);
            }

            if (tvActiveDays != null) tvActiveDays.setText(String.valueOf(activeDaysCount));
            if (tvGoalCompletion != null) {
                int overallAvg = sessionCount > 0 ? (totalScore / sessionCount) : 0;
                tvGoalCompletion.setText(overallAvg + "%");
            }

        } catch (Exception e) {
            android.util.Log.e("WeeklyOverview", "Error loading weekly stats: " + e.getMessage());
        }
    }

    private static class DailyStat {
        String dayName;
        int durationSec = 0;
        int scoreSum = 0;
        int sessionCount = 0;

        DailyStat(String dayName) {
            this.dayName = dayName;
        }
    }
}
