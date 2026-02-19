package com.simats.lungsapp.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.simats.lungsapp.R;
import com.simats.lungsapp.TrendAnalysisActivity;
import com.simats.lungsapp.WeeklyOverviewActivity;

public class ProgressFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_progress, container, false);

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

        return view;
    }
}
