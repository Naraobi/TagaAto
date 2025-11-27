package com.example.tagaato;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.ImageDecoder;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Base64;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

public class Uploadphotos2 extends AppCompatActivity {

    ImageView backArrow, uploadIcon;
    Button uploadButton;
    Uri selectedImageUri = null;
    ActivityResultLauncher<String> pickImageLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_uploadphotos2);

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
                        } catch (IOException e) {
                            e.printStackTrace();
                            Toast.makeText(this, "Error loading image", Toast.LENGTH_SHORT).show();
                        }
                    }
                });

        uploadIcon.setOnClickListener(v -> pickImageLauncher.launch("image/*"));

        uploadButton.setOnClickListener(v -> {
            if (selectedImageUri == null) {
                Toast.makeText(this, "Please upload your selfie / verification photo first", Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                Bitmap bitmap = getScaledBitmap(selectedImageUri, 1024);
                String base64Image = encodeToBase64(bitmap);

                SharedPreferences sharedPreferences = getSharedPreferences("UserData", Context.MODE_PRIVATE);
                SharedPreferences.Editor editor = sharedPreferences.edit();
                editor.putString("verifyPhoto", base64Image);
                editor.apply();


                Toast.makeText(this, "Photo ready for upload", Toast.LENGTH_SHORT).show();

                // Send back result to Documents
                Intent resultIntent = new Intent();
                resultIntent.putExtra("uploaded_from", "photo");
                resultIntent.putExtra("image_base64", base64Image);
                setResult(RESULT_OK, resultIntent);
                finish();

            } catch (IOException e) {
                e.printStackTrace();
                Toast.makeText(this, "Error processing image", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private Bitmap getScaledBitmap(Uri uri, int maxSize) throws IOException {
        Bitmap bitmap = Build.VERSION.SDK_INT >= 28 ?
                ImageDecoder.decodeBitmap(ImageDecoder.createSource(getContentResolver(), uri)) :
                MediaStore.Images.Media.getBitmap(getContentResolver(), uri);

        int width = bitmap.getWidth();
        int height = bitmap.getHeight();
        float scale = Math.min((float) maxSize / width, (float) maxSize / height);
        if (scale < 1) {
            bitmap = Bitmap.createScaledBitmap(bitmap,
                    Math.round(width * scale),
                    Math.round(height * scale), true);
        }
        return bitmap;
    }

    private String encodeToBase64(Bitmap bitmap) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.JPEG, 80, baos);
        return Base64.encodeToString(baos.toByteArray(), Base64.DEFAULT);
    }
}
