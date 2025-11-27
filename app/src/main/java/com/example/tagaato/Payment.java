package com.example.tagaato;

import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Base64;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.button.MaterialButton;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class Payment extends AppCompatActivity {

    private TextView coinsTextView, priceTextView;
    private ImageView uploadIcon, imageProof;
    private MaterialButton proceedButton;
    private Bitmap uploadedBitmap;
    private ActivityResultLauncher<String> requestPermissionLauncher;
    private ActivityResultLauncher<Intent> pickImageLauncher;
    private static final String UPLOAD_URL = "https://tagaato.swuitapp.com/TagaAto/add_payment.php"; // Your server URL

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.complete_payment);

        // Initialize views
        ImageView backArrow = findViewById(R.id.imageViews);
        coinsTextView = findViewById(R.id.textView2); // Package (Coins)
        priceTextView = findViewById(R.id.textView3); // Amount (Price)
        uploadIcon = findViewById(R.id.icon); // Upload icon
        imageProof = findViewById(R.id.imageproof); // ImageView for displaying uploaded image
        proceedButton = findViewById(R.id.button3); // Proceed button

        // Get data from Intent
        Intent intent = getIntent();
        String coins = intent.getStringExtra("COINS");
        String price = intent.getStringExtra("PRICE");
        if (coins != null) {
            coinsTextView.setText(coins);
        }
        if (price != null) {
            priceTextView.setText(price);
        }

        // Initialize permission launcher
        requestPermissionLauncher = registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
            if (isGranted) {
                openGallery();
            } else {
                Toast.makeText(this, "Permission denied to access gallery", Toast.LENGTH_SHORT).show();
            }
        });

        // Initialize image picker launcher
        pickImageLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
            if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                Uri imageUri = result.getData().getData();
                try {
                    uploadedBitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), imageUri);
                    imageProof.setImageBitmap(uploadedBitmap); // Display the uploaded image
                    imageProof.setScaleType(ImageView.ScaleType.CENTER_CROP); // Adjust image scaling
                } catch (IOException e) {
                    e.printStackTrace();
                    Toast.makeText(this, "Failed to load image", Toast.LENGTH_SHORT).show();
                }
            }
        });

        // Back arrow click listener
        backArrow.setOnClickListener(v -> finish());

        // Upload icon click listener
        uploadIcon.setOnClickListener(v -> checkStoragePermission());

        // Proceed button click listener
        proceedButton.setOnClickListener(v -> {
            if (uploadedBitmap == null) {
                Toast.makeText(this, "Please upload a proof of payment", Toast.LENGTH_SHORT).show();
                return;
            }

            // Get client_id from SharedPreferences
            SharedPreferences prefs = getSharedPreferences("UserData", MODE_PRIVATE);
            String clientId = prefs.getString("client_id", "");
            if (clientId.isEmpty()) {
                Toast.makeText(this, "Client ID not found", Toast.LENGTH_SHORT).show();
                return;
            }

            uploadPaymentData(coinsTextView.getText().toString(), priceTextView.getText().toString(), clientId, uploadedBitmap);
        });
    }

    private void checkStoragePermission() {
        String permission = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU ?
                Manifest.permission.READ_MEDIA_IMAGES : Manifest.permission.READ_EXTERNAL_STORAGE;

        if (ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED) {
            openGallery();
        } else {
            requestPermissionLauncher.launch(permission);
        }
    }

    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        pickImageLauncher.launch(intent);
    }

    private void uploadPaymentData(String packageName, String amount, String clientId, Bitmap bitmap) {
        // Convert Bitmap to Base64 string
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.JPEG, 80, byteArrayOutputStream); // Reduced quality to 80
        byte[] byteArray = byteArrayOutputStream.toByteArray();
        String encodedImage = Base64.encodeToString(byteArray, Base64.DEFAULT);

        // Create Volley request
        RequestQueue queue = Volley.newRequestQueue(this);
        StringRequest stringRequest = new StringRequest(Request.Method.POST, UPLOAD_URL,
                response -> {
                    Toast.makeText(this, "Payment data uploaded successfully", Toast.LENGTH_SHORT).show();

                    // ✅ Navigate to AfterPayment.java
                    Intent intent = new Intent(Payment.this, AfterPayment.class);
                    intent.putExtra("COINS", packageName);
                    intent.putExtra("PRICE", amount);
                    startActivity(intent);

                    // Optionally close current screen
                    finish();
                },
                error -> {
                    Toast.makeText(this, "Error uploading data: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                    error.printStackTrace();
                }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("package", packageName);
                params.put("amount", amount);
                params.put("client_id", clientId);
                params.put("proof_image", encodedImage);
                return params;
            }
        };

        // Add request to queue
        queue.add(stringRequest);
    }
}