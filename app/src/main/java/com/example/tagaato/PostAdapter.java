package com.example.tagaato;

import static com.example.tagaato.TimeUtils.getTimeAgo;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import de.hdodenhof.circleimageview.CircleImageView;

public class PostAdapter extends RecyclerView.Adapter<PostAdapter.PostViewHolder> {

    private final Context context;
    private final String loggedLaborerId;
    private final List<postmodel> postList = new ArrayList<>();

    public PostAdapter(Context context, List<postmodel> posts, String loggedLaborerId) {
        this.context = context;
        this.loggedLaborerId = loggedLaborerId;

        if (posts != null) {
            postList.addAll(posts);
        }

        sortPosts(); // Sort on initialization
    }

    // ✅ Allow updating post list without duplicates
    public void setPostList(List<postmodel> posts) {
        postList.clear();

        if (posts != null) {
            postList.addAll(posts);
        }

        sortPosts();
        notifyDataSetChanged();
    }

    // 🔹 Sort posts by newest first
    private void sortPosts() {
        Collections.sort(postList, new Comparator<postmodel>() {
            @Override
            public int compare(postmodel p1, postmodel p2) {
                return Long.compare(p2.getPostTime(), p1.getPostTime()); // newest first
            }
        });
    }

    @Override
    public PostViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_post, parent, false);
        return new PostViewHolder(view);
    }

    @Override
    public void onBindViewHolder(PostViewHolder holder, int position) {
        postmodel post = postList.get(position);

        SharedPreferences prefs = context.getSharedPreferences("UserData", Context.MODE_PRIVATE);
        String role = prefs.getString("role", "");

        holder.bookNowButton.setVisibility("laborer".equalsIgnoreCase(role) ? View.GONE : View.VISIBLE);

        boolean isLoggedLaborerPost = post.getLaborerId().equals(loggedLaborerId);
        holder.titleText.setText(isLoggedLaborerPost ? post.getUsername() + " (You)" : post.getUsername());

        holder.subtitle.setText(post.getJobName());
        holder.subText.setText(getTimeAgo(post.getPostTime()));
        holder.jobDescription.setText(post.getJobDescription());
        holder.location.setText(post.getLocation());

        String photoUrl = post.getPhoto();
        if (photoUrl != null && !photoUrl.trim().isEmpty()) {
            Glide.with(context)
                    .load(photoUrl)
                    .placeholder(R.drawable.circle_grey)
                    .error(R.drawable.circle_grey)
                    .into(holder.profileImage);
        } else {
            holder.profileImage.setImageResource(R.drawable.circle_grey);
        }

        holder.imageContainer.removeAllViews();
        if (post.getImageUris() != null && !post.getImageUris().isEmpty()) {
            int limit = Math.min(post.getImageUris().size(), 3);
            for (int i = 0; i < limit; i++) {
                String uri = post.getImageUris().get(i);
                if (uri != null && !uri.trim().isEmpty()) {
                    ImageView img = new ImageView(context);
                    LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(300, 300);
                    params.setMargins(8, 0, 8, 0);
                    img.setLayoutParams(params);
                    img.setScaleType(ImageView.ScaleType.CENTER_CROP);
                    Glide.with(context)
                            .load(uri)
                            .placeholder(R.drawable.circle_grey)
                            .error(R.drawable.circle_grey)
                            .into(img);
                    holder.imageContainer.addView(img);
                }
            }
        }

        holder.seeMore.setOnClickListener(v -> {
            Intent intent = new Intent(context, JobDetailed.class);
            intent.putExtra("jobName", post.getJobName());
            intent.putExtra("description", post.getJobDescription());
            intent.putExtra("jobType", post.getJobType());
            intent.putExtra("availableDays", post.getAvailableDays());
            intent.putExtra("postTime", post.getPostTime());
            intent.putExtra("post_id", post.getPostId());
            intent.putExtra("laborerId", post.getLaborerId());
            intent.putExtra("laborerUsername", post.getUsername());
            intent.putExtra("laborerPhoto", post.getPhoto());
            intent.putStringArrayListExtra("imageUris", new ArrayList<>(post.getImageUris()));
            context.startActivity(intent);
        });

        holder.bookNowButton.setOnClickListener(v -> openBooking(post));
    }

    @Override
    public int getItemCount() {
        return postList.size();
    }

    private void openBooking(postmodel post) {
        SharedPreferences prefs = context.getSharedPreferences("UserData", Context.MODE_PRIVATE);
        String clientId = prefs.getString("client_id", "");
        String role = prefs.getString("role", "");

        if (clientId.isEmpty()) {
            Toast.makeText(context, "Error: Missing client ID. Please log in again.", Toast.LENGTH_SHORT).show();
            return;
        }

        if ("laborer".equalsIgnoreCase(role)) {
            Toast.makeText(context, "Laborers cannot book jobs", Toast.LENGTH_SHORT).show();
            return;
        }

        Intent intent = new Intent(context, Booking.class);
        intent.putExtra("post_id", post.getPostId());
        intent.putExtra("laborer_id", post.getLaborerId());
        intent.putExtra("client_id", clientId);
        intent.putExtra("laborerUsername", post.getUsername());
        intent.putExtra("laborerFullName", post.getUsername());
        intent.putExtra("availableDays", post.getAvailableDays());
        intent.putExtra("jobName", post.getJobName());
        intent.putExtra("jobType", post.getJobType());
        intent.putExtra("salary", post.getSalary());
        intent.putExtra("laborerPhoto", post.getPhoto());
        context.startActivity(intent);
    }

    public static class PostViewHolder extends RecyclerView.ViewHolder {
        TextView titleText, subtitle, subText, jobDescription, seeMore, location;
        CircleImageView profileImage;
        View bookNowButton;
        LinearLayout imageContainer;

        public PostViewHolder(View itemView) {
            super(itemView);
            titleText = itemView.findViewById(R.id.titleText);
            subtitle = itemView.findViewById(R.id.subtitle);
            subText = itemView.findViewById(R.id.subText);
            jobDescription = itemView.findViewById(R.id.jobDescriptioning);
            seeMore = itemView.findViewById(R.id.seeMore);
            profileImage = itemView.findViewById(R.id.profileImage);
            bookNowButton = itemView.findViewById(R.id.buttonBookNow);
            imageContainer = itemView.findViewById(R.id.imageContainer);
            location = itemView.findViewById(R.id.location);
        }
    }
}
