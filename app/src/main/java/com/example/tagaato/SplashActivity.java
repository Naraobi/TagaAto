package com.example.tagaato;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {

    private static final int SPLASH_TIME_OUT = 3000; // 3 seconds

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.splash_activity);

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            SharedPreferences prefs = getSharedPreferences("UserData", MODE_PRIVATE);
            boolean rememberMe = prefs.getBoolean("rememberMe", false);

            Intent intent;
            if (rememberMe) {
                // User clicked "Remember Me" → go directly to LOGIN
                intent = new Intent(SplashActivity.this, LOGIN.class);
            } else {
                // Not remembered → go to onboarding flow
                intent = new Intent(SplashActivity.this, Onboarding1.class);
            }

            startActivity(intent);
            finish();
        }, SPLASH_TIME_OUT);
    }
}
