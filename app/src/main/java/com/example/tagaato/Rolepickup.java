package com.example.tagaato;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

public class Rolepickup extends AppCompatActivity {

    ImageView arrowBack;
    Button nextButton;

    String selectedRole = ""; // "client" or "laborer"

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_rolepickup);

        arrowBack = findViewById(R.id.imageViews);
        nextButton = findViewById(R.id.button);

        CardView cardView1 = findViewById(R.id.cardView);   // Client
        CardView cardView2 = findViewById(R.id.cardView0);  // Laborer

        CheckBox checkBox1 = findViewById(R.id.checkBox);   // Client
        CheckBox checkBox2 = findViewById(R.id.checkBox0);  // Laborer

        // CLIENT CARD CLICK
        cardView1.setOnClickListener(v -> {
            if (checkBox1.isChecked()) {
                checkBox1.setChecked(false);
                selectedRole = "";
            } else {
                checkBox1.setChecked(true);
                checkBox2.setChecked(false);
                selectedRole = "client";
            }
        });

        // LABORER CARD CLICK
        cardView2.setOnClickListener(v -> {
            if (checkBox2.isChecked()) {
                checkBox2.setChecked(false);
                selectedRole = "";
            } else {
                checkBox2.setChecked(true);
                checkBox1.setChecked(false);
                selectedRole = "laborer";
            }
        });

        arrowBack.setOnClickListener(v -> finish());

        nextButton.setOnClickListener(v -> {
            if (!selectedRole.isEmpty()) {
                // Save role
                SharedPreferences prefs = getSharedPreferences("UserData", MODE_PRIVATE);
                SharedPreferences.Editor editor = prefs.edit();
                editor.putString("role", selectedRole);
                editor.apply();

                // Navigate to next screen (example)
                Intent nextIntent = new Intent(Rolepickup.this, Resume1.class);
                startActivity(nextIntent);
            }
            // No Toast needed if nothing selected
        });
    }
}
