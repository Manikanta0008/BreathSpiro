package com.simats.lungsapp;

import android.view.View;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.simats.lungsapp.data.AppDatabase;
import com.simats.lungsapp.data.UserProfileEntity;
import com.simats.lungsapp.api.RetrofitClient;
import com.simats.lungsapp.api.RegisterRequest;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import android.util.Log;

public class RegisterActivity extends AppCompatActivity {

    private EditText etName, etUsername, etPassword;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Force Light Mode if preference is not set to dark
        android.content.SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
        boolean isDarkMode = prefs.getBoolean("is_dark_mode", false);
        if (!isDarkMode) {
            androidx.appcompat.app.AppCompatDelegate.setDefaultNightMode(androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_NO);
        }

        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_register);
        View mainView = findViewById(R.id.main);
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

        etName = findViewById(R.id.et_name);
        etUsername = findViewById(R.id.et_username);
        etPassword = findViewById(R.id.et_password);
        AppCompatButton btnRegister = findViewById(R.id.btn_register);
        TextView tvLogin = findViewById(R.id.tv_login);

        btnRegister.setOnClickListener(v -> attemptRegister());

        tvLogin.setOnClickListener(v -> {
            finish(); // Go back to login
        });
    }

    private void attemptRegister() {
        String name = etName.getText().toString().trim();
        String username = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (TextUtils.isEmpty(name)) {
            etName.setError("Name is required");
            return;
        }
        if (TextUtils.isEmpty(username)) {
            etUsername.setError("Username is required");
            return;
        }
        if (TextUtils.isEmpty(password)) {
            etPassword.setError("Password is required");
            return;
        }
        if (password.length() < 6) {
            etPassword.setError("Password must be at least 6 characters");
            return;
        }

        // Save to Room DB — single user: update if exists, create if not
        android.content.SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
        AppDatabase db = AppDatabase.getInstance(this);
        UserProfileEntity profile = db.userProfileDao().getProfile();

        if (profile != null) {
            // Update existing profile with new credentials
            profile.username = username;
            profile.password = password;
            profile.deviceId = prefs.getString("device_id", "unknown_android");
            profile.updatedAt = System.currentTimeMillis();
            db.userProfileDao().insertOrUpdate(profile);
        } else {
            // Create new user
            profile = new UserProfileEntity();
            profile.username = username;
            profile.password = password;
            profile.deviceId = prefs.getString("device_id", "unknown_android");
            profile.createdAt = System.currentTimeMillis();
            profile.updatedAt = System.currentTimeMillis();
            db.userProfileDao().insertOrUpdate(profile);
        }

        // Remote Registration Sync
        RegisterRequest regReq = new RegisterRequest();
        regReq.username = username;
        regReq.password = password;
        regReq.name = name;
        regReq.deviceId = prefs.getString("device_id", "unknown_android");

        RetrofitClient.getApiService().postRegister(regReq).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    Log.d("SYNC", "Account synced to remote backend successfully");
                } else {
                    Log.e("SYNC", "Account sync failed: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                Log.e("SYNC", "Account sync network error: " + t.getMessage());
            }
        });

        Toast.makeText(this, "Account created! Please login.", Toast.LENGTH_SHORT).show();
        finish();
    }
}
