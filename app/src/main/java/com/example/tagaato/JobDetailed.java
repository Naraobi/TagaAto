package com.example.tagaato;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.ArrayList;

public class JobDetailed extends AppCompatActivity {

    private static final String TAG = "JobDetailed";

    private ImageView profileImage;
    private TextView fullName, jobName, timePosted, description, availability, jobType;
    private RecyclerView imagesRecycler;
    private long postId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_seemore);

        setupViews();
        handleIntent();
    }

    private void setupViews() {
        ImageView backArrow = findViewById(R.id.imageViews);
        backArrow.setOnClickListener(v -> finish());
        profileImage = findViewById(R.id.viewJob_profileImage);
        fullName = findViewById(R.id.viewJob_fullName);
        jobName = findViewById(R.id.viewJob_jobName);
        timePosted = findViewById(R.id.viewJob_timePosted);
        description = findViewById(R.id.viewJob_description);
        availability = findViewById(R.id.viewJob_availability);
        jobType = findViewById(R.id.viewJob_jobType);
        imagesRecycler = findViewById(R.id.viewJob_imagesRecycler);
    }

    private void handleIntent() {
        Intent intent = getIntent();

        // Get job details directly from intent extras
        String jobNameStr = intent.getStringExtra("jobName");
        String descriptionStr = intent.getStringExtra("description");
        String jobTypeStr = intent.getStringExtra("jobType");
        String availableDaysStr = intent.getStringExtra("availableDays");
        long postTime = intent.getLongExtra("postTime", System.currentTimeMillis());
        postId = intent.getLongExtra("post_id", 0);

        String laborerId = intent.getStringExtra("laborerId");
        String laborerUsername = intent.getStringExtra("laborerUsername");
        String laborerPhoto = intent.getStringExtra("laborerPhoto");

        ArrayList<String> imageUris = intent.getStringArrayListExtra("imageUris");

        // Bind data to views
        fullName.setText(laborerUsername);
        jobName.setText(jobNameStr);

        description.setSingleLine(false);
        description.setEllipsize(null);
        description.setText(descriptionStr);
        description.setMaxLines(Integer.MAX_VALUE);

        availability.setText("Available Days: " + availableDaysStr);
        jobType.setText("Job Type: " + jobTypeStr);
        timePosted.setText(TimeUtils.getTimeAgo(postTime));

        if (laborerPhoto != null && !laborerPhoto.isEmpty()) {
            Glide.with(this)
                    .load(laborerPhoto)
                    .placeholder(R.drawable.circle_grey)
                    .error(R.drawable.circle_grey)
                    .into(profileImage);

            profileImage.setOnClickListener(v -> {
                Intent intents = new Intent(JobDetailed.this, ImagePreview.class);
                intents.putExtra("imageUrl", laborerPhoto);
                startActivity(intents);
            });


        } else {
            profileImage.setImageResource(R.drawable.circle_grey);
        }

        setupImagesRecycler(imageUris);
    }

    private void setupImagesRecycler(ArrayList<String> imageUris) {
        if (imageUris != null && !imageUris.isEmpty()) {
            JobImagesAdapter adapter = new JobImagesAdapter(this, imageUris);
            imagesRecycler.setAdapter(adapter);
            LinearLayoutManager layoutManager =
                    new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false);
            imagesRecycler.setLayoutManager(layoutManager);
            imagesRecycler.setHasFixedSize(true);
        }
    }
}
