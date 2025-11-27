package com.example.tagaato;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

public class Splash2 extends AppCompatActivity {

    // Duration for splash screen (3 seconds)
    private static final int SPLASH_TIME_OUT = 3000;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash2);

        // Delay then move to next activity
        new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
            @Override
            public void run() {

                Intent intent = new Intent(Splash2.this, LOGIN.class);
                startActivity(intent);
                finish(); // close splash screen
            }
        }, SPLASH_TIME_OUT);
    }
}
