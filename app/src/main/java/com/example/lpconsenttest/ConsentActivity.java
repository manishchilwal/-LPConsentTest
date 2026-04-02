package com.example.lpconsenttest;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.leanplum.Leanplum;

public class ConsentActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_consent);

        Button btnAccept = findViewById(R.id.btnAccept);
        Button btnDecline = findViewById(R.id.btnDecline);

        btnAccept.setOnClickListener(v -> {
            ConsentManager.setConsent(this, true);
            ((LPConsentApp) getApplication()).startLeanplum();
            Toast.makeText(this, "Consent accepted. Leanplum started.", Toast.LENGTH_SHORT).show();
            Log.d("ConsentActivity", "Device ID: " + Leanplum.getDeviceId());
            navigateToLogin();
        });

        btnDecline.setOnClickListener(v -> {
            ConsentManager.setConsent(this, false);
            Toast.makeText(this, "Consent declined. No data will be collected.", Toast.LENGTH_SHORT).show();
            navigateToLogin();
        });
    }

    private void navigateToLogin() {
        startActivity(new Intent(this, LoginActivity.class));
        finish();
    }
}
