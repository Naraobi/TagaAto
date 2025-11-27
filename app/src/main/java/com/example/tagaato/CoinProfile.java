package com.example.tagaato;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.button.MaterialButton;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class CoinProfile extends AppCompatActivity {

    private RecyclerView recyclerView;
    private CoinProfileAdapter adapter;
    private List<Coinprofilemodel> paymentList = new ArrayList<>();
    private TextView coinNumber;
    private MaterialButton buyCoinsButton;
    private TextView textViewAdded, textViewUsed;
    private View underlineAdded, underlineUsed;
    private boolean showingAdded = true; // Track toggle state
    private String clientId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.coin_profile1);

        recyclerView = findViewById(R.id.recyclerPayments);
        coinNumber = findViewById(R.id.Coin_number);
        buyCoinsButton = findViewById(R.id.myButton00);

        textViewAdded = findViewById(R.id.textViewAdded);
        textViewUsed = findViewById(R.id.textViewUsed);
        underlineAdded = findViewById(R.id.underlineAdded);
        underlineUsed = findViewById(R.id.underlineUsed);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new CoinProfileAdapter(paymentList);
        recyclerView.setAdapter(adapter);

        ImageView backArrow = findViewById(R.id.imageViews);
        backArrow.setOnClickListener(v -> finish());

        SharedPreferences prefs = getSharedPreferences("UserData", MODE_PRIVATE);
        clientId = prefs.getString("client_id", "");
        coinNumber.setText(prefs.getString("tvCoinCount", "0"));

        buyCoinsButton.setOnClickListener(v -> {
            String totalCoins = prefs.getString("tvCoinCount", "0"); // Always latest
            Intent intent = new Intent(CoinProfile.this, CoinShop.class);
            intent.putExtra("TOTAL_COINS", totalCoins); // Pass explicitly
            startActivity(intent);
        });

        textViewAdded.setOnClickListener(v -> {
            showingAdded = true;
            updateToggleUI();
            getPayments(); // Get from get_payments.php
        });

        textViewUsed.setOnClickListener(v -> {
            showingAdded = false;
            updateToggleUI();
            getDeductions(); // Get from _deductions.php
        });

        // Load default
        updateToggleUI();
        getPayments();
    }

    private void updateToggleUI() {
        underlineAdded.setBackgroundColor(showingAdded ? getResources().getColor(android.R.color.black) : getResources().getColor(android.R.color.transparent));
        underlineUsed.setBackgroundColor(showingAdded ? getResources().getColor(android.R.color.transparent) : getResources().getColor(android.R.color.black));
    }

    private void getPayments() {
        if (clientId.isEmpty()) return;

        String url = "https://tagaato.swuitapp.com/TagaAto/get_payment.php?client_id=" + clientId;
        fetchData(url, true);
    }

    private void getDeductions() {
        if (clientId.isEmpty()) return;

        String url = "https://tagaato.swuitapp.com/TagaAto/get_deductions.php?client_id=" + clientId;
        fetchData(url, false);
    }

    private void fetchData(String url, boolean isPayment) {
        paymentList.clear();
        RequestQueue queue = Volley.newRequestQueue(this);

        StringRequest request = new StringRequest(Request.Method.GET, url,
                response -> {
                    try {
                        JSONObject jsonObject = new JSONObject(response);

                        // Optional: check status if exists
                        if (jsonObject.has("status")) {
                            String status = jsonObject.optString("status");
                            if (!status.equalsIgnoreCase("success")) {
                                Toast.makeText(CoinProfile.this, "API returned error", Toast.LENGTH_SHORT).show();
                                return;
                            }
                        }

                        JSONArray jsonArray;
                        if (isPayment) {
                            jsonArray = jsonObject.optJSONArray("payments");
                        } else {
                            jsonArray = jsonObject.optJSONArray("deductions");
                        }

                        if (jsonArray == null) {
                            Toast.makeText(CoinProfile.this, "No data available", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        for (int i = 0; i < jsonArray.length(); i++) {
                            JSONObject obj = jsonArray.getJSONObject(i);

                            String date = obj.optString("date", "Unknown");
                            String time = obj.optString("time", "");
                            String detail = isPayment ? obj.optString("package", "0 Coins")
                                    : obj.optString("coin_change", "0 Coins");

                            paymentList.add(new Coinprofilemodel(detail, date, time));
                        }

                        adapter.notifyDataSetChanged();
                    } catch (JSONException e) {
                        e.printStackTrace();
                        Toast.makeText(CoinProfile.this, "Parsing error", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> Toast.makeText(CoinProfile.this, "Network error", Toast.LENGTH_SHORT).show()
        );

        queue.add(request);
    }



    @Override
    protected void onResume() {
        super.onResume();
        if (!clientId.isEmpty()) {
            // Step 1: run fetch_payment automatically to update transaction
            refreshServerData();

            // Step 2: then get the latest total from transaction table
            updateCoinNumber();
        }
    }

    private void updateCoinNumber() {
        String url = "https://tagaato.swuitapp.com/TagaAto/get_transaction.php?client_id=" + clientId;

        StringRequest request = new StringRequest(Request.Method.GET, url,
                response -> {
                    try {
                        JSONObject json = new JSONObject(response);

                        // Check for status
                        if (json.has("status") && json.getString("status").equalsIgnoreCase("success")) {
                            String totalCoins = json.optString("total_amount", "0");
                            coinNumber.setText(totalCoins);

                            // Save updated coins
                            SharedPreferences prefs = getSharedPreferences("UserData", MODE_PRIVATE);
                            prefs.edit().putString("tvCoinCount", totalCoins).apply();
                        } else {
                            coinNumber.setText("0");
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                        coinNumber.setText("0");
                    }
                },
                error -> coinNumber.setText("0")
        );

        Volley.newRequestQueue(this).add(request);
    }
    private void refreshServerData() {
        String url = "https://tagaato.swuitapp.com/TagaAto/fetch_payment.php?client_id=" + clientId;

        StringRequest request = new StringRequest(Request.Method.GET, url,
                response -> {

                },
                error -> {

                });

        Volley.newRequestQueue(this).add(request);
    }



}
