package com.example.tagaato;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class NewPassword extends AppCompatActivity {

    ImageView arrowBack;
    Button nextButton;
    EditText etNewPassword, etConfirmPassword;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_newpassword);

        arrowBack = findViewById(R.id.imageViews);
        nextButton = findViewById(R.id.button3);
        etNewPassword = findViewById(R.id.editTextName);
        etConfirmPassword = findViewById(R.id.editTextName01);

        arrowBack.setOnClickListener(v -> finish());

        nextButton.setOnClickListener(v -> validateAndSubmit());
    }

    private void validateAndSubmit() {
        String newPassword = etNewPassword.getText().toString().trim();
        String confirmPassword = etConfirmPassword.getText().toString().trim();

        if (newPassword.isEmpty() || confirmPassword.isEmpty()) {
            Toast.makeText(this, "Please fill in both fields", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!newPassword.equals(confirmPassword)) {
            Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show();
            return;
        }

        SharedPreferences prefs = getSharedPreferences("UserData", MODE_PRIVATE);
        String role = prefs.getString("role", "");
        String clientId = prefs.getString("client_id", "");
        String laborerId = prefs.getString("laborer_id", "");

        Log.d("PasswordUpdate", "role=" + role + ", client_id=" + clientId + ", laborer_id=" + laborerId);


        // 🔹 Prepare server URL
        String url = "https://tagaato.swuitapp.com/TagaAto/update_password.php";

        StringRequest request = new StringRequest(Request.Method.POST, url,
                response -> {
                    try {
                        JSONObject json = new JSONObject(response);
                        boolean success = json.optBoolean("success", false);
                        String message = json.optString("message", "No message");

                        Toast.makeText(NewPassword.this, message, Toast.LENGTH_SHORT).show();

                        if (success) {
                            // Go to Splash or Login after success
                            Intent intent = new Intent(NewPassword.this, Splash2.class);
                            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                            startActivity(intent);
                            finish();
                        }

                    } catch (JSONException e) {
                        Toast.makeText(NewPassword.this, "Response error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                        Log.e("PasswordUpdate", "JSON parse error", e);
                    }
                },
                error -> {
                    Toast.makeText(NewPassword.this, "Network error: " + error.toString(), Toast.LENGTH_LONG).show();
                    Log.e("PasswordUpdate", "Volley error", error);
                }
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("new_password", newPassword);

                // 🔹 Match login logic: send correct ID based on role
                if ("client".equalsIgnoreCase(role) && !clientId.isEmpty()) {
                    params.put("client_id", clientId);
                } else if ("laborer".equalsIgnoreCase(role) && !laborerId.isEmpty()) {
                    params.put("laborer_id", laborerId);
                }

                return params;
            }
        };

        RequestQueue queue = Volley.newRequestQueue(this);
        queue.add(request);
    }

}
