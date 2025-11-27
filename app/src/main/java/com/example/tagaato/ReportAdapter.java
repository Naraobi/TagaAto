package com.example.tagaato;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.ArrayList;

public class ReportAdapter extends RecyclerView.Adapter<ReportAdapter.ViewHolder> {

    private Context context;
    private ArrayList<ReportModel> list;

    private String clientId; // add this at the top of the class

    public ReportAdapter(Context context, ArrayList<ReportModel> list, String clientId) {
        this.context = context;
        this.list = list;
        this.clientId = clientId;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_report, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ReportModel item = list.get(position);

        holder.name.setText(item.getLaborerName());
        holder.jobName.setText(item.getJobName());
        holder.jobDate.setText(item.getJobDate());
        String photoUrl = item.getLaborerPhoto(); // from DB
        if (photoUrl != null && !photoUrl.isEmpty()) {
            String fullUrl = photoUrl.startsWith("uploads/") ?
                    "https://tagaato.swuitapp.com/TagaAto/" + photoUrl :
                    "https://tagaato.swuitapp.com/TagaAto/uploads/" + photoUrl;

            Glide.with(context)
                    .load(fullUrl)
                    .placeholder(R.drawable.circle_grey)
                    .error(R.drawable.circle_yellow)
                    .into(holder.photo);
        } else {
            holder.photo.setImageResource(R.drawable.circle_yellow);
        }


        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, ReportReason.class);
            intent.putExtra("client_id", clientId);
            intent.putExtra("laborer_id", item.getLaborerId());
            intent.putExtra("laborer_name", item.getLaborerName());
            intent.putExtra("job_name", item.getJobName());
            intent.putExtra("job_date", item.getJobDate());
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView photo;
        TextView name, jobName, jobDate;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            photo = itemView.findViewById(R.id.profile_picture);
            name = itemView.findViewById(R.id.client_name);
            jobName = itemView.findViewById(R.id.laborer_skill);
            jobDate = itemView.findViewById(R.id.booking_date);
        }
    }
}
