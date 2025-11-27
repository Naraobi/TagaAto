package com.example.tagaato;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.InputType;
import android.util.Log;
import android.view.MotionEvent;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.android.volley.VolleyError;
import com.android.volley.NetworkResponse;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class LOGIN extends AppCompatActivity {

    ImageView arrowBack;
    TextView ForgetPassword, SignUp;
    Button nextButton;
    EditText etContact, etPassword;
    boolean passwordVisible = false;


    CheckBox rememberMeRadio;
    private static final String TAG = "LOGIN_DEBUG";

    @SuppressLint("ClickableViewAccessibility")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SharedPreferences prefs = getSharedPreferences("UserData", MODE_PRIVATE);
        boolean rememberMe = prefs.getBoolean("rememberMe", false);

        if (rememberMe) {
            // Already logged in → go to Main
            Intent intent = new Intent(LOGIN.this, Main.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
            return;
        }

        setContentView(R.layout.activity_login);

        arrowBack = findViewById(R.id.imageViews);
        ForgetPassword = findViewById(R.id.textViewTerms);
        SignUp = findViewById(R.id.tvLogin);
        nextButton = findViewById(R.id.button3);
        etContact = findViewById(R.id.editTextPhone);
        etPassword = findViewById(R.id.editTextPassword);

        rememberMeRadio = findViewById(R.id.radioButton);
        arrowBack.setOnClickListener(v -> finish());
        ForgetPassword.setOnClickListener(v -> startActivity(new Intent(LOGIN.this, ForgotPassword.class)));
        SignUp.setOnClickListener(v -> startActivity(new Intent(LOGIN.this, CreateAccount.class)));

        etPassword.setOnTouchListener((v, event) -> {
            final int DRAWABLE_RIGHT = 2;
            if (event.getAction() == MotionEvent.ACTION_UP) {
                if (event.getRawX() >= (etPassword.getRight() -
                        etPassword.getCompoundDrawables()[DRAWABLE_RIGHT].getBounds().width())) {
                    passwordVisible = !passwordVisible;
                    if (passwordVisible) {
                        etPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
                        etPassword.setCompoundDrawablesWithIntrinsicBounds(0, 0, R.drawable.eye_open, 0);
                    } else {
                        etPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
                        etPassword.setCompoundDrawablesWithIntrinsicBounds(0, 0, R.drawable.eye_closed, 0);
                    }
                    etPassword.setSelection(etPassword.getText().length());
                    return true;
                }
            }
            return false;
        });

        nextButton.setOnClickListener(v -> attemptLogin());
    }

    private void attemptLogin() {
        String contact = etContact.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (contact.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Enter both contact and password", Toast.LENGTH_SHORT).show();
            return;
        }

        String url = "https://tagaato.swuitapp.com/TagaAto/login.php";

        StringRequest request = new StringRequest(Request.Method.POST, url,
                response -> {
                    Log.d(TAG, "Raw response: " + response);

                    try {
                        JSONObject json = new JSONObject(response);
                        boolean success = json.optBoolean("success", false);
                        String message = json.optString("message", "No message from server");

                        Toast.makeText(LOGIN.this, message, Toast.LENGTH_SHORT).show();
                        Log.d(TAG, "Parsed success: " + success + ", message: " + message);

                        if (success) {
                            JSONObject userData = json.getJSONObject("user");

                            String firstName = userData.optString("first_name", "");
                            String lastName = userData.optString("last_name", "");
                            String barangay = userData.optString("barangay", "");
                            String photo = userData.optString("photo", "");
                            String role = json.optString("role", "");

                            String userId = userData.optString("user_id", "0");

                            SharedPreferences.Editor editor = getSharedPreferences("UserData", MODE_PRIVATE).edit();
                            editor.putString("firstName", firstName);
                            editor.putString("lastName", lastName);
                            editor.putString("barangay", barangay);
                            editor.putString("photo", photo);
                            editor.putString("role", role);
                            editor.putString("user_id", userId); // keep if needed

                            // Save specific ID based on user role
                            if ("laborer".equalsIgnoreCase(role)) {
                                String laborerId = userData.optString("laborer_id", "0");
                                editor.putString("laborer_id", laborerId);
                                Log.d(TAG, "Saved laborer_id: " + laborerId);
                            } else if ("client".equalsIgnoreCase(role)) {
                                String clientId = userData.optString("client_id", "0");
                                editor.putString("client_id", clientId);
                                Log.d(TAG, "Saved client_id: " + clientId);
                            }
                            editor.putBoolean("rememberMe", rememberMeRadio.isChecked());

                            editor.apply();
                            Intent intent = new Intent(LOGIN.this, Main.class);
                            intent.putExtra("user_id", userId);

                            if ("laborer".equalsIgnoreCase(role)) {
                                String laborerId = userData.optString("laborer_id", "");
                                intent.putExtra("laborer_id", laborerId);
                            } else if ("client".equalsIgnoreCase(role)) {
                                String clientId = userData.optString("client_id", "");
                                intent.putExtra("client_id", clientId);
                            }

                            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                            startActivity(intent);
                            finish();

                        }


                    } catch (JSONException e) {
                        e.printStackTrace();
                        Toast.makeText(LOGIN.this, "Response parsing error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                        Log.e(TAG, "Parsing error: ", e);
                    }
                },
                this::handleVolleyError
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("contact_info", contact);
                params.put("password", password);
                return params;
            }
        };

        RequestQueue queue = Volley.newRequestQueue(this);
        queue.add(request);
    }

    private void handleVolleyError(VolleyError error) {
        NetworkResponse networkResponse = error.networkResponse;
        if (networkResponse != null && networkResponse.data != null) {
            String body = new String(networkResponse.data);
            Log.e(TAG, "Server error body: " + body);
            Toast.makeText(this, "Server Error: " + body, Toast.LENGTH_LONG).show();
        } else {
            Log.e(TAG, "Network error: ", error);
            Toast.makeText(this, "Network Error: " + error.toString(), Toast.LENGTH_LONG).show();
        }
    }
}
