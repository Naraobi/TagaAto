package com.example.tagaato;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.MultiAutoCompleteTextView;
import android.widget.AutoCompleteTextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.toolbox.Volley;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class PostJob extends AppCompatActivity {

    private static final int REQUEST_IMAGE = 1001;

    EditText jobNameInput, jobDescriptionInput, salaryInput;
    MultiAutoCompleteTextView availableDaysInput;
    AutoCompleteTextView jobTypeInput;
    ImageView editTextIcon;
    LinearLayout imageContainer;

    ArrayList<String> imageUris = new ArrayList<>();
    ArrayList<Bitmap> postImages = new ArrayList<>();

    String username, photo, laborerId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_book);

        initViews();
        loadUserData();
        setupDropdowns();


        editTextIcon.setOnClickListener(v -> openImageSelector());

        findViewById(R.id.button3).setOnClickListener(v -> {
            if (validateInputs()) {
                postJob();
            }
        });
    }

    private void initViews() {
        jobNameInput = findViewById(R.id.JobName);
        jobDescriptionInput = findViewById(R.id.JobDescription);
        availableDaysInput = findViewById(R.id.availabledays);
        jobTypeInput = findViewById(R.id.jobType);
        salaryInput = findViewById(R.id.Salary);
        editTextIcon = findViewById(R.id.editTextIcon);
        imageContainer = findViewById(R.id.imageContainer);

        availableDaysInput.setKeyListener(null);

        ImageView backArrow = findViewById(R.id.imageViews);
        backArrow.setOnClickListener(v -> onBackPressed());
    }

    private void loadUserData() {
        SharedPreferences prefs = getSharedPreferences("UserData", MODE_PRIVATE);
        String firstName = prefs.getString("firstName", "");
        String middleName = prefs.getString("middleName", "");
        String lastName = prefs.getString("lastName", "");

        StringBuilder fullName = new StringBuilder();
        if (!firstName.isEmpty()) fullName.append(firstName);
        if (!middleName.isEmpty()) fullName.append(" ").append(middleName);
        if (!lastName.isEmpty()) fullName.append(" ").append(lastName);

        username = fullName.toString();
        photo = prefs.getString("photo", "");
        laborerId = prefs.getString("laborer_id", "");

        if (laborerId.isEmpty()) {
            Toast.makeText(this, "Laborer ID missing. Please log in again.", Toast.LENGTH_LONG).show();
            finish();
        }
    }

    private void setupDropdowns() {
        String[] daysOfWeek = {"Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday"};
        ArrayAdapter<String> daysAdapter = new ArrayAdapter<>(this, R.layout.item_dropdown, daysOfWeek);
        availableDaysInput.setAdapter(daysAdapter);
        availableDaysInput.setTokenizer(new MultiAutoCompleteTextView.CommaTokenizer());

        String[] jobTypes = {"FullTime", "PartTime", "FreeLance"};
        ArrayAdapter<String> jobTypeAdapter = new ArrayAdapter<>(this, R.layout.item_dropdown, jobTypes);
        jobTypeInput.setAdapter(jobTypeAdapter);
    }

    private void openImageSelector() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("image/*");
        intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
        startActivityForResult(Intent.createChooser(intent, "Select Pictures"), REQUEST_IMAGE);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == REQUEST_IMAGE && resultCode == RESULT_OK && data != null) {
            imageUris.clear();
            postImages.clear();
            if (imageContainer.getChildCount() > 1) {
                imageContainer.removeViews(1, imageContainer.getChildCount() - 1);
            }

            try {
                if (data.getClipData() != null) {
                    int count = data.getClipData().getItemCount();
                    for (int i = 0; i < count; i++) {
                        Uri imageUri = data.getClipData().getItemAt(i).getUri();
                        addImage(imageUri);
                    }
                } else if (data.getData() != null) {
                    addImage(data.getData());
                }
            } catch (Exception e) {
                e.printStackTrace();
                Toast.makeText(this, "Error loading image: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void addImage(Uri imageUri) throws Exception {
        imageUris.add(imageUri.toString());
        Bitmap bitmap = getResizedBitmap(imageUri);
        postImages.add(bitmap);
        addThumbnail(bitmap);
    }

    private Bitmap getResizedBitmap(Uri uri) throws Exception {
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inJustDecodeBounds = true;
        InputStream input = getContentResolver().openInputStream(uri);
        BitmapFactory.decodeStream(input, null, options);
        input.close();

        int scale = 1;
        while (options.outWidth / scale > 1024 || options.outHeight / scale > 1024) {
            scale *= 2;
        }

        BitmapFactory.Options finalOptions = new BitmapFactory.Options();
        finalOptions.inSampleSize = scale;
        input = getContentResolver().openInputStream(uri);
        Bitmap bitmap = BitmapFactory.decodeStream(input, null, finalOptions);
        input.close();
        return bitmap;
    }

    private void addThumbnail(Bitmap bitmap) {
        ImageView thumbnail = new ImageView(this);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(120, 120);
        params.setMargins(8, 8, 8, 8);
        thumbnail.setLayoutParams(params);
        thumbnail.setScaleType(ImageView.ScaleType.CENTER_CROP);
        thumbnail.setImageBitmap(bitmap);
        imageContainer.addView(thumbnail);
    }

    private boolean validateInputs() {
        String jobName = jobNameInput.getText().toString().trim();
        String jobType = jobTypeInput.getText().toString().trim();
        String salary = salaryInput.getText().toString().trim();

        if (jobName.isEmpty() || jobType.isEmpty() || salary.isEmpty()) {
            Toast.makeText(this, "Please fill all required fields", Toast.LENGTH_SHORT).show();
            return false;
        }

        try {
            Double.parseDouble(salary);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid salary format", Toast.LENGTH_SHORT).show();
            return false;
        }

        return true;
    }

    private void postJob() {
        String postUrl = "https://tagaato.swuitapp.com/TagaAto/post.php";

        VolleyMultipartRequest multipartRequest = new VolleyMultipartRequest(Request.Method.POST, postUrl,
                response -> {
                    try {
                        JSONObject jsonResponse = new JSONObject(new String(response.data));
                        if (jsonResponse.getString("status").equals("success")) {
                            long postId = jsonResponse.getLong("post_id");
                            Toast.makeText(PostJob.this, "Post saved successfully!", Toast.LENGTH_LONG).show();

                            // ✅ Send post_id back to Home Fragment
                            Intent resultIntent = new Intent();
                            resultIntent.putExtra("post_id", postId);
                            setResult(RESULT_OK, resultIntent);

                            finish(); // go back to home fragment
                        } else {
                            Toast.makeText(PostJob.this, "Error: " + jsonResponse.getString("message"), Toast.LENGTH_LONG).show();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                        Toast.makeText(PostJob.this, "Invalid server response", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    Toast.makeText(PostJob.this, "Error: " + error.getMessage(), Toast.LENGTH_LONG).show();
                }) {

            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("laborer_id", laborerId);
                params.put("jobName", jobNameInput.getText().toString().trim());
                params.put("jobDescription", jobDescriptionInput.getText().toString().trim());
                params.put("jobType", jobTypeInput.getText().toString().trim());
                params.put("availableDays", availableDaysInput.getText().toString().trim());
                params.put("username", username);
                params.put("photo", photo);
                params.put("salary", salaryInput.getText().toString().trim());
                params.put("postTime", String.valueOf(System.currentTimeMillis())); // ✅ Ensure correct timestamp
                return params;
            }

            @Override
            protected Map<String, DataPart> getByteData() {
                Map<String, DataPart> params = new HashMap<>();
                for (int i = 0; i < imageUris.size(); i++) {
                    try {
                        Bitmap bitmap = getResizedBitmap(Uri.parse(imageUris.get(i)));
                        params.put("images[" + i + "]", new DataPart(
                                "image" + i + ".jpg",
                                getFileDataFromDrawable(bitmap),
                                "image/jpeg"
                        ));
                    } catch (Exception e) {
                        e.printStackTrace();
                        Toast.makeText(PostJob.this, "Error reading image: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                }
                return params;
            }
        };

        Volley.newRequestQueue(this).add(multipartRequest);
    }


    private byte[] getFileDataFromDrawable(Bitmap bitmap) {
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.JPEG, 80, byteArrayOutputStream);
        return byteArrayOutputStream.toByteArray();
    }
}
