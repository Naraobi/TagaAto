package com.example.tagaato;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Base64;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class UploadPhotos extends AppCompatActivity {

    private Button nextButton;
    private ImageView arrowBack, uploadIcon;
    private SharedPreferences prefs;

    // Store selected image
    private String base64Photo = "";

    // Gallery picker
    private final ActivityResultLauncher<Intent> pickImageLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Uri selectedImageUri = result.getData().getData();
                    try {
                        Bitmap bitmap = MediaStore.Images.Media.getBitmap(this.getContentResolver(), selectedImageUri);
                        uploadIcon.setImageBitmap(bitmap); // show preview
                        base64Photo = encodeImageToBase64(bitmap);
                    } catch (IOException e) {
                        e.printStackTrace();
                        Toast.makeText(this, "Failed to load image", Toast.LENGTH_SHORT).show();
                    }
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_uploadphoto);

        arrowBack = findViewById(R.id.imageViews);
        nextButton = findViewById(R.id.button3);
        uploadIcon = findViewById(R.id.imageView);

        prefs = getSharedPreferences("UserData", MODE_PRIVATE);

        // Back arrow
        arrowBack.setOnClickListener(v -> finish());

        // Pick photo
        uploadIcon.setOnClickListener(v -> openGallery());

        // Upload data to server
        nextButton.setOnClickListener(v -> sendUserData());
    }

    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        pickImageLauncher.launch(intent);
    }

    private String encodeImageToBase64(Bitmap bitmap) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.JPEG, 80, baos);
        byte[] imageBytes = baos.toByteArray();
        return Base64.encodeToString(imageBytes, Base64.DEFAULT);
    }

    private void sendUserData() {

        // Retrieve all stored data
        String role = prefs.getString("role", "");
        String firstName = prefs.getString("firstName", "");
        String middleName = prefs.getString("middleName", "");
        String lastName = prefs.getString("lastName", "");
        String contact = prefs.getString("contact", "");
        String password = prefs.getString("password", "");

        // ✅ Retrieve skills safely and make final
        Set<String> skillsSet = prefs.getStringSet("skills", new HashSet<>());
        String tempSkills = "";
        if (skillsSet != null && !skillsSet.isEmpty()) {
            tempSkills = android.text.TextUtils.join(",", skillsSet);
        }
        final String skills = tempSkills; // final for inner class

        String gender = prefs.getString("gender", "");
        String maritalStatus = prefs.getString("maritalStatus", "");
        String birthDate = prefs.getString("birthDate", "");
        String barangay = prefs.getString("barangay", "");

        // Education
        String highestEducation = prefs.getString("highest_education", "");
        String university = prefs.getString("university", "");
        String graduationYear = prefs.getString("graduation_year", "");
        String degree = prefs.getString("degree", "");

        String url = "https://tagaato.swuitapp.com/TagaAto/register.php";

        StringRequest request = new StringRequest(Request.Method.POST, url,
                response -> {
                    try {
                        JSONObject json = new JSONObject(response);
                        boolean success = json.getBoolean("success");
                        if (success) {
                            String userId = json.getString("user_id");
                            SharedPreferences.Editor editor = prefs.edit();
                            editor.putString("photo", base64Photo);
                            editor.putString("user_id", userId);
                            editor.apply();

                            Intent intent = new Intent(this, Documents.class);
                            intent.putExtra("user_id", userId); // pass freshly assigned ID
                            startActivity(intent);

                        } else {
                            String message = json.optString("message", "Registration failed");
                            Toast.makeText(this, message, Toast.LENGTH_LONG).show();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                        Toast.makeText(this, "Failed to parse server response", Toast.LENGTH_LONG).show();
                    }
                },
                error -> {
                    if (error.networkResponse != null && error.networkResponse.data != null) {
                        String body = new String(error.networkResponse.data);
                        Toast.makeText(this, "Server Response: " + body, Toast.LENGTH_LONG).show();
                    } else {
                        Toast.makeText(this, "Network Error: " + error.toString(), Toast.LENGTH_LONG).show();
                    }
                }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("role", role);
                params.put("firstName", firstName);
                params.put("middleName", middleName);
                params.put("lastName", lastName);
                params.put("contact", contact);
                params.put("password", password);
                params.put("skills", skills); // ✅ safe now
                params.put("gender", gender);
                params.put("maritalStatus", maritalStatus);
                params.put("birthDate", birthDate);
                params.put("location", barangay);
                params.put("photo", base64Photo);
                // Include education info
                params.put("highest_education", highestEducation);
                params.put("university", university);
                params.put("graduation_year", graduationYear);
                params.put("degree", degree);

                return params;
            }
        };

        RequestQueue queue = Volley.newRequestQueue(this);
        queue.add(request);
    }
}
