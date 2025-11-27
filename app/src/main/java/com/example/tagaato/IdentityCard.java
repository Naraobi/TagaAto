package com.example.tagaato;

import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.ImageDecoder;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

public class IdentityCard extends AppCompatActivity {

    private ImageView backArrow, uploadIcon;
    private Button uploadButton;
    private Uri selectedImageUri = null;
    private ActivityResultLauncher<String> pickImageLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_identitycard);

        backArrow = findViewById(R.id.imageViews);
        uploadIcon = findViewById(R.id.imageView);
        uploadButton = findViewById(R.id.button3);

        backArrow.setOnClickListener(v -> finish());

        pickImageLauncher = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri != null) {
                        selectedImageUri = uri;
                        try {
                            Bitmap bitmap = getScaledBitmap(uri, 1024);
                            uploadIcon.setImageBitmap(bitmap);

                            String base64Image = encodeToBase64(bitmap);
                            getSharedPreferences("UserData", Context.MODE_PRIVATE)
                                    .edit()
                                    .putString("selectedIDPhoto", base64Image)
                                    .putString("selectedIDType", "identity")
                                    .apply();

                        } catch (IOException e) {
                            e.printStackTrace();
                            Toast.makeText(this, "Error processing image", Toast.LENGTH_SHORT).show();
                        }
                    }
                });

        uploadIcon.setOnClickListener(v -> pickImageLauncher.launch("image/*"));

        uploadButton.setOnClickListener(v -> {
            if (selectedImageUri == null) {
                Toast.makeText(this, "Please upload your ID Card first", Toast.LENGTH_SHORT).show();
            } else {
                startActivity(new Intent(IdentityCard.this, Documents.class));
                finish();
            }
        });
    }

    private Bitmap getScaledBitmap(Uri uri, int maxSize) throws IOException {
        Bitmap bitmap;
        if (Build.VERSION.SDK_INT >= 28) {
            ImageDecoder.Source source = ImageDecoder.createSource(getContentResolver(), uri);
            bitmap = ImageDecoder.decodeBitmap(source);
        } else {
            bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), uri);
        }
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();
        float scale = Math.min((float) maxSize / width, (float) maxSize / height);
        if (scale < 1) {
            bitmap = Bitmap.createScaledBitmap(bitmap, (int)(width * scale), (int)(height * scale), true);
        }
        return bitmap;
    }

    private String encodeToBase64(Bitmap bitmap) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.JPEG, 80, baos);
        return android.util.Base64.encodeToString(baos.toByteArray(), android.util.Base64.DEFAULT);
    }
}
