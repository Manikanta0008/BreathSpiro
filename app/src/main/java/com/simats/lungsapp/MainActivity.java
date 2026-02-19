package com.simats.lungsapp;

import android.os.Bundle;

import androidx.fragment.app.Fragment;
import com.simats.lungsapp.fragments.HomeFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom); // Avoid bottom padding double up with nav
            // Actually, for BottomNav we might want to handle it differently, but this is fine for now
            return insets;
        });

        BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);

        bottomNav.setOnItemSelectedListener(item -> {
            Fragment selectedFragment = null;
            int itemId = item.getItemId();
            
            if (itemId == R.id.nav_home) {
                selectedFragment = new HomeFragment();
            } else if (itemId == R.id.nav_train) {
                selectedFragment = new com.simats.lungsapp.fragments.TrainFragment();
            } else if (itemId == R.id.nav_progress) {
                selectedFragment = new com.simats.lungsapp.fragments.ProgressFragment();
            } else if (itemId == R.id.nav_settings) {
                selectedFragment = new com.simats.lungsapp.fragments.SettingsFragment();
            }

            if (selectedFragment != null) {
                getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragment_container, selectedFragment)
                        .commit();
            }
            return true;
        });
        
        if (savedInstanceState == null) {
            String navTarget = getIntent().getStringExtra("NAVIGATE_TO");
            if (navTarget != null && navTarget.equals("PROGRESS")) {
                bottomNav.setSelectedItemId(R.id.nav_progress);
            } else {
                bottomNav.setSelectedItemId(R.id.nav_home);
            }
        }

    }

    @Override
    protected void onNewIntent(android.content.Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent); // Update the intent stored in this activity
        
        String navTarget = intent.getStringExtra("NAVIGATE_TO");
        if (navTarget != null && navTarget.equals("PROGRESS")) {
            BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);
            if (bottomNav != null) {
                bottomNav.setSelectedItemId(R.id.nav_progress);
            }
        }
    }
}