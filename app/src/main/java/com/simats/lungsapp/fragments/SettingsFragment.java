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
import com.simats.lungsapp.utils.NotificationHelper;
import com.simats.lungsapp.utils.SoundEffectManager;

public class SettingsFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_settings, container, false);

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

        // ==================== NOTIFICATIONS ====================
        SwitchCompat switchNotifications = view.findViewById(R.id.switch_notifications);
        if (switchNotifications != null) {
            // Load saved state
            switchNotifications.setChecked(NotificationHelper.isEnabled(requireContext()));

            switchNotifications.setOnCheckedChangeListener((buttonView, isChecked) -> {
                if (isChecked) {
                    NotificationHelper.scheduleDailyReminder(requireContext());
                    Toast.makeText(getActivity(), "Daily reminders enabled (9:00 AM)", Toast.LENGTH_SHORT).show();
                } else {
                    NotificationHelper.cancelReminder(requireContext());
                    Toast.makeText(getActivity(), "Reminders disabled", Toast.LENGTH_SHORT).show();
                }
            });
        }

        // ==================== SOUND EFFECTS ====================
        SwitchCompat switchSound = view.findViewById(R.id.switch_sound);
        if (switchSound != null) {
            // Load saved state
            switchSound.setChecked(SoundEffectManager.isEnabled(requireContext()));

            switchSound.setOnCheckedChangeListener((buttonView, isChecked) -> {
                SoundEffectManager.savePreference(requireContext(), isChecked);
                if (isChecked) {
                    Toast.makeText(getActivity(), "Sound effects enabled", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(getActivity(), "Sound effects disabled", Toast.LENGTH_SHORT).show();
                }
            });
        }

        // ==================== DARK MODE ====================
        SwitchCompat switchDarkMode = view.findViewById(R.id.switch_dark_mode);
        if (switchDarkMode != null) {
            android.content.SharedPreferences prefs = requireActivity().getSharedPreferences("app_prefs", android.content.Context.MODE_PRIVATE);
            boolean isDarkMode = prefs.getBoolean("is_dark_mode", false);
            
            switchDarkMode.setChecked(isDarkMode);
            switchDarkMode.setEnabled(true);

            switchDarkMode.setOnCheckedChangeListener((buttonView, isChecked) -> {
                prefs.edit().putBoolean("is_dark_mode", isChecked).apply();
                
                if (isChecked) {
                    AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
                } else {
                    AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
                }
                
                Toast.makeText(getActivity(), "Theme changed", Toast.LENGTH_SHORT).show();
            });
        }

        // ==================== EDIT PROFILE ====================
        View btnEditProfile = view.findViewById(R.id.btn_edit_profile);
        if (btnEditProfile != null) {
            btnEditProfile.setOnClickListener(v -> {
                android.content.Intent intent = new android.content.Intent(getActivity(), com.simats.lungsapp.BasicProfileActivity.class);
                startActivity(intent);
            });
        }

        // ==================== LOGOUT ====================
        View btnLogout = view.findViewById(R.id.btn_logout);
        if (btnLogout != null) {
            btnLogout.setOnClickListener(v -> {
                new android.app.AlertDialog.Builder(requireContext())
                    .setTitle("Logout")
                    .setMessage("Are you sure you want to logout?")
                    .setPositiveButton("Logout", (dialog, which) -> {
                        android.content.SharedPreferences loginPrefs = requireActivity().getSharedPreferences("app_prefs", android.content.Context.MODE_PRIVATE);
                        // Reset login, dark mode AND remember_me
                        loginPrefs.edit()
                            .putBoolean("is_logged_in", false)
                            .putBoolean("is_dark_mode", false)
                            .putBoolean("remember_me", false)
                            .putString("username", null)
                            .apply();
                        
                        // Clear Local Database (Room)
                        try {
                            com.simats.lungsapp.data.AppDatabase db = com.simats.lungsapp.data.AppDatabase.getInstance(requireContext());
                            db.clearAllTables(); 
                            android.util.Log.d("LOGOUT", "Local database cleared");
                        } catch (Exception e) {
                            android.util.Log.e("LOGOUT", "Error clearing database: " + e.getMessage());
                        }

                        // Force light mode on logout
                        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
                        
                        Toast.makeText(getActivity(), "Logged out successfully", Toast.LENGTH_SHORT).show();
                        
                        android.content.Intent intent = new android.content.Intent(getActivity(), com.simats.lungsapp.LoginActivity.class);
                        intent.addFlags(android.content.Intent.FLAG_ACTIVITY_CLEAR_TOP | android.content.Intent.FLAG_ACTIVITY_NEW_TASK | android.content.Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                        requireActivity().finish();
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
            });
        }

        // ==================== HELP & FAQ ====================
        View btnHelp = view.findViewById(R.id.btn_help_faq);
        if (btnHelp != null) {
            btnHelp.setOnClickListener(v -> {
                android.content.Intent intent = new android.content.Intent(getActivity(), com.simats.lungsapp.HelpActivity.class);
                startActivity(intent);
            });
        }

        // ==================== ABOUT & PRIVACY ====================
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
