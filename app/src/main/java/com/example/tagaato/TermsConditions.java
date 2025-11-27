package com.example.tagaato;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;

public class TermsConditions extends AppCompatActivity {

    ImageView arrowBack;
    MaterialButton btnAccept, btnDecline;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_termsandconditions); // replace with your XML filename

        arrowBack = findViewById(R.id.imageViews);  // Make sure ID matches your XML

        // Link buttons from XML
        btnAccept = findViewById(R.id.myButton12); // Accept button
        btnDecline = findViewById(R.id.myButton1); // Decline button

        arrowBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish(); // returns to Onboarding2 automatically
            }
        });

        // Accept → return RESULT_OK with "accepted" = true
        btnAccept.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent resultIntent = new Intent();
                resultIntent.putExtra("accepted", true);
                setResult(RESULT_OK, resultIntent);
                finish(); // close Terms and return to CreateAccount
            }
        });

        // Decline → return RESULT_CANCELED with "accepted" = false
        btnDecline.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent resultIntent = new Intent();
                resultIntent.putExtra("accepted", false);
                setResult(RESULT_CANCELED, resultIntent);
                finish(); // close Terms and return to CreateAccount
            }
        });
    }
}
