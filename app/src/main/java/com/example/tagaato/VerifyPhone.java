package com.example.tagaato;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.google.firebase.messaging.FirebaseMessaging;

import org.json.JSONException;
import org.json.JSONObject;

public class VerifyPhone extends AppCompatActivity {

    ImageView arrowBack;
    Button verifyButton;
    EditText[] otpInputs;
    String phoneNumber;
    String fcmToken;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_verifyphone);

        arrowBack = findViewById(R.id.imageViews);
        verifyButton = findViewById(R.id.button3);

        otpInputs = new EditText[]{
                findViewById(R.id.otpDigit1),
                findViewById(R.id.otpDigit2),
                findViewById(R.id.otpDigit3),
                findViewById(R.id.otpDigit4),
                findViewById(R.id.otpDigit5),
                findViewById(R.id.otpDigit6)
        };

        phoneNumber = getIntent().getStringExtra("phoneNumber");
        fcmToken = getIntent().getStringExtra("fcmToken");

        arrowBack.setOnClickListener(v -> finish());
        setupOtpInputs();

        // 🔹 Request OTP from backend
        requestOtpFromBackend(phoneNumber, fcmToken);

        verifyButton.setOnClickListener(v -> {
            String code = getEnteredOtp();
            if (code.length() == 6) {
                verifyOtpWithBackend(fcmToken, code);
            } else {
                Toast.makeText(this, "Please enter a valid 6-digit code", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // 🔹 Automatically move to next box
    private void setupOtpInputs() {
        for (int i = 0; i < otpInputs.length; i++) {
            final int index = i;
            otpInputs[index].addTextChangedListener(new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                    if (s.length() == 1 && index < otpInputs.length - 1) {
                        otpInputs[index + 1].requestFocus();
                    }
                }
                @Override public void afterTextChanged(Editable s) {}
            });
        }
    }

    // 🔹 Get the 6-digit OTP
    private String getEnteredOtp() {
        StringBuilder code = new StringBuilder();
        for (EditText editText : otpInputs) {
            code.append(editText.getText().toString().trim());
        }
        return code.toString();
    }

    // 🔹 Request OTP from Node.js backend
    private void requestOtpFromBackend(String phone, String token) {
        String url = "http://192.168.1.9:3000/send-otp";
        JSONObject json = new JSONObject();
        try {
            json.put("fcmToken", token);
            json.put("phone", phone); // optional, for server records
        } catch (JSONException e) {
            e.printStackTrace();
        }

        RequestQueue queue = Volley.newRequestQueue(this);
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, url, json,
                response -> Toast.makeText(this, "OTP sent to your device", Toast.LENGTH_SHORT).show(),
                error -> Toast.makeText(this, "Failed to send OTP", Toast.LENGTH_SHORT).show());
        queue.add(request);
    }

    // 🔹 Verify OTP with Node.js backend
    private void verifyOtpWithBackend(String token, String otp) {
        String url = "http://192.168.1.9:3000/verify-otp"; // <-- PUT IT HERE
        JSONObject json = new JSONObject();
        try {
            json.put("fcmToken", token);
            json.put("otp", otp);
        } catch (JSONException e) {
            e.printStackTrace();
        }

        RequestQueue queue = Volley.newRequestQueue(this);
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, url, json,
                response -> {
                    // OTP verified successfully
                    Toast.makeText(this, "Phone verified!", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(VerifyPhone.this, NewPassword.class);
                    startActivity(intent);
                    finish();
                },
                error -> Toast.makeText(this, "Invalid OTP, try again", Toast.LENGTH_SHORT).show());
        queue.add(request);
    }
}
