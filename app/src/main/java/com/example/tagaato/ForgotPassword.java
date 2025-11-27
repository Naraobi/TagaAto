package com.example.tagaato;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class ForgotPassword extends AppCompatActivity {

    private Button nextButton;
    private ImageView arrowBack;
    private EditText editTextPhone;
    private TextView countryCode;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgetpassword);

        // Initialize views
        arrowBack = findViewById(R.id.imageViews);
        nextButton = findViewById(R.id.button3);
        editTextPhone = findViewById(R.id.editTextPhone);
        countryCode = findViewById(R.id.countryCode);

        // Handle back arrow
        arrowBack.setOnClickListener(v -> finish());

        // Next button → go directly to NewPassword
        nextButton.setOnClickListener(v -> {
            String phone = editTextPhone.getText().toString().trim();

            if (phone.isEmpty()) {
                Toast.makeText(this, "Please enter your phone number", Toast.LENGTH_SHORT).show();
                return;
            }

            Intent intent = new Intent(ForgotPassword.this, NewPassword.class);
            intent.putExtra("phoneNumber", phone);
            startActivity(intent);
        });
    }
}
