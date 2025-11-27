package com.example.tagaato;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RatingBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import de.hdodenhof.circleimageview.CircleImageView;

public class ReviewAdapter extends RecyclerView.Adapter<ReviewAdapter.ViewHolder> {

    private final List<ReviewModel> reviews;
    private final Context context;

    public ReviewAdapter(List<ReviewModel> reviews, Context context) {
        this.reviews = reviews;
        this.context = context;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_post_review, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ReviewModel review = reviews.get(position);

        // Show laborer name
        holder.titleText.setText(obfuscateName(review.getClientName()));
        holder.laborername.setText(review.getLaborerName());
        holder.jobName.setText(review.getJobName());
        holder.date.setText(review.getReviewDate());
        holder.ratingBar.setRating(Float.parseFloat(review.getRating()));
        holder.reviewText.setText(review.getReview());
    }

    @Override
    public int getItemCount() {
        return reviews.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        CircleImageView profileImage;
        TextView titleText, jobName, date, reviewText, laborername;
        RatingBar ratingBar;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            profileImage = itemView.findViewById(R.id.profileImage);
            titleText = itemView.findViewById(R.id.titleText);
            laborername = itemView.findViewById(R.id.laborername);
            jobName = itemView.findViewById(R.id.jobName);
            date = itemView.findViewById(R.id.Date);
            ratingBar = itemView.findViewById(R.id.ratingBar);
            reviewText = itemView.findViewById(R.id.jobtypelable);
        }
    }

    private String obfuscateName(String fullName) {
        String[] parts = fullName.split(" ");
        StringBuilder obfuscated = new StringBuilder();

        for (String part : parts) {
            if (part.length() > 2) {
                obfuscated.append(part.charAt(0)) // first letter
                        .append("***")         // hidden part
                        .append(part.charAt(part.length() - 1)) // last letter
                        .append(" ");
            } else {
                obfuscated.append(part).append(" ");
            }
        }

        return obfuscated.toString().trim();
    }
}
