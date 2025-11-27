package com.example.tagaato;

import android.os.Bundle;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;

public class TermsandConditions2 extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.terms_conditions2); // make sure you have this XML layout

        // 🔙 Initialize the back arrow
        ImageView backArrow = findViewById(R.id.imageViews);
        if (backArrow != null) {
            backArrow.setOnClickListener(v -> finish()); // close the current activity
        }
    }
}
