package com.example.tagaato;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;

public class Onboarding3 extends AppCompatActivity {

    ImageView arrowBack;
    Button nextButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_onboarding3);

        // Initialize views
        arrowBack = findViewById(R.id.imageViews);  // must match your XML id
        nextButton = findViewById(R.id.button2);   // must match your XML id

        // Back arrow click → just go back to previous screen
        arrowBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish(); // returns to Onboarding2 automatically
            }
        });

        // Next button click → go to Resume2 (or Rolepickup if that's what you want)
        nextButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent nextIntent = new Intent(Onboarding3.this, CreateAccount.class);
                startActivity(nextIntent);
            }
        });
    }
}
