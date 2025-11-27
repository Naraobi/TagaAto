package com.example.tagaato;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.bumptech.glide.Glide;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import de.hdodenhof.circleimageview.CircleImageView;

public class Review extends AppCompatActivity {

    private CircleImageView profileImage;
    private TextView titleText, jobNameText;
    private RatingBar ratingBar;
    private EditText reviewEditText;
    private ImageView backArrow;

    private String clientId;
    private String clientName;

    private String laborerId, laborerName, laborerPhoto, jobNameStr, bookingId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.item_review);

        profileImage = findViewById(R.id.profileImage);
        titleText = findViewById(R.id.titleText);
        jobNameText = findViewById(R.id.jobName);
        ratingBar = findViewById(R.id.ratingBar);
        reviewEditText = findViewById(R.id.Jobtype);
        backArrow = findViewById(R.id.imageViews);

        // Get intent data
        Intent intent = getIntent();
        laborerId = intent.getStringExtra("laborerId");
        laborerName = intent.getStringExtra("laborerName");
        laborerPhoto = intent.getStringExtra("laborerPhoto");
        jobNameStr = intent.getStringExtra("jobName");
        bookingId = intent.getStringExtra("bookingId");

        // ✅ Retrieve clientId and clientName safely
        clientId = intent.getStringExtra("clientId");
        clientName = intent.getStringExtra("clientName");

        // If not passed in Intent, get from SharedPreferences
        if (clientId == null || clientId.isEmpty() || clientName == null || clientName.isEmpty()) {
            SharedPreferences prefs = getSharedPreferences("UserData", Context.MODE_PRIVATE);
            clientId = prefs.getString("client_id", "");
            clientName = prefs.getString("full_name", ""); // Adjust key to your stored name
        }

        // Display data
        titleText.setText(laborerName);
        jobNameText.setText(jobNameStr);

        if (laborerPhoto != null && !laborerPhoto.isEmpty() && !"null".equalsIgnoreCase(laborerPhoto)) {
            if (!laborerPhoto.startsWith("http")) {
                laborerPhoto = "https://tagaato.swuitapp.com/TagaAto/uploads/" + laborerPhoto;
            }
            Glide.with(this).load(laborerPhoto).placeholder(R.drawable.circle_grey).into(profileImage);
        } else {
            profileImage.setImageResource(R.drawable.circle_grey);
        }

        // Back button
        backArrow.setOnClickListener(v -> finish());

        // Leave Feedback button
        findViewById(R.id.button3).setOnClickListener(v -> submitReview());
    }

    private void submitReview() {
        String review = reviewEditText.getText().toString().trim();
        float rating = ratingBar.getRating();

        if (review.isEmpty()) {
            reviewEditText.setError("Please write a review");
            reviewEditText.requestFocus();
            return;
        }

        String reviewDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

        String url = "https://tagaato.swuitapp.com/TagaAto/submit_review.php";

        StringRequest request = new StringRequest(Request.Method.POST, url,
                response -> {
                    Toast.makeText(Review.this, "Review submitted", Toast.LENGTH_SHORT).show();
                    finish();
                },
                error -> Toast.makeText(Review.this, "Error submitting review", Toast.LENGTH_SHORT).show()
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("laborer_id", laborerId);
                params.put("booking_id", bookingId);
                params.put("client_id", clientId);
                params.put("client_name", clientName);
                params.put("laborer_name", laborerName);
                params.put("job_name", jobNameStr);
                params.put("review", review);
                params.put("rating", String.valueOf(rating));
                params.put("laborer_photo", laborerPhoto);
                params.put("date", reviewDate);
                return params;
            }
        };

        RequestQueue queue = Volley.newRequestQueue(this);
        queue.add(request);
    }
}
