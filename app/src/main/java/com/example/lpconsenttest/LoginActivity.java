package com.example.lpconsenttest;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        TextView tvStatus = findViewById(R.id.tvTrackingStatus);
        EditText etUserId = findViewById(R.id.etUserId);
        EditText etEmail = findViewById(R.id.etEmail);
        EditText etAge = findViewById(R.id.etAge);
        Button btnLogin = findViewById(R.id.btnLogin);
        Button btnChangeConsent = findViewById(R.id.btnChangeConsent);

        boolean hasConsented = ConsentManager.hasConsented(this);

        if (hasConsented) {
            tvStatus.setText("Tracking: ENABLED");
            tvStatus.setTextColor(Color.parseColor("#4CAF50"));
        } else {
            tvStatus.setText("Tracking: DISABLED");
            tvStatus.setTextColor(Color.parseColor("#F44336"));
        }

        btnLogin.setOnClickListener(v -> {
            String userId = etUserId.getText().toString().trim();
            String email = etEmail.getText().toString().trim();
            String age = etAge.getText().toString().trim();

            if (userId.isEmpty() || email.isEmpty()) {
                Toast.makeText(this, "User ID and Email are required", Toast.LENGTH_SHORT).show();
                return;
            }

            if (hasConsented) {
                LeanplumApi.setUserAttributes(userId, email, age, (success, message) -> {
                    String msg = success ? "User attributes sent successfully!" : "Failed to send attributes";
                    Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
                });
            } else {
                if (LPConsentApp.isLeanplumStarted()) {
                    // User revoked consent — block their data
                    LeanplumApi.blockUser(userId, (success, message) -> {
                        Toast.makeText(this, "Data blocked and deleted for this user", Toast.LENGTH_SHORT).show();
                    });
                } else {
                    Toast.makeText(this, "Data collection disabled due to GDPR", Toast.LENGTH_SHORT).show();
                }
            }
        });

        btnChangeConsent.setOnClickListener(v -> {
            ConsentManager.clearConsent(this);
            startActivity(new Intent(this, ConsentActivity.class));
            finish();
        });
    }
}
