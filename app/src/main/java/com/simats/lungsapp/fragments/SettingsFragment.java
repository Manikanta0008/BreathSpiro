package com.simats.lungsapp.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.SwitchCompat;
import androidx.fragment.app.Fragment;

import com.simats.lungsapp.R;

public class SettingsFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_settings, container, false);

        // Back Button Logic
        View btnBack = view.findViewById(R.id.btn_back);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> {
                // Navigate back to HomeFragment via BottomNav
                if (getActivity() instanceof com.simats.lungsapp.MainActivity) {
                    com.google.android.material.bottomnavigation.BottomNavigationView bottomNav = getActivity().findViewById(R.id.bottom_navigation);
                    if (bottomNav != null) {
                        bottomNav.setSelectedItemId(R.id.nav_home);
                    }
                }
            });
        }

        // Dark Mode Logic (Persistent)
        SwitchCompat switchDarkMode = view.findViewById(R.id.switch_dark_mode);
        if (switchDarkMode != null) {
            // Load state from Prefs to be sure (or system state)
            android.content.SharedPreferences prefs = requireActivity().getSharedPreferences("app_prefs", android.content.Context.MODE_PRIVATE);
            boolean isDark = prefs.getBoolean("dark_mode", false);
            
            // Sync switch with current state (System might override prefs if first run?)
            // Priority: Prefs -> System
            int currentNightMode = getResources().getConfiguration().uiMode & android.content.res.Configuration.UI_MODE_NIGHT_MASK;
            boolean systemIsDark = (currentNightMode == android.content.res.Configuration.UI_MODE_NIGHT_YES);
            
            // If pref is not set (first run), maybe use system? Or default false.
            if (!prefs.contains("dark_mode")) {
                 isDark = systemIsDark;
            }
            switchDarkMode.setChecked(isDark);

            switchDarkMode.setOnCheckedChangeListener((buttonView, isChecked) -> {
                // Save Preference
                prefs.edit().putBoolean("dark_mode", isChecked).apply();
                
                // Apply Theme
                if (isChecked) {
                    AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
                } else {
                    AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
                }
            });
        }

        // Logout (Exit App) logic
        View btnLogout = view.findViewById(R.id.btn_logout);
        if (btnLogout != null) {
            btnLogout.setOnClickListener(v -> {
                 android.content.Intent intent = new android.content.Intent(getActivity(), com.simats.lungsapp.ExitConfirmationActivity.class);
                 startActivity(intent);
            });
        }

        // Help & FAQ Logic
        View btnHelp = view.findViewById(R.id.btn_help_faq);
        if (btnHelp != null) {
            btnHelp.setOnClickListener(v -> {
                android.content.Intent intent = new android.content.Intent(getActivity(), com.simats.lungsapp.HelpActivity.class);
                startActivity(intent);
            });
        }

        // About & Privacy Logic
        View btnAbout = view.findViewById(R.id.btn_about);
        if (btnAbout != null) {
            btnAbout.setOnClickListener(v -> {
                android.content.Intent intent = new android.content.Intent(getActivity(), com.simats.lungsapp.AboutActivity.class);
                startActivity(intent);
            });
        }

        return view;
    }
}
