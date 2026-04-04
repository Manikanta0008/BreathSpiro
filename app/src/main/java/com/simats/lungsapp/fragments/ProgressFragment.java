package com.simats.lungsapp.fragments;

import android.content.Intent;
import com.simats.lungsapp.ExportReportActivity;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.simats.lungsapp.R;
import com.simats.lungsapp.TrainingSettingsActivity;
import com.simats.lungsapp.TrendAnalysisActivity;
import com.simats.lungsapp.WeeklyOverviewActivity;
import com.simats.lungsapp.data.AppDatabase;
import com.simats.lungsapp.data.TrainingSessionEntity;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ProgressFragment extends Fragment {

    private TextView tvDateRange, tvDurationVal, tvVolumeVal, tvCyclesVal;
    private ProgressBar pbDuration, pbVolume, pbCycles;
    private View[] bars = new View[7];
    private View[] spaces = new View[7];

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_progress, container, false);

        // Find Dynamic Views
        tvDateRange = view.findViewById(R.id.tv_date_range);
        tvDurationVal = view.findViewById(R.id.tv_session_duration_val);
        tvVolumeVal = view.findViewById(R.id.tv_volume_target_val);
        tvCyclesVal = view.findViewById(R.id.tv_cycles_val);
        
        pbDuration = view.findViewById(R.id.pb_session_duration);
        pbVolume = view.findViewById(R.id.pb_volume_target);
        pbCycles = view.findViewById(R.id.pb_cycles);

        // Chart Views
        bars[0] = view.findViewById(R.id.bar_mon);
        bars[1] = view.findViewById(R.id.bar_tue);
        bars[2] = view.findViewById(R.id.bar_wed);
        bars[3] = view.findViewById(R.id.bar_thu);
        bars[4] = view.findViewById(R.id.bar_fri);
        bars[5] = view.findViewById(R.id.bar_sat);
        bars[6] = view.findViewById(R.id.bar_sun);

        spaces[0] = view.findViewById(R.id.space_mon);
        spaces[1] = view.findViewById(R.id.space_tue);
        spaces[2] = view.findViewById(R.id.space_wed);
        spaces[3] = view.findViewById(R.id.space_thu);
        spaces[4] = view.findViewById(R.id.space_fri);
        spaces[5] = view.findViewById(R.id.space_sat);
        spaces[6] = view.findViewById(R.id.space_sun);

        // Navigation Buttons
        View btnWeekly = view.findViewById(R.id.btn_weekly_overview);
        View btnTrend = view.findViewById(R.id.btn_trend_analysis);

        if (btnWeekly != null) {
            btnWeekly.setOnClickListener(v -> {
                Intent intent = new Intent(getActivity(), WeeklyOverviewActivity.class);
                startActivity(intent);
            });
        }

        if (btnTrend != null) {
            btnTrend.setOnClickListener(v -> {
                Intent intent = new Intent(getActivity(), TrendAnalysisActivity.class);
                startActivity(intent);
            });
        }

        View btnExportPdf = view.findViewById(R.id.btn_export_pdf);
        if (btnExportPdf != null) {
            btnExportPdf.setOnClickListener(v -> {
                Intent intent = new Intent(getActivity(), ExportReportActivity.class);
                startActivity(intent);
            });
        }

        View btnBack = view.findViewById(R.id.btn_back_progress);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> {
                if (getActivity() != null) {
                    com.google.android.material.bottomnavigation.BottomNavigationView bottomNav = getActivity().findViewById(R.id.bottom_navigation);
                    if (bottomNav != null) {
                        bottomNav.setSelectedItemId(R.id.nav_home);
                    }
                }
            });
        }

        loadProgressData(view);

        return view;
    }

    private void loadProgressData(View view) {
        if (getContext() == null || view == null) return;
        
        try {
            android.content.SharedPreferences prefs = getContext().getSharedPreferences("app_prefs", android.content.Context.MODE_PRIVATE);
            String username = prefs.getString("username", "");

            AppDatabase db = AppDatabase.getInstance(getContext());
            List<TrainingSessionEntity> allSessions = db.trainingSessionDao().getAllSessions(username);

            // 1. Calculate Date Range (Sliding Last 7 Days)
            Calendar endCal = Calendar.getInstance();
            endCal.set(Calendar.HOUR_OF_DAY, 23);
            endCal.set(Calendar.MINUTE, 59);
            endCal.set(Calendar.SECOND, 59);
            long weekEndMs = endCal.getTimeInMillis();

            Calendar startCal = (Calendar) endCal.clone();
            startCal.add(Calendar.DAY_OF_YEAR, -6);
            startCal.set(Calendar.HOUR_OF_DAY, 0);
            startCal.set(Calendar.MINUTE, 0);
            startCal.set(Calendar.SECOND, 0);
            long weekStartMs = startCal.getTimeInMillis();

            SimpleDateFormat sdfRange = new SimpleDateFormat("MMM d", Locale.getDefault());
            if (tvDateRange != null) {
                tvDateRange.setText(sdfRange.format(new Date(weekStartMs)) + " - " + sdfRange.format(new Date(weekEndMs)));
            }

            // Update Day Labels dynamically based on sliding window
            String[] dayNames = {"Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"};
            TextView[] labelViews = {
                view.findViewById(R.id.label_day_1),
                view.findViewById(R.id.label_day_2),
                view.findViewById(R.id.label_day_3),
                view.findViewById(R.id.label_day_4),
                view.findViewById(R.id.label_day_5),
                view.findViewById(R.id.label_day_6),
                view.findViewById(R.id.label_day_7)
            };

            // 1.5 Calculate Chart Data
            int[] dailyCycles = new int[7];
            for (int i = 0; i < 7; i++) {
                Calendar dayTarget = (Calendar) startCal.clone();
                dayTarget.add(Calendar.DAY_OF_YEAR, i);
                long dayStart = dayTarget.getTimeInMillis();
                dayTarget.set(Calendar.HOUR_OF_DAY, 23);
                dayTarget.set(Calendar.MINUTE, 59);
                long dayEnd = dayTarget.getTimeInMillis();

                // Update Label
                if (labelViews[i] != null) {
                    labelViews[i].setText(dayNames[dayTarget.get(Calendar.DAY_OF_WEEK) - 1]);
                }

                for (TrainingSessionEntity session : allSessions) {
                    if (session.timestamp >= dayStart && session.timestamp <= dayEnd) {
                        dailyCycles[i] += session.completedCycles;
                    }
                }
            }

            float maxCycles = 1f; // Prevent div by zero
            for (int cycles : dailyCycles) {
                if (cycles > maxCycles) maxCycles = cycles;
            }

            for (int i = 0; i < 7; i++) {
                if (bars[i] != null && spaces[i] != null) {
                    float prop = dailyCycles[i] / maxCycles;
                    if (dailyCycles[i] > 0 && prop < 0.1f) prop = 0.1f; // Display tiny visible bar if data exists

                    android.widget.LinearLayout.LayoutParams barParams = (android.widget.LinearLayout.LayoutParams) bars[i].getLayoutParams();
                    barParams.weight = prop;
                    bars[i].setLayoutParams(barParams);
                    
                    android.widget.LinearLayout.LayoutParams spaceParams = (android.widget.LinearLayout.LayoutParams) spaces[i].getLayoutParams();
                    spaceParams.weight = 1f - prop;
                    spaces[i].setLayoutParams(spaceParams);
                }
            }
            
            // 2. Calculate Today's Goals
            Calendar todayCal = Calendar.getInstance();
            todayCal.set(Calendar.HOUR_OF_DAY, 0);
            todayCal.set(Calendar.MINUTE, 0);
            todayCal.set(Calendar.SECOND, 0);
            long todayStart = todayCal.getTimeInMillis();
            
            todayCal.set(Calendar.HOUR_OF_DAY, 23);
            todayCal.set(Calendar.MINUTE, 59);
            todayCal.set(Calendar.SECOND, 59);
            long todayEnd = todayCal.getTimeInMillis();

            int todayDurationSec = 0;
            int todayCycles = 0;
            
            for (TrainingSessionEntity session : allSessions) {
                if (session.timestamp >= todayStart && session.timestamp <= todayEnd) {
                    todayDurationSec += session.sessionDurationSec;
                    todayCycles += session.completedCycles;
                }
            }

            // Pull real goals from Training Settings (Assume goal is 1 completed session per day)
            android.content.SharedPreferences trainPrefs = getContext().getSharedPreferences(
                    com.simats.lungsapp.TrainingSettingsActivity.PREFS_NAME, android.content.Context.MODE_PRIVATE);
            
            int goalCycles = trainPrefs.getInt(com.simats.lungsapp.TrainingSettingsActivity.KEY_BREATHS,
                    com.simats.lungsapp.TrainingSettingsActivity.DEFAULT_BREATHS);
            int resistance = trainPrefs.getInt(com.simats.lungsapp.TrainingSettingsActivity.KEY_RESISTANCE,
                    com.simats.lungsapp.TrainingSettingsActivity.DEFAULT_RESISTANCE);
            int targetVolumeMl = trainPrefs.getInt(com.simats.lungsapp.TrainingSettingsActivity.KEY_TARGET_VOLUME,
                    com.simats.lungsapp.TrainingSettingsActivity.DEFAULT_VOLUME);

            int inhaleSec = trainPrefs.getInt("inhale_sec", TrainingSettingsActivity.DEFAULT_INHALE);
            int holdSec = trainPrefs.getInt("hold_sec", TrainingSettingsActivity.DEFAULT_HOLD);
            int exhaleSec = trainPrefs.getInt("exhale_sec", TrainingSettingsActivity.DEFAULT_EXHALE);
            int totalCycles = trainPrefs.getInt(TrainingSettingsActivity.KEY_BREATHS, TrainingSettingsActivity.DEFAULT_BREATHS);
            
            // Recalculate secPerCycle based on retrieved inhale/hold/exhale
            int secPerCycle = inhaleSec + holdSec + exhaleSec + 3 + 5; // 3s for transition, 5s for rest between cycles
            
            int goalDurationMin = Math.max(1, Math.round((float) (secPerCycle * totalCycles) / 60f));
            float goalVolumeL = targetVolumeMl / 1000f;

            int actualDurationMin = todayDurationSec / 60;
            float actualVolumeL = todayCycles * (goalVolumeL / totalCycles); // rough proxy 

            // Update UI
            if (tvDurationVal != null) tvDurationVal.setText(actualDurationMin + " / " + goalDurationMin + " min");
            if (pbDuration != null) pbDuration.setProgress(Math.min(100, (int)((float)actualDurationMin / goalDurationMin * 100)));

            if (tvVolumeVal != null) tvVolumeVal.setText(String.format(Locale.getDefault(), "%.1f / %.1f L", actualVolumeL, goalVolumeL));
            if (pbVolume != null) pbVolume.setProgress(Math.min(100, (int)((actualVolumeL / goalVolumeL) * 100)));

            if (tvCyclesVal != null) tvCyclesVal.setText(todayCycles + " / " + goalCycles);
            if (pbCycles != null) pbCycles.setProgress(Math.min(100, (int)((float)todayCycles / goalCycles * 100)));

        } catch (Exception e) {
            android.util.Log.e("ProgressFragment", "Error loading stats: " + e.getMessage());
        }
    }
}
