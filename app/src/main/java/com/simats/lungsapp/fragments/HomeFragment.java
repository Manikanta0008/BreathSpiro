package com.simats.lungsapp.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.LinearLayout;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.simats.lungsapp.R;
import com.simats.lungsapp.data.AppDatabase;
import com.simats.lungsapp.data.TrainingSessionEntity;

import java.util.List;
import java.util.concurrent.Executors;

public class HomeFragment extends Fragment {

    private TextView tvStatSessions, tvStatStreak, tvStatVolume;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);
        
        tvStatSessions = view.findViewById(R.id.tv_stat_sessions);
        tvStatStreak = view.findViewById(R.id.tv_stat_streak);
        tvStatVolume = view.findViewById(R.id.tv_stat_volume);

        setupQuickActions(view);
        updateGreeting(view);
        loadRealStats();
        
        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        if (getView() != null) {
            setupQuickActions(getView());
            updateGreeting(getView());
            loadRealStats();
        }
    }

    private void loadRealStats() {
        if (getContext() == null) return;
        
        Executors.newSingleThreadExecutor().execute(() -> {
            android.content.SharedPreferences prefs = getContext().getSharedPreferences("app_prefs", android.content.Context.MODE_PRIVATE);
            String username = prefs.getString("username", "");
            
            AppDatabase db = AppDatabase.getInstance(getContext());
            List<TrainingSessionEntity> allSessions = db.trainingSessionDao().getAllSessions(username);
            
            int totalSessions = allSessions.size();
            int streak = calculateStreak(allSessions);
            double avgVolume = calculateAvgVolume(allSessions);

            if (getActivity() != null) {
                getActivity().runOnUiThread(() -> {
                    if (tvStatSessions != null) tvStatSessions.setText(String.valueOf(totalSessions));
                    if (tvStatStreak != null) tvStatStreak.setText(streak + " days");
                    if (tvStatVolume != null) tvStatVolume.setText(String.format("%.1fL", avgVolume));
                });
            }
        });
    }

    private int calculateStreak(List<TrainingSessionEntity> sessions) {
        if (sessions == null || sessions.isEmpty()) return 0;
        
        int streak = 0;
        java.util.Calendar cal = java.util.Calendar.getInstance();
        String today = formatDate(cal.getTimeInMillis());
        
        cal.add(java.util.Calendar.DATE, -1);
        String yesterday = formatDate(cal.getTimeInMillis());

        java.util.Set<String> sessionDates = new java.util.HashSet<>();
        for (TrainingSessionEntity s : sessions) {
            sessionDates.add(formatDate(s.timestamp));
        }

        cal = java.util.Calendar.getInstance();
        if (!sessionDates.contains(today) && !sessionDates.contains(yesterday)) return 0;

        while (sessionDates.contains(formatDate(cal.getTimeInMillis()))) {
            streak++;
            cal.add(java.util.Calendar.DATE, -1);
        }
        
        return streak;
    }

    private String formatDate(long timestamp) {
        return new java.text.SimpleDateFormat("yyyyMMdd", java.util.Locale.getDefault()).format(new java.util.Date(timestamp));
    }

    private double calculateAvgVolume(List<TrainingSessionEntity> sessions) {
        if (sessions == null || sessions.isEmpty()) return 0.0;
        
        double totalVolume = 0;
        for (TrainingSessionEntity s : sessions) {
            totalVolume += (s.breathCount * 0.5);
        }
        return totalVolume / sessions.size();
    }

    private void setupQuickActions(View view) {
        // 1. Main Start Button -> Goes to StartSessionActivity (Checklist)
        View btnStart = view.findViewById(R.id.btn_start_training);
        View cardTraining = view.findViewById(R.id.card_training);

        View.OnClickListener startListener = v -> {
              try {
                 android.content.Intent intent = new android.content.Intent(view.getContext(), com.simats.lungsapp.StartSessionActivity.class);
                 startActivity(intent);
             } catch (Exception e) {
                 android.util.Log.e("DEBUG_LUNGS", "Failed to start activity", e);
             }
        };

        if (btnStart != null) btnStart.setOnClickListener(startListener);
        if (cardTraining != null) cardTraining.setOnClickListener(startListener);

        // 2. Setup Quick Actions
        try {
            // Guided Training -> Navigates to Train Fragment where Cycles can be selected
            View actionGuided = view.findViewById(R.id.action_guided);
            if (actionGuided != null) {
                TextView tvGuided = actionGuided.findViewById(R.id.tv_title);
                ImageView ivGuided = actionGuided.findViewById(R.id.iv_icon);
                if (tvGuided != null) tvGuided.setText("Guided Training");
                if (ivGuided != null) {
                    ivGuided.setImageResource(R.drawable.ic_play_white);
                    ivGuided.setColorFilter(getResources().getColor(android.R.color.holo_green_dark));
                    ivGuided.setBackgroundResource(R.drawable.bg_tip_box);
                }
                TextView tvSubtitleGuided = actionGuided.findViewById(R.id.tv_subtitle);
                if (tvSubtitleGuided != null) {
                    tvSubtitleGuided.setText("Set cycles and start training");
                    tvSubtitleGuided.setVisibility(View.VISIBLE);
                }
                actionGuided.setOnClickListener(v -> {
                    if (getActivity() instanceof com.simats.lungsapp.MainActivity) {
                        com.google.android.material.bottomnavigation.BottomNavigationView bottomNav = getActivity().findViewById(R.id.bottom_navigation);
                        if (bottomNav != null) {
                            bottomNav.setSelectedItemId(R.id.nav_train);
                        }
                    }
                });
            }

            // View Progress
            View actionProgress = view.findViewById(R.id.action_progress);
            if (actionProgress != null) {
                TextView tvProgress = actionProgress.findViewById(R.id.tv_title);
                ImageView ivProgress = actionProgress.findViewById(R.id.iv_icon);
                if (tvProgress != null) tvProgress.setText("View Progress");
                if (ivProgress != null) ivProgress.setImageResource(R.drawable.ic_progress);
                actionProgress.setOnClickListener(v -> {
                    if (getActivity() instanceof com.simats.lungsapp.MainActivity) {
                        com.google.android.material.bottomnavigation.BottomNavigationView bottomNav = getActivity().findViewById(R.id.bottom_navigation);
                        if (bottomNav != null) {
                            bottomNav.setSelectedItemId(R.id.nav_progress);
                        }
                    }
                });
            }
            
        } catch (Exception e) {
            android.util.Log.e("DEBUG_LUNGS", "Error setting up quick actions", e);
        }
    }

    private void updateGreeting(View view) {
        TextView tvGreeting = view.findViewById(R.id.tv_greeting);
        if (tvGreeting == null) return;

        int hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY);
        String greeting;

        if (hour >= 5 && hour < 12) {
            greeting = "Good morning";
        } else if (hour >= 12 && hour < 17) {
            greeting = "Good afternoon";
        } else if (hour >= 17 && hour < 21) {
            greeting = "Good evening";
        } else {
            greeting = "Good night";
        }

        tvGreeting.setText(greeting);
    }
}
