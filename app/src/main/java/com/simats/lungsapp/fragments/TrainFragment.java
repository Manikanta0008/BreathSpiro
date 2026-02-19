package com.simats.lungsapp.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Button;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.simats.lungsapp.R;
import com.simats.lungsapp.StartSessionActivity;

public class TrainFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_train, container, false);

        // Init Views
        View btnStartSession = view.findViewById(R.id.btn_start_session);
        View btnCustomize = view.findViewById(R.id.btn_customize);

        // Start Session Logic -> Goes Directly to Cycles (InfoActivity)
        btnStartSession.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), com.simats.lungsapp.GuidedBreathingInfoActivity.class);
            startActivity(intent);
        });

        // Back Button Logic
        View btnBack = view.findViewById(R.id.btn_back);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> {
                // Navigate back to HomeFragment via BottomNav or FragmentManager
                if (getActivity() instanceof com.simats.lungsapp.MainActivity) {
                    com.google.android.material.bottomnavigation.BottomNavigationView bottomNav = getActivity().findViewById(R.id.bottom_navigation);
                    if (bottomNav != null) {
                        bottomNav.setSelectedItemId(R.id.nav_home);
                    }
                }
            });
        }

        if (btnCustomize != null) {
            btnCustomize.setOnClickListener(v -> {
                Intent intent = new Intent(getActivity(), com.simats.lungsapp.TrainingSettingsActivity.class);
                startActivity(intent);
            });
        }
        
        return view;
    }
}
