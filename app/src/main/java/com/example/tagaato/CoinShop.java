package com.example.tagaato;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class CoinShop extends AppCompatActivity {

    private TextView coinNumber;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.coin_shop);

        ImageView backArrow = findViewById(R.id.imageViews);
        LinearLayout coin10Layout = findViewById(R.id.added_used);
        LinearLayout coin20Layout = findViewById(R.id.coin_20);
        LinearLayout coin50Layout = findViewById(R.id.coin_50);
        LinearLayout coin100Layout = findViewById(R.id.coin_100);
        LinearLayout coin200Layout = findViewById(R.id.coin_200);
        coinNumber = findViewById(R.id.Coin_number);

        TextView coin10Text = findViewById(R.id.textView2);
        TextView coin10Price = findViewById(R.id.textView3);
        TextView coin20Text = findViewById(R.id.textView10);
        TextView coin20Price = findViewById(R.id.textViews10);
        TextView coin50Text = findViewById(R.id.textView50);
        TextView coin50Price = findViewById(R.id.textViews50);
        TextView coin100Text = findViewById(R.id.textView100);
        TextView coin100Price = findViewById(R.id.textViews100);
        TextView coin200Text = findViewById(R.id.textView200);
        TextView coin200Price = findViewById(R.id.textViews200);

        // 🔹 Load coins from Intent or SharedPreferences
        SharedPreferences prefs = getSharedPreferences("UserData", MODE_PRIVATE);
        String coinsFromPrefs = prefs.getString("tvCoinCount", "0");

        Intent intent = getIntent();
        String coinsFromIntent = intent.getStringExtra("TOTAL_COINS");

        String coinsToShow = (coinsFromIntent != null) ? coinsFromIntent : coinsFromPrefs;

        coinNumber.setText(coinsToShow);

        // 🔹 Save latest coins to SharedPreferences
        prefs.edit().putString("tvCoinCount", coinsToShow).apply();

        // Back arrow
        backArrow.setOnClickListener(v -> finish());

        // Click listeners
        coin10Layout.setOnClickListener(v -> navigateToPayment(coin10Text.getText().toString(), coin10Price.getText().toString()));
        coin20Layout.setOnClickListener(v -> navigateToPayment(coin20Text.getText().toString(), coin20Price.getText().toString()));
        coin50Layout.setOnClickListener(v -> navigateToPayment(coin50Text.getText().toString(), coin50Price.getText().toString()));
        coin100Layout.setOnClickListener(v -> navigateToPayment(coin100Text.getText().toString(), coin100Price.getText().toString()));
        coin200Layout.setOnClickListener(v -> navigateToPayment(coin200Text.getText().toString(), coin200Price.getText().toString()));
    }

    private void navigateToPayment(String coins, String price) {
        Intent intent = new Intent(CoinShop.this, Payment.class);
        intent.putExtra("COINS", coins);
        intent.putExtra("PRICE", price);
        startActivity(intent);
    }
}
