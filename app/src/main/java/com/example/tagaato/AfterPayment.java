package com.example.tagaato;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import com.google.android.material.button.MaterialButton;
import androidx.appcompat.app.AppCompatActivity;

public class AfterPayment extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.after_payment);

        // Initialize views
        ImageView backArrow = findViewById(R.id.imageViews);
        MaterialButton okButton = findViewById(R.id.button3);

        // 🔙 Back arrow — go to previous page
        backArrow.setOnClickListener(v -> onBackPressed());

        // ✅ OK button — go to CoinProfile.java
        okButton.setOnClickListener(v -> {
            Intent intent = new Intent(AfterPayment.this, CoinProfile.class);
            startActivity(intent);
            finish();
        });
    }
}
