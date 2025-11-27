package com.example.tagaato;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class Reviewtab extends Fragment {

    private RecyclerView recyclerView;
    private ProgressBar progressBar;
    private ReviewAdapter adapter;
    private List<ReviewModel> reviewList;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_review, container, false);

        recyclerView = view.findViewById(R.id.recyclerView);
        progressBar = view.findViewById(R.id.progressBar);

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        reviewList = new ArrayList<>();
        adapter = new ReviewAdapter(reviewList, getContext());
        recyclerView.setAdapter(adapter);

        fetchReviews();

        return view;
    }

    private void fetchReviews() {
        progressBar.setVisibility(View.VISIBLE);
        String url = "https://tagaato.swuitapp.com/TagaAto/fetch_reviews.php";

        JsonArrayRequest request = new JsonArrayRequest(Request.Method.GET, url, null,
                response -> {
                    progressBar.setVisibility(View.GONE);
                    Log.d("Reviewtab", "Response: " + response.toString()); // ✅ Debug log
                    try {
                        for (int i = 0; i < response.length(); i++) {
                            JSONObject obj = response.getJSONObject(i);

                            reviewList.add(new ReviewModel(
                                    obj.getString("laborer_name"),
                                    obj.getString("job_name"),
                                    obj.getString("rating"),
                                    obj.getString("review"),
                                    obj.getString("date"),
                                    obj.optString("client_name", "") // ✅ Safe retrieval
                            ));
                        }
                        adapter.notifyDataSetChanged();
                    } catch (Exception e) {
                        Log.e("Reviewtab", "Error parsing reviews: " + e.getMessage());
                        Toast.makeText(getContext(), "Error parsing reviews", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    progressBar.setVisibility(View.GONE);
                    Log.e("Reviewtab", "Volley error: " + error.getMessage());
                    Toast.makeText(getContext(), "Error loading reviews", Toast.LENGTH_SHORT).show();
                }
        );

        RequestQueue queue = Volley.newRequestQueue(getContext());
        queue.add(request);
    }
}
