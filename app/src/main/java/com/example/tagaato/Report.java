package com.example.tagaato;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class Report extends AppCompatActivity {

    private RecyclerView recyclerView;
    private ProgressBar progressBar;
    private SwipeRefreshLayout swipeRefreshLayout;
    private ReportAdapter adapter;
    private ArrayList<ReportModel> reportList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_report);

        recyclerView = findViewById(R.id.recyclerView);
        progressBar = findViewById(R.id.progressBar);
        swipeRefreshLayout = findViewById(R.id.swipeRefreshLayout);

        // Get clientId first
        SharedPreferences prefs = getSharedPreferences("UserData", Context.MODE_PRIVATE);
        String clientId = prefs.getString("client_id", "");

        if (clientId.isEmpty()) {
            Toast.makeText(this, "Client ID not found", Toast.LENGTH_SHORT).show();
            return;
        }

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        reportList = new ArrayList<>();

        // Pass clientId to adapter
        adapter = new ReportAdapter(this, reportList, clientId);
        recyclerView.setAdapter(adapter);

        fetchReports(clientId);

        swipeRefreshLayout.setOnRefreshListener(() -> {
            fetchReports(clientId);
        });
    }


    private void fetchReports(String clientId) {
        progressBar.setVisibility(View.VISIBLE);
        recyclerView.setVisibility(View.GONE);

        String url = "https://tagaato.swuitapp.com/TagaAto/fetch_report.php";

        StringRequest request = new StringRequest(Request.Method.POST, url,
                response -> {
                    progressBar.setVisibility(View.GONE);
                    swipeRefreshLayout.setRefreshing(false);
                    recyclerView.setVisibility(View.VISIBLE);

                    try {
                        JSONObject json = new JSONObject(response);
                        if (json.getBoolean("success")) {
                            JSONArray arr = json.getJSONArray("laborers");
                            reportList.clear();

                            for (int i = 0; i < arr.length(); i++) {
                                JSONObject obj = arr.getJSONObject(i);
                                reportList.add(new ReportModel(
                                        obj.getString("laborer_id"),
                                        obj.getString("laborer_name"),
                                        obj.getString("laborer_photo"),
                                        obj.getString("job_name"),
                                        obj.getString("job_date")
                                ));

                            }

                            adapter.notifyDataSetChanged();

                        } else {
                            Toast.makeText(this, json.optString("message", "No records found"), Toast.LENGTH_SHORT).show();
                            reportList.clear();
                            adapter.notifyDataSetChanged();
                        }
                    } catch (Exception e) {
                        Toast.makeText(this, "Error parsing response", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    progressBar.setVisibility(View.GONE);
                    swipeRefreshLayout.setRefreshing(false);
                    Toast.makeText(this, "Network error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("client_id", clientId);
                return params;
            }
        };

        Volley.newRequestQueue(this).add(request);
    }
}
