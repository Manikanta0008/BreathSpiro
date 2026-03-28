package com.simats.lungsapp;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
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

public class ForgotPasswordActivity extends AppCompatActivity {

    private EditText etUsername;
    private TextView tvResult;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_forgot_password);

        View mainView = findViewById(android.R.id.content);
        ViewCompat.setOnApplyWindowInsetsListener(mainView, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        ImageView btnBack = findViewById(R.id.btn_back);
        etUsername = findViewById(R.id.et_username_forgot);
        AppCompatButton btnFind = findViewById(R.id.btn_find_account);
        tvResult = findViewById(R.id.tv_result_password);

        btnBack.setOnClickListener(v -> finish());

        btnFind.setOnClickListener(v -> {
            String username = etUsername.getText().toString().trim();
            if (TextUtils.isEmpty(username)) {
                etUsername.setError("Please enter your username");
                return;
            }

            findPassword(username);
        });
    }

    private void findPassword(String username) {
        AppDatabase db = AppDatabase.getInstance(this);
        UserProfileEntity user = db.userProfileDao().findByUsername(username);

        if (user != null) {
            tvResult.setVisibility(View.VISIBLE);
            tvResult.setText("Your password is: " + user.password);
            Toast.makeText(this, "Account found!", Toast.LENGTH_SHORT).show();
        } else {
            tvResult.setVisibility(View.GONE);
            Toast.makeText(this, "Account not found for this username.", Toast.LENGTH_SHORT).show();
        }
    }
}
