package com.example.tagaato;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

public class VerifyIdentity extends AppCompatActivity {

    private CardView cardViewPassport, cardViewID, cardViewLicense;
    private Button nextButton;
    private ImageView backArrow;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_verifyidentity);

        initViews();
        setupListeners();
    }

    private void initViews() {
        cardViewPassport = findViewById(R.id.cardView1);   // Passport
        cardViewID = findViewById(R.id.cardView);          // Identity card
        cardViewLicense = findViewById(R.id.cardView2);    // Driver's license
        nextButton = findViewById(R.id.button);            // Next step
        backArrow = findViewById(R.id.imageViews);         // Back arrow
    }

    private void setupListeners() {
        // Back arrow → go back
        backArrow.setOnClickListener(v -> onBackPressed());

        // ID card selection → save type and go to upload activity
        cardViewPassport.setOnClickListener(v -> selectID("passport", Passport.class));
        cardViewID.setOnClickListener(v -> selectID("identity", IdentityCard.class));
        cardViewLicense.setOnClickListener(v -> selectID("drivers", DriversLiscense.class));

        // Next button → go to Documents (user can skip ID if needed)
        nextButton.setOnClickListener(v -> startActivity(new Intent(VerifyIdentity.this, Documents.class)));
    }

    private void selectID(String idType, Class<?> activityClass) {
        getSharedPreferences("UserData", MODE_PRIVATE)
                .edit()
                .putString("selectedIDType", idType)
                .apply();
        startActivity(new Intent(VerifyIdentity.this, activityClass));
    }
}
