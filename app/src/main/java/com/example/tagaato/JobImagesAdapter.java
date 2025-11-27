package com.example.tagaato;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.ArrayList;
import java.util.List;

public class JobImagesAdapter extends RecyclerView.Adapter<JobImagesAdapter.ImageViewHolder> {

    private final Context context;
    private final List<String> imageUris;
    private static final int MAX_DISPLAY_IMAGES = 25;


    public JobImagesAdapter(Context context, List<String> imageUris) {
        this.context = context;
        this.imageUris = imageUris;
    }

    @NonNull
    @Override
    public ImageViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_image, parent, false);
        return new ImageViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ImageViewHolder holder, int position) {
        String uri = imageUris.get(position);

        Glide.with(context)
                .load(uri)
                .centerCrop()
                .placeholder(R.drawable.circle_grey)
                .error(R.drawable.circle_grey)
                .into(holder.jobImage);

        if (position == MAX_DISPLAY_IMAGES - 1 && imageUris.size() > MAX_DISPLAY_IMAGES) {
            int moreCount = imageUris.size() - MAX_DISPLAY_IMAGES;
            holder.moreText.setVisibility(View.VISIBLE);
            holder.moreText.setText("+" + moreCount);
        } else {
            holder.moreText.setVisibility(View.GONE);
        }

        // ✅ Make image clickable — open ImagePreview
// Make image clickable — open ImagePreview with swipe support
        holder.jobImage.setOnClickListener(v -> {
            Intent intent = new Intent(context, ImagePreview.class);
            // Send all images and the clicked position
            intent.putStringArrayListExtra("imageUrls", new ArrayList<>(imageUris));
            intent.putExtra("position", position);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
        });
    }
    @Override
    public int getItemCount() {
        return Math.min(imageUris.size(), JobImagesAdapter.MAX_DISPLAY_IMAGES);
    }
    static class ImageViewHolder extends RecyclerView.ViewHolder {
        ImageView jobImage;
        View moreOverlay;
        TextView moreText;

        public ImageViewHolder(@NonNull View itemView) {
            super(itemView);
            jobImage = itemView.findViewById(R.id.jobImage);
            moreOverlay = itemView.findViewById(R.id.moreOverlay);
            moreText = itemView.findViewById(R.id.moreText);
        }
    }
}
