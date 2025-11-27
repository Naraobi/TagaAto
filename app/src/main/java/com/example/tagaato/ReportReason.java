package com.example.tagaato;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class ReportReason extends AppCompatActivity {

    // Declare fields to store the data from previous activity
    private String clientId;
    private String laborerId;
    private String laborerName;
    private String jobName;

    private TextView reason1, reason2, reason3, reason4, reason5, reason6;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reportreason);

        // Get data from Report activity
        Intent intent = getIntent();
        clientId = intent.getStringExtra("client_id");
        laborerId = intent.getStringExtra("laborer_id");
        laborerName = intent.getStringExtra("laborer_name");
        jobName = intent.getStringExtra("job_name");

        // Initialize reason TextViews
        reason1 = findViewById(R.id.reason1);
        reason2 = findViewById(R.id.reason2);
        reason3 = findViewById(R.id.reason3);
        reason4 = findViewById(R.id.reason4);
        reason5 = findViewById(R.id.reason5);
        reason6 = findViewById(R.id.reason6); // "Other"

        // Add click listeners for each reason
        setReasonClickListener(reason1);
        setReasonClickListener(reason2);
        setReasonClickListener(reason3);
        setReasonClickListener(reason4);
        setReasonClickListener(reason5);

        // Special handling for "Other"
        reason6.setOnClickListener(v -> openReportFinal(reason6.getText().toString(), true));
    }

    // Generic method to handle clicks on reason TextViews
    private void setReasonClickListener(TextView reason) {
        reason.setOnClickListener(v -> openReportFinal(reason.getText().toString(), false));
    }

    // Method to start ReportFinal and pass all necessary data
    private void openReportFinal(String selectedReason, boolean showLinear7) {
        Intent intent = new Intent(ReportReason.this, ReportFinal.class);

        // Pass all laborer/job info along with the selected reason
        intent.putExtra("client_id", clientId);
        intent.putExtra("laborer_id", laborerId);
        intent.putExtra("laborer_name", laborerName);
        intent.putExtra("job_name", jobName);

        intent.putExtra("report_heading", selectedReason);
        intent.putExtra("show_linear7", showLinear7);

        startActivity(intent);
    }
}
