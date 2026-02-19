package com.simats.lungsapp.fragments;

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

public class HomeFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);
        
        setupQuickActions(view);
        
        return view;
    }

    private void setupQuickActions(View view) {
        // 1. Setup Main Start Button (First priority)
        View btnStart = view.findViewById(R.id.btn_start_training);
        View cardTraining = view.findViewById(R.id.card_training);

        if (btnStart == null) android.util.Log.e("DEBUG_LUNGS", "btn_start_training is NULL");
        if (cardTraining == null) android.util.Log.e("DEBUG_LUNGS", "card_training is NULL");

        View.OnClickListener startListener = v -> {
             android.util.Log.d("DEBUG_LUNGS", "Start Training Clicked!");
             
              try {
                // Explicitly show toast to user confirms new code path
                 android.widget.Toast.makeText(view.getContext(), "Opening Checklist...", android.widget.Toast.LENGTH_SHORT).show();
                 
                 // Open Start Session Checklist
                 android.content.Intent intent = new android.content.Intent(view.getContext(), com.simats.lungsapp.StartSessionActivity.class);
                 startActivity(intent);
             } catch (Exception e) {
                 android.util.Log.e("DEBUG_LUNGS", "Failed to start activity", e);
                 android.widget.Toast.makeText(view.getContext(), "Error: " + e.getMessage(), android.widget.Toast.LENGTH_LONG).show();
             }
        };

        if (btnStart != null) btnStart.setOnClickListener(startListener);
        if (cardTraining != null) cardTraining.setOnClickListener(startListener);

        // 2. Setup Quick Actions (Wrapped in try-catch)
        try {
            // Quick Session
            View actionQuick = view.findViewById(R.id.action_quick);
            ((TextView) actionQuick.findViewById(R.id.tv_title)).setText("Quick Session");
            actionQuick.setOnClickListener(v -> {
                 try {
                     startActivity(new android.content.Intent(getActivity(), com.simats.lungsapp.GuidedBreathingInteractiveActivity.class));
                 } catch (Exception e) {
                     android.util.Log.e("DEBUG_LUNGS", "Failed to start activity", e);
                     android.widget.Toast.makeText(view.getContext(), "Error: " + e.getMessage(), android.widget.Toast.LENGTH_LONG).show();
                 }
            });
            
            // Guided Training
            View actionGuided = view.findViewById(R.id.action_guided);
            ((TextView) actionGuided.findViewById(R.id.tv_title)).setText("Guided Training");
            ((ImageView) actionGuided.findViewById(R.id.iv_icon)).setImageResource(R.drawable.ic_play_white);
            ((ImageView) actionGuided.findViewById(R.id.iv_icon)).setColorFilter(getResources().getColor(android.R.color.holo_green_dark));
            ((ImageView) actionGuided.findViewById(R.id.iv_icon)).setBackgroundResource(R.drawable.bg_tip_box);
            actionGuided.setOnClickListener(v -> {
                 // Navigate to Train Tab
                 if (getActivity() instanceof com.simats.lungsapp.MainActivity) {
                     com.google.android.material.bottomnavigation.BottomNavigationView bottomNav = getActivity().findViewById(R.id.bottom_navigation);
                     if (bottomNav != null) {
                         bottomNav.setSelectedItemId(R.id.nav_train);
                     }
                 }
            });

            // View Progress
            // View Progress
            View actionProgress = view.findViewById(R.id.action_progress);
            ((TextView) actionProgress.findViewById(R.id.tv_title)).setText("View Progress");
            ((ImageView) actionProgress.findViewById(R.id.iv_icon)).setImageResource(R.drawable.ic_progress);
            actionProgress.setOnClickListener(v -> {
                 // Navigate to Progress Tab
                 if (getActivity() instanceof com.simats.lungsapp.MainActivity) {
                     com.google.android.material.bottomnavigation.BottomNavigationView bottomNav = getActivity().findViewById(R.id.bottom_navigation);
                     if (bottomNav != null) {
                         bottomNav.setSelectedItemId(R.id.nav_progress);
                     }
                 }
            });
            
        } catch (Exception e) {
            android.util.Log.e("DEBUG_LUNGS", "Error setting up quick actions", e);
        }
    }
}
