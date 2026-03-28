package com.simats.lungsapp.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Button;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.simats.lungsapp.R;
import com.simats.lungsapp.StartSessionActivity;

public class TrainFragment extends Fragment {

    private TextView tvDuration, tvCycles, tvPattern;
    private TextView tvStep1, tvStep2, tvStep3, tvStep4;
    private View btnCycles3, btnCycles5, btnCycles10;
    private LinearLayout layoutStep4;
    
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_train, container, false);

        // Find Metric Views
        tvDuration = view.findViewById(R.id.tv_metric_duration);
        tvCycles = view.findViewById(R.id.tv_metric_cycles);
        tvPattern = view.findViewById(R.id.tv_metric_pattern);

        tvStep1 = view.findViewById(R.id.tv_step1_text);
        tvStep2 = view.findViewById(R.id.tv_step2_text);
        tvStep3 = view.findViewById(R.id.tv_step3_text);
        tvStep4 = view.findViewById(R.id.tv_step4_text);
        layoutStep4 = view.findViewById(R.id.step4);

        // Init Views
        View btnStartSession = view.findViewById(R.id.btn_start_session);
        View btnCustomize = view.findViewById(R.id.btn_customize);

        // Back Button Logic
        View btnBack = view.findViewById(R.id.btn_back);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> {
                if (getActivity() instanceof com.simats.lungsapp.MainActivity) {
                    com.google.android.material.bottomnavigation.BottomNavigationView bottomNav = getActivity().findViewById(R.id.bottom_navigation);
                    if (bottomNav != null) {
                        bottomNav.setSelectedItemId(R.id.nav_home);
                    }
                }
            });
        }

        // Start Session Logic
        btnStartSession.setOnClickListener(v -> {
            android.content.SharedPreferences trainPrefs = requireContext().getSharedPreferences(
                    com.simats.lungsapp.TrainingSettingsActivity.PREFS_NAME, android.content.Context.MODE_PRIVATE);
            int totalCycles = trainPrefs.getInt(com.simats.lungsapp.TrainingSettingsActivity.KEY_BREATHS, 10);

            Intent intent = new Intent(getActivity(), com.simats.lungsapp.GuidedBreathingInteractiveActivity.class);
            intent.putExtra("TOTAL_CYCLES", totalCycles);
            intent.putExtra("PHASE_COUNT", 4); 
            intent.putExtra("INHALE_SEC", 4);
            intent.putExtra("HOLD_SEC", 4);
            intent.putExtra("EXHALE_SEC", 6);
            intent.putExtra("HOLD_OUT_SEC", 2);
            startActivity(intent);
        });

        if (btnCustomize != null) {
            btnCustomize.setOnClickListener(v -> {
                Intent intent = new Intent(getActivity(), com.simats.lungsapp.TrainingSettingsActivity.class);
                startActivity(intent);
            });
        }

        // Cycle Buttons Logic
        btnCycles3 = view.findViewById(R.id.btn_train_cycles_3);
        btnCycles5 = view.findViewById(R.id.btn_train_cycles_5);
        btnCycles10 = view.findViewById(R.id.btn_train_cycles_10);

        if (btnCycles3 != null) btnCycles3.setOnClickListener(v -> updateCycles(3));
        if (btnCycles5 != null) btnCycles5.setOnClickListener(v -> updateCycles(5));
        if (btnCycles10 != null) btnCycles10.setOnClickListener(v -> updateCycles(10));
        
        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        updateSessionPreview();
    }

    private void updateCycles(int count) {
        if (getContext() == null) return;
        android.content.SharedPreferences trainPrefs = getContext().getSharedPreferences(
                com.simats.lungsapp.TrainingSettingsActivity.PREFS_NAME, android.content.Context.MODE_PRIVATE);
        trainPrefs.edit().putInt(com.simats.lungsapp.TrainingSettingsActivity.KEY_BREATHS, count).apply();
        updateSessionPreview();
    }

    private void updateSessionPreview() {
        if (getContext() == null) return;

        android.content.SharedPreferences trainPrefs = getContext().getSharedPreferences(
                com.simats.lungsapp.TrainingSettingsActivity.PREFS_NAME, android.content.Context.MODE_PRIVATE);
        
        int totalCycles = trainPrefs.getInt(com.simats.lungsapp.TrainingSettingsActivity.KEY_BREATHS, 10);

        // Update metrics based on 4-4-6-2 pattern
        int inhaleSec = 4, holdSec = 4, exhaleSec = 6, holdOutSec = 2;
        int secPerCycle = inhaleSec + holdSec + exhaleSec + holdOutSec + 1; // 17s total
        int totalMin = Math.max(1, (secPerCycle * totalCycles) / 60);

        if (tvDuration != null) tvDuration.setText(String.valueOf(totalMin));
        if (tvCycles != null) tvCycles.setText(totalCycles + " cycles");
        if (tvPattern != null) tvPattern.setText("4-4-6-2");

        // Update Steps
        if (tvStep1 != null) tvStep1.setText("Inhale slowly for 4 seconds");
        if (tvStep2 != null) tvStep2.setText("Hold your breath for 4 seconds");
        if (tvStep3 != null) tvStep3.setText("Exhale slowly for 6 seconds");
        if (tvStep4 != null) tvStep4.setText("Hold out for 2 seconds");
        
        // Show Step 4 for clinical pattern
        if (layoutStep4 != null) layoutStep4.setVisibility(View.VISIBLE);

        updateBreathSelectionUI(totalCycles);
    }

    private void updateBreathSelectionUI(int selectedCycles) {
        if (btnCycles3 == null || btnCycles5 == null || btnCycles10 == null) return;

        // Reset all
        btnCycles3.setBackgroundResource(R.drawable.bg_button_outline_blue_rounded);
        btnCycles5.setBackgroundResource(R.drawable.bg_button_outline_blue_rounded);
        btnCycles10.setBackgroundResource(R.drawable.bg_button_outline_blue_rounded);
        
        ((Button)btnCycles3).setTextColor(getResources().getColor(R.color.brand_primary));
        ((Button)btnCycles5).setTextColor(getResources().getColor(R.color.brand_primary));
        ((Button)btnCycles10).setTextColor(getResources().getColor(R.color.brand_primary));

        // Highlight selected
        View selectedView = null;
        if (selectedCycles == 3) selectedView = btnCycles3;
        else if (selectedCycles == 5) selectedView = btnCycles5;
        else if (selectedCycles == 10) selectedView = btnCycles10;

        if (selectedView != null) {
            selectedView.setBackgroundResource(R.drawable.bg_button_primary_rounded);
            ((Button)selectedView).setTextColor(getResources().getColor(R.color.white));
        }
    }
}
