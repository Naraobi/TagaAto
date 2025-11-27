package com.example.tagaato;

import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.bumptech.glide.Glide;
import com.google.android.material.button.MaterialButton;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import de.hdodenhof.circleimageview.CircleImageView;

public class laborerAdapter extends RecyclerView.Adapter<laborerAdapter.ViewHolder> {

    private final List<laborermodel> laborers;
    private final Context context;
    private static final String BASE_URL = "https://tagaato.swuitapp.com/TagaAto/";

    public laborerAdapter(Context context, List<laborermodel> laborers) {
        this.context = context;
        this.laborers = laborers;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.searchbar_adapter, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        laborermodel laborer = laborers.get(position);

        // Set texts
        holder.username.setText(laborer.getUsername());
        holder.jobName.setText(laborer.getJobName());
        holder.jobType.setText(laborer.getJobType());
        holder.location.setText(laborer.getLocation());

        // Load profile picture
        String fullPhotoUrl = BASE_URL + laborer.getPhotoUrl().replace("\\", "/");
        Glide.with(context)
                .load(fullPhotoUrl)
                .placeholder(R.drawable.circle_grey)
                .error(R.drawable.circle_grey)
                .into(holder.profilePicture);

        // Handle View Post button click
        holder.viewButton.setOnClickListener(v -> {

            String postId = laborer.getPostId();
            String laborerId = laborer.getLaborerId();

            String username = laborer.getUsername();
            String photo = BASE_URL + laborer.getPhotoUrl().replace("\\", "/");

            String url = BASE_URL + "get_post.php?post_id=" + postId + "&laborer_id=" + laborerId;

            StringRequest request = new StringRequest(Request.Method.GET, url,
                    response -> {
                        try {
                            Log.d("laborerAdapter", "Response: " + response);

                            // Parse response as JSON Array
                            JSONArray jsonArray = new JSONArray(response);
                            if (jsonArray.length() == 0) return; // no posts

                            JSONObject post = jsonArray.getJSONObject(0);

                            String jobName = post.getString("jobName");
                            String jobDescription = post.getString("jobDescription");
                            String jobType = post.getString("jobType");
                            String availableDays = post.getString("availableDays");
                            String imageUrisStr = post.getString("imageUris"); // comma-separated
                            long postTime = post.getLong("postTime"); // convert to long

                            ArrayList<String> imageUrisList = new ArrayList<>();
                            if (!imageUrisStr.isEmpty()) {
                                String[] uris = imageUrisStr.split(",");
                                Collections.addAll(imageUrisList, uris);
                            }

                            Intent intent = new Intent(context, JobDetailed.class);

                            intent.putExtra("jobName", jobName);
                            intent.putExtra("description", jobDescription); // JobDetailed expects "description"
                            intent.putExtra("jobType", jobType);
                            intent.putExtra("availableDays", availableDays);
                            intent.putStringArrayListExtra("imageUris", imageUrisList); // send as ArrayList<String>
                            intent.putExtra("postTime", postTime); // send as long

                            intent.putExtra("laborerUsername", laborer.getUsername());
                            intent.putExtra("laborerPhoto", BASE_URL + laborer.getPhotoUrl().replace("\\", "/"));
                            intent.putExtra("laborer_id", laborer.getLaborerId());
                            intent.putExtra("post_id", laborer.getPostId());

                            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                            context.startActivity(intent);

                        } catch (Exception e) {
                            Log.e("laborerAdapter", "JSON parsing error", e);
                        }
                    },
                    error -> Log.e("laborerAdapter", "Volley error", error)
            );

            VolleySingleton.getInstance(context).addToRequestQueue(request);
        });
    }

    @Override
    public int getItemCount() {
        return laborers.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {

        CircleImageView profilePicture;
        TextView username, jobName, jobType, location;
        MaterialButton viewButton;

        public ViewHolder(View itemView) {
            super(itemView);
            profilePicture = itemView.findViewById(R.id.profile_picture);
            username = itemView.findViewById(R.id.client_name);
            jobName = itemView.findViewById(R.id.laborer_skill);
            location = itemView.findViewById(R.id.booking_date);
            jobType = itemView.findViewById(R.id.booking_availability);
            viewButton = itemView.findViewById(R.id.viewPostButton);
        }
    }
}
