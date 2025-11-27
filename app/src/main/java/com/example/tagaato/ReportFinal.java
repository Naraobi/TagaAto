package com.example.tagaato;

import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.toolbox.Volley;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class ReportFinal extends AppCompatActivity {

    TextView heading;
    LinearLayout linear7;
    ImageView uploadIcon, backButton;
    Uri selectedImageUri;
    EditText laborerNameEditText, jobNameEditText, descriptionEditText;
    Button submitButton;

    private ActivityResultLauncher<String> pickImageLauncher;

    private String clientId, laborerId, laborerName, jobName, reason;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reportfinal);

        // Fetch data from intent
        Intent intent = getIntent();
        clientId = intent.getStringExtra("client_id");
        laborerId = intent.getStringExtra("laborer_id");
        laborerName = intent.getStringExtra("laborer_name");
        jobName = intent.getStringExtra("job_name");
        reason = intent.getStringExtra("report_heading");

        heading = findViewById(R.id.heading);
        linear7 = findViewById(R.id.linear7);
        uploadIcon = findViewById(R.id.icon);
        backButton = findViewById(R.id.imageViews);

        laborerNameEditText = findViewById(R.id.JobName);
        jobNameEditText = findViewById(R.id.JobName2);
        descriptionEditText = findViewById(R.id.JobName3);
        submitButton = findViewById(R.id.button);

        if (laborerName != null) laborerNameEditText.setText(laborerName);
        if (jobName != null) jobNameEditText.setText(jobName);

        boolean showLinear7 = intent.getBooleanExtra("show_linear7", false);
        linear7.setVisibility(showLinear7 ? LinearLayout.VISIBLE : LinearLayout.GONE);

        heading.setText(reason != null ? reason : "");

        backButton.setOnClickListener(v -> onBackPressed());

        // Image picker
        pickImageLauncher = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri != null) {
                        selectedImageUri = uri;
                        uploadIcon.setImageURI(uri);
                    }
                }
        );
        uploadIcon.setOnClickListener(v -> pickImageFromGallery());

        submitButton.setOnClickListener(v -> submitReport());
    }

    private void pickImageFromGallery() {
        pickImageLauncher.launch("image/*");
    }

    private void submitReport() {
        String laborerNameInput = laborerNameEditText.getText().toString().trim();
        String jobNameInput = jobNameEditText.getText().toString().trim();
        String descriptionInput = descriptionEditText.getText().toString().trim();

        if (descriptionInput.isEmpty()) {
            Toast.makeText(this, "Please enter a description", Toast.LENGTH_SHORT).show();
            return;
        }

        Log.d("DEBUG", "clientId=" + clientId +
                " laborerId=" + laborerId +
                " jobName=" + jobNameInput +
                " reason=" + reason +
                " description=" + descriptionInput +
                " selectedImageUri=" + selectedImageUri);


        String url = "https://tagaato.swuitapp.com/TagaAto/post_report.php"; // change to your URL

        VolleyMultipartRequest multipartRequest = new VolleyMultipartRequest(
                Request.Method.POST,
                url,
                response -> {
                    Toast.makeText(this, "Report submitted successfully", Toast.LENGTH_SHORT).show();
                    finish(); // close activity
                },
                error -> Toast.makeText(this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show()
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("client_id", clientId);
                params.put("laborer_id", laborerId);
                params.put("job_name", jobNameInput);
                params.put("reason", reason);
                params.put("description", descriptionInput);
                return params;
            }
            @Override
            protected Map<String, DataPart> getByteData() {
                Map<String, DataPart> files = new HashMap<>();
                if (selectedImageUri != null) {
                    try {
                        Bitmap bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), selectedImageUri);
                        ByteArrayOutputStream baos = new ByteArrayOutputStream();
                        bitmap.compress(Bitmap.CompressFormat.JPEG, 80, baos);
                        byte[] imageBytes = baos.toByteArray();

                        if (imageBytes != null && imageBytes.length > 0) {
                            files.put("proof", new DataPart("image.jpg", imageBytes, "image/jpeg"));
                        }

                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
                return files;
            }

        };

        Volley.newRequestQueue(this).add(multipartRequest);
    }
}
