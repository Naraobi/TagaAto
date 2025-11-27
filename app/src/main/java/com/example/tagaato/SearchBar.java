package com.example.tagaato;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

public class SearchBar extends AppCompatActivity {

    private laborerAdapter adapter;
    private List<laborermodel> laborerList = new ArrayList<>();
    private List<laborermodel> filteredList = new ArrayList<>();

    // Filter variables
    private String filterSkill = "";
    private String filterBarangay = "";
    private int filterPrice = -1;
    private String filterGender = "";
    private int filterRating = -1;

    private EditText searchEdit;
    private ImageView backArrow;

    @Override
    protected void onResume() {
        super.onResume();
        applyFiltersFromIntent();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_searchbar);

        RecyclerView recyclerView = findViewById(R.id.recyclerViewLaborers);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new laborerAdapter(this, filteredList);
        recyclerView.setAdapter(adapter);

        backArrow = findViewById(R.id.backArrow);
        backArrow.setOnClickListener(v -> finish()); // Navigate back

        searchEdit = findViewById(R.id.searchEditText);
        searchEdit.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterSkill = s.toString(); // update skill filter live
                applyFilters();
            }
            @Override
            public void afterTextChanged(Editable s) { }
        });

        ImageView filterIcon = findViewById(R.id.filterIcon);
        filterIcon.setOnClickListener(v -> {
            FilterBottomSheet bottomSheet = new FilterBottomSheet();
            bottomSheet.show(getSupportFragmentManager(), "FilterBottomSheet");
        });

        fetchLaborers();
    }

    private void applyFiltersFromIntent() {
        Intent intent = getIntent();
        if (intent == null) return;

        filterSkill = intent.getStringExtra("skill");
        filterBarangay = intent.getStringExtra("barangay");
        filterGender = intent.getStringExtra("gender");
        filterPrice = intent.getIntExtra("price", -1);
        filterRating = intent.getIntExtra("rating", -1);

        if (searchEdit != null) searchEdit.setText(filterSkill); // skill filter visible
        applyFilters();
    }


    @SuppressLint("NotifyDataSetChanged")
    private void applyFilters() {
        filteredList.clear();

        for (laborermodel l : laborerList) {

            if (filterSkill != null && !filterSkill.isEmpty()) {
                String jobName = l.getJobName() != null ? l.getJobName() : "";
                if (!jobName.toLowerCase().contains(filterSkill.toLowerCase())) continue;
            }

            if (filterBarangay != null && !filterBarangay.isEmpty()) {
                String location = l.getLocation() != null ? l.getLocation() : "";
                if (!location.toLowerCase().contains(filterBarangay.toLowerCase())) continue;
            }

            if (filterPrice != -1 && l.getEstimatedPrice() > filterPrice) continue;

            if (filterGender != null && !filterGender.isEmpty()) {
                String gender = l.getGender() != null ? l.getGender() : "";
                if (!gender.equalsIgnoreCase(filterGender)) continue;
            }

            if (filterRating != -1 && l.getRating() != filterRating) continue;

            filteredList.add(l);
        }

        adapter.notifyDataSetChanged();
    }

    @SuppressLint("NotifyDataSetChanged")
    private void fetchLaborers() {
        new Thread(() -> {
            try {
                JSONArray jsonArray = getJsonArray();
                laborerList.clear();

                for (int i = 0; i < jsonArray.length(); i++) {
                    JSONObject obj = jsonArray.getJSONObject(i);

                    laborermodel laborer = new laborermodel(
                            obj.getString("post_id"),
                            obj.getString("username"),
                            obj.getString("laborer_id"),
                            obj.getString("jobName"),
                            obj.getString("jobType"),
                            obj.getString("photo"),
                            obj.getString("location"),
                            obj.getDouble("salary"), // estimatedPrice
                            obj.getString("gender"),
                            obj.getInt("rating")
                    );

                    laborerList.add(laborer);
                }

                runOnUiThread(this::applyFilters);

            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() ->
                        Toast.makeText(this, "Failed to fetch laborers", Toast.LENGTH_SHORT).show()
                );
            }
        }).start();
    }

    @NonNull
    private static JSONArray getJsonArray() throws IOException, JSONException {
        URL url = new URL("https://tagaato.swuitapp.com/TagaAto/fetch_laborer.php");
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");

        BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
        StringBuilder response = new StringBuilder();
        String line;

        while ((line = in.readLine()) != null)
            response.append(line);

        in.close();
        return new JSONArray(response.toString());
    }
}
