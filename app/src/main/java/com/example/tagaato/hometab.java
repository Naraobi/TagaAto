package com.example.tagaato;

import android.content.Intent;
import android.content.SharedPreferences;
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
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

public class hometab extends Fragment {

    private RecyclerView recyclerView;
    private PostAdapter postAdapter;
    private SwipeRefreshLayout swipeRefreshLayout;
    private ArrayList<postmodel> postList;
    private ArrayList<postmodel> fullPostList;
    private FloatingActionButton fabPostJob;
    private ProgressBar progressBar;
    private Set<Long> postIds; // Track unique post IDs to prevent duplicates

    private String role = "client";
    private String laborerId = "0"; // Logged-in laborer ID
    private static final int REQUEST_POST_JOB = 1001;
    private Map<String, List<String>> districtCategories = new HashMap<>();


    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_hometab, container, false);

        recyclerView = view.findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        swipeRefreshLayout = view.findViewById(R.id.swipeRefresh);
        progressBar = view.findViewById(R.id.progressBar);

        postList = new ArrayList<>();
        fullPostList = new ArrayList<>();
        postIds = new HashSet<>(); // Initialize set for tracking post IDs

        SharedPreferences prefs = requireContext().getSharedPreferences("UserData", 0);
        role = prefs.getString("role", "client");
        laborerId = prefs.getString("laborer_id", "0");

        postAdapter = new PostAdapter(getContext(), postList, laborerId);
        recyclerView.setAdapter(postAdapter);

        fabPostJob = view.findViewById(R.id.fabPostJob);
        fabPostJob.setVisibility("laborer".equalsIgnoreCase(role) ? View.VISIBLE : View.GONE);

        fabPostJob.setOnClickListener(v -> {
            if ("laborer".equalsIgnoreCase(role)) {
                Intent intent = new Intent(getContext(), PostJob.class);
                startActivityForResult(intent, REQUEST_POST_JOB);
            } else {
                Toast.makeText(getContext(), "Only laborers can post jobs", Toast.LENGTH_SHORT).show();
            }
        });

        swipeRefreshLayout.setRefreshing(true);
        swipeRefreshLayout.setOnRefreshListener(this::loadPosts);
        loadPosts();

        return view;
    }

    /**
     * Filters posts by job name only.
     * Called from Main.java search bar.
     */
    public void filterPosts(String query) {
        if (fullPostList == null || fullPostList.isEmpty()) {
            Log.d("hometab", "filterPosts: fullPostList is empty or null");
            return;
        }

        List<postmodel> filteredList = new ArrayList<>();
        if (query == null || query.trim().isEmpty()) {
            filteredList.addAll(fullPostList);
        } else {
            String lowerQuery = query.toLowerCase();
            for (postmodel post : fullPostList) {
                if (post.getJobName() != null && post.getJobName().toLowerCase().contains(lowerQuery)) {
                    filteredList.add(post);
                }
            }
        }

        postList.clear();
        postList.addAll(filteredList);
        Log.d("hometab", "filterPosts: Displaying " + postList.size() + " posts after filtering by query: " + query);
        postAdapter.notifyDataSetChanged();
    }

    /**
     * Filter posts by a selected category (location/neighborhood).
     * "All" shows all posts.
     */
    public void filterByCategory(String category) {
        if (fullPostList == null || fullPostList.isEmpty()) return;

        // Show all posts
        if (category == null || category.trim().isEmpty() || category.equalsIgnoreCase("All")) {
            postAdapter.setPostList(fullPostList);
            return;
        }

        List<postmodel> filteredList = new ArrayList<>();
        String catTrim = category.trim();

        // Check if category is a main district
        List<String> subcategories = districtCategories.get(catTrim);

        for (postmodel post : fullPostList) {
            if (post.getLocation() == null) continue;
            String postLoc = post.getLocation().trim();

            if (subcategories != null) {
                // Main district → include any subcategory match
                for (String subcat : subcategories) {
                    if (postLoc.equalsIgnoreCase(subcat.trim())) {
                        filteredList.add(post);
                        break;
                    }
                }
            } else {
                // Single location → exact match
                if (postLoc.equalsIgnoreCase(catTrim)) {
                    filteredList.add(post);
                }
            }
        }

        postAdapter.setPostList(filteredList);
    }

    private void loadPosts() {
        postList.clear();
        fullPostList.clear();
        postIds.clear(); // Clear tracked IDs
        progressBar.setVisibility(View.VISIBLE); // Show loader
        Log.d("hometab", "loadPosts: Fetching posts from server");

        String url = "https://tagaato.swuitapp.com/TagaAto/get_post.php";
        RequestQueue queue = Volley.newRequestQueue(getContext());

        JsonArrayRequest jsonArrayRequest = new JsonArrayRequest(Request.Method.GET, url, null,
                response -> {
                    Log.d("hometab", "loadPosts: Received response with length " + response.length());
                    if (response.length() == 0) {
                        Log.d("hometab", "loadPosts: Empty response from server");
                        Toast.makeText(getContext(), "No posts available", Toast.LENGTH_SHORT).show();
                    }

                    try {
                        for (int i = 0; i < response.length(); i++) {
                            JSONObject obj = response.getJSONObject(i);
                            long postId = obj.optLong("post_id", 0);
                            // Skip invalid postId (e.g., 0) but log for debugging
                            if (postId == 0) {
                                Log.d("hometab", "Skipping post with invalid postId: " + obj.toString());
                                continue;
                            }
                            // Check for duplicate postId
                            if (postIds.contains(postId)) {
                                Log.d("hometab", "Skipping duplicate postId: " + postId);
                                continue;
                            }
                            postIds.add(postId);

                            String jobName = obj.optString("jobName");
                            String jobDescription = obj.optString("jobDescription");
                            String jobType = obj.optString("jobType");
                            String availableDays = obj.optString("availableDays");
                            String username = obj.optString("username");
                            String photo = obj.optString("photo");
                            if (!photo.startsWith("http") && !photo.isEmpty()) {
                                photo = "https://tagaato.swuitapp.com/TagaAto/uploads/" + photo;
                            }

                            String imageUrisStr = obj.optString("imageUris");
                            List<String> imageUris = new ArrayList<>();
                            if (!imageUrisStr.isEmpty()) {
                                String[] uris = imageUrisStr.split(",");
                                for (String uri : uris) {
                                    uri = uri.trim();
                                    if (!uri.startsWith("http") && !uri.isEmpty()) {
                                        uri = "https://tagaato.swuitapp.com/TagaAto/uploads/posts/" + uri;
                                    }
                                    if (!uri.isEmpty()) imageUris.add(uri);
                                }
                            }

                            String salary = obj.optString("salary");
                            long postTime = obj.optLong("postTime", System.currentTimeMillis());
                            String laborerIdFromPost = obj.optString("laborerId", "0");
                            String postDate = obj.optString("postDate", "");
                            String location = obj.optString("location");

                            postmodel post = new postmodel(postId, jobName, jobDescription, jobType, availableDays,
                                    username, photo, imageUris, postTime, postDate, salary, laborerIdFromPost, location);

                            postList.add(post);
                            Log.d("hometab", "Added post: " + jobName + ", postId: " + postId);
                        }

                        fullPostList.clear();
                        fullPostList.addAll(postList);
                        postAdapter.setPostList(postList); // Use setPostList to ensure adapter updates
                        Log.d("hometab", "loadPosts: Total posts loaded: " + postList.size());

                    } catch (JSONException e) {
                        Log.e("hometab", "JSON parsing error: " + e.getMessage());
                        Toast.makeText(getContext(), "Error parsing posts: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    }

                    progressBar.setVisibility(View.GONE); // Hide loader
                    swipeRefreshLayout.setRefreshing(false);
                },
                error -> {
                    Log.e("hometab", "Volley error: " + error.getMessage());
                    progressBar.setVisibility(View.GONE); // Hide loader
                    Toast.makeText(getContext(), "Error loading posts: " + error.getMessage(), Toast.LENGTH_LONG).show();
                    swipeRefreshLayout.setRefreshing(false);
                });

        queue.add(jsonArrayRequest);
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_POST_JOB && resultCode == getActivity().RESULT_OK) {
            loadPosts();
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        // Reload posts only if lists are empty or to ensure fresh data
        if (postList.isEmpty() || fullPostList.isEmpty()) {
            loadPosts();
        } else {
            postAdapter.setPostList(postList); // Refresh adapter with existing data
            Log.d("hometab", "onResume: Refreshed adapter with " + postList.size() + " posts");
        }
    }
}