package com.example.tagaato;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.CheckBox;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.button.MaterialButton;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class Documents extends AppCompatActivity {

    private SharedPreferences sharedPreferences;
    private String userId;
    private String laborerId;
    private String clientId;
    private String role;

    private MaterialButton nextButton;
    private CardView cardVerifyID;
    private CheckBox checkBoxID;

    private static final String PREF_KEY_FIRST_VISIT = "firstVisitDone";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_submit);

        sharedPreferences = getSharedPreferences("UserData", Context.MODE_PRIVATE);

        userId = getIntent().getStringExtra("user_id");
        laborerId = getIntent().getStringExtra("laborer_id");
        clientId = getIntent().getStringExtra("client_id");
        role = getIntent().getStringExtra("role");

        if (userId == null) userId = sharedPreferences.getString("user_id", null);
        if (laborerId == null) laborerId = sharedPreferences.getString("laborer_id", null);
        if (clientId == null) clientId = sharedPreferences.getString("client_id", null);
        if (role == null) role = sharedPreferences.getString("role", null);

        if (userId == null) {
            finish(); // silently finish if no user ID
            return;
        }

        ImageView backIcon = findViewById(R.id.imageViews);
        backIcon.setOnClickListener(v -> getOnBackPressedDispatcher().onBackPressed());

        nextButton = findViewById(R.id.button);
        cardVerifyID = findViewById(R.id.cardView1);
        checkBoxID = findViewById(R.id.checkBoxID);

        String visitKey = PREF_KEY_FIRST_VISIT + "_" + role;
        boolean firstVisitDone = sharedPreferences.getBoolean(visitKey, false);

        if (!firstVisitDone) {
            checkBoxID.setChecked(false);
            nextButton.setVisibility(MaterialButton.GONE);
        } else {
            checkBoxID.setChecked(true);
            nextButton.setVisibility(MaterialButton.VISIBLE);
        }

        cardVerifyID.setOnClickListener(v -> {
            sharedPreferences.edit().putBoolean(visitKey, true).apply();
            startActivity(new Intent(Documents.this, VerifyIdentity.class));
        });

        nextButton.setOnClickListener(v -> validateAndUpload());
    }

    private void validateAndUpload() {
        String selectedIDType = sharedPreferences.getString("selectedIDType", null);
        String selectedIDPhoto = sharedPreferences.getString("selectedIDPhoto", null);

        if (selectedIDType == null || selectedIDPhoto == null) {
            return; // silently do nothing if ID not selected
        }

        uploadToDatabase(userId, selectedIDType, selectedIDPhoto);
    }

    private void uploadToDatabase(String userId, String idType, String selectedID) {
        String url = "https://tagaato.swuitapp.com/TagaAto/verification.php";

        StringRequest request = new StringRequest(Request.Method.POST, url,
                response -> {
                    try {
                        JSONObject json = new JSONObject(response);
                        boolean success = json.getBoolean("success");

                        if (success && json.has("verify_id")) {
                            int verifyId = json.getInt("verify_id");
                            getUserByVerifyId(verifyId);
                        }

                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                },
                error -> {
                    // silently ignore errors
                }) {

            @Override
            protected Map<String, String> getParams() {
                String passport = "", identity_card = "", drivers_license = "";

                if (idType != null) {
                    switch (idType.toLowerCase()) {
                        case "passport":
                            passport = selectedID;
                            break;
                        case "identity":
                            identity_card = selectedID;
                            break;
                        case "drivers":
                            drivers_license = selectedID;
                            break;
                    }
                }

                Map<String, String> params = new HashMap<>();
                params.put("user_id", userId);
                params.put("passport", passport);
                params.put("identity_card", identity_card);
                params.put("drivers_license", drivers_license);

                return params;
            }
        };

        RequestQueue queue = Volley.newRequestQueue(this);
        queue.add(request);
    }

    private void getUserByVerifyId(int verifyId) {
        String url = "https://tagaato.swuitapp.com/TagaAto/get_verify.php?verify_id=" + verifyId;

        StringRequest request = new StringRequest(Request.Method.GET, url,
                response -> {
                    try {
                        JSONObject obj = new JSONObject(response);
                        if (obj.getBoolean("success")) {
                            String role = obj.getString("role");
                            String userId = obj.getString("user_id");
                            String laborerId = obj.optString("laborer_id", null);
                            String clientId = obj.optString("client_id", null);

                            SharedPreferences.Editor editor = sharedPreferences.edit();
                            editor.putString("role", role);
                            editor.putString("user_id", userId);

                            if ("laborer".equalsIgnoreCase(role) && laborerId != null) {
                                editor.putString("laborer_id", laborerId);
                            } else if ("client".equalsIgnoreCase(role) && clientId != null) {
                                editor.putString("client_id", clientId);
                            }

                            editor.apply();

                            Intent intent = new Intent(Documents.this, Main.class);
                            startActivity(intent);
                            finish();
                        }

                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                },
                error -> {
                    // silently ignore errors
                }
        );

        Volley.newRequestQueue(this).add(request);
    }
}
