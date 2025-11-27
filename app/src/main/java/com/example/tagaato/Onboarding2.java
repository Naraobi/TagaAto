package com.example.tagaato;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class Onboarding2 extends AppCompatActivity {

    ImageView arrowBack;
    Button nextButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_onboarding2);

        // ✅ Initialize views properly

        arrowBack = findViewById(R.id.imageViews);  // Make sure ID matches your XML
        nextButton = findViewById(R.id.button2);    // Make sure ID matches your XML

        // Back arrow click
        arrowBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish(); // returns to Onboarding2 automatically
            }
        });

        // Next button click
        nextButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent nextIntent = new Intent(Onboarding2.this, Onboarding3.class);
                startActivity(nextIntent);
            }
        });
    }
}
