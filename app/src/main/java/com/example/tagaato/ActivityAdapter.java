package com.example.tagaato;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.bumptech.glide.Glide;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import de.hdodenhof.circleimageview.CircleImageView;

public class ActivityAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private final Context context;
    private final List<ActivityListItem> items;
    private final String userRole;
    private final String laborerId;
    private final String clientId;
    private final RefreshListener refreshListener;

    private static final int TYPE_HEADER = 0;
    private static final int TYPE_BOOKING = 1;

    public interface RefreshListener {
        void onRefresh();
    }

    public ActivityAdapter(Context context, List<ActivityListItem> items, String userRole,
                           String laborerId, String clientId, RefreshListener refreshListener) {
        this.context = context;
        this.items = items != null ? new ArrayList<>(items) : new ArrayList<>();
        this.userRole = userRole != null ? userRole : "";
        this.laborerId = laborerId != null ? laborerId : "";
        this.clientId = clientId != null ? clientId : "";
        this.refreshListener = refreshListener;
    }

    public void setItems(List<ActivityListItem> newItems) {
        this.items.clear();
        if (newItems != null) this.items.addAll(newItems);
        notifyDataSetChanged();
    }

    @Override
    public int getItemViewType(int position) {
        return items.get(position).isHeader() ? TYPE_HEADER : TYPE_BOOKING;
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(context);

        if (viewType == TYPE_HEADER) {
            View headerView = inflater.inflate(R.layout.item_header, parent, false);
            return new HeaderViewHolder(headerView);
        }

        if ("laborer".equalsIgnoreCase(userRole)) {
            View view = inflater.inflate(R.layout.item_laborer, parent, false);
            return new LaborerViewHolder(view);
        } else {
            View view = inflater.inflate(R.layout.item_client, parent, false);
            return new ClientViewHolder(view);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        ActivityListItem item = items.get(position);

        if (holder instanceof HeaderViewHolder) {
            ((HeaderViewHolder) holder).bind(item.getHeader());
        } else if (holder instanceof LaborerViewHolder) {
            ((LaborerViewHolder) holder).bind(item.getBooking());
        } else if (holder instanceof ClientViewHolder) {
            ((ClientViewHolder) holder).bind(item.getBooking());
        }
    }

    private void updateBookingStatus(String bookingId, String status) {
        String url = "https://tagaato.swuitapp.com/TagaAto/update_booking.php";

        StringRequest request = new StringRequest(Request.Method.POST, url,
                response -> {
                    Toast.makeText(context, "Booking status updated", Toast.LENGTH_SHORT).show();
                    if (refreshListener != null) {
                        refreshListener.onRefresh();
                    } else {
                        Log.w("ActivityAdapter", "RefreshListener is null");
                    }
                },
                error -> Toast.makeText(context, "Error updating status", Toast.LENGTH_SHORT).show()
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("booking_id", bookingId != null ? bookingId : "");
                params.put("status", status != null ? status : "");
                params.put("laborer_id", laborerId != null ? laborerId : "");
                return params;
            }
        };

        RequestQueue queue = Volley.newRequestQueue(context);
        queue.add(request);
    }

    // ===== HEADER VIEW HOLDER =====
    public static class HeaderViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvHeaderTitle;

        public HeaderViewHolder(@NonNull View itemView) {
            super(itemView);
            tvHeaderTitle = itemView.findViewById(R.id.headerTitle);
        }

        public void bind(String title) {
            tvHeaderTitle.setText(title != null ? title : "");
        }
    }

    // ===== LABORER VIEW HOLDER =====
    public class LaborerViewHolder extends RecyclerView.ViewHolder {
        CircleImageView profileImage;
        TextView tvName, tvSalary, tvJobName, tvDate, tvTimeslot, tvStatus;
        Button buttonConfirmNow, buttonDeclineNow;

        public LaborerViewHolder(@NonNull View itemView) {
            super(itemView);
            profileImage = itemView.findViewById(R.id.profileImage);
            tvName = itemView.findViewById(R.id.tvLaborerName);
            tvSalary = itemView.findViewById(R.id.tvSalary);
            tvJobName = itemView.findViewById(R.id.tvJobName);
            tvDate = itemView.findViewById(R.id.tvDate);
            tvTimeslot = itemView.findViewById(R.id.tvTimeslot);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            buttonConfirmNow = itemView.findViewById(R.id.buttonConfirmNow);
            buttonDeclineNow = itemView.findViewById(R.id.buttonDeclineNow);
        }

        public void bind(BookingModel booking) {
            if (booking == null) return;

            tvName.setText(booking.getClientName() != null ? booking.getClientName() : "");
            tvSalary.setText("₱" + (booking.getSalary() != null ? booking.getSalary() : ""));
            tvJobName.setText(booking.getJobName() != null ? booking.getJobName() : "");
            tvDate.setText(booking.getJobDate() != null ? booking.getJobDate() : "");
            tvTimeslot.setText(booking.getTimeslot() != null ? booking.getTimeslot() : "");
            tvStatus.setText("Status: " + (booking.getStatus() != null ? booking.getStatus() : ""));

            String displayPhoto = booking.getClientPhoto();
            if (context != null && displayPhoto != null && !displayPhoto.isEmpty() && !"null".equalsIgnoreCase(displayPhoto)) {
                if (!displayPhoto.startsWith("http")) {
                    displayPhoto = "https://tagaato.swuitapp.com/TagaAto/uploads/" + displayPhoto;
                }
                Glide.with(context).load(displayPhoto).placeholder(R.drawable.circle_grey).error(R.drawable.circle_grey).into(profileImage);
            } else {
                profileImage.setImageResource(R.drawable.circle_grey);
            }

            boolean isFinalStatus = "Confirmed".equalsIgnoreCase(booking.getStatus()) || "Declined".equalsIgnoreCase(booking.getStatus());
            buttonConfirmNow.setVisibility(isFinalStatus ? View.GONE : View.VISIBLE);
            buttonDeclineNow.setVisibility(isFinalStatus ? View.GONE : View.VISIBLE);

            buttonConfirmNow.setOnClickListener(v -> showStatusDialog(booking, "Confirmed"));
            buttonDeclineNow.setOnClickListener(v -> showStatusDialog(booking, "Declined"));
        }

        private void showStatusDialog(BookingModel booking, String status) {
            // Inflate your custom layout
            LayoutInflater inflater = LayoutInflater.from(context);
            View view = inflater.inflate(R.layout.dialog_status, null);

            // Reference views inside the layout
            TextView tvDialogTitle = view.findViewById(R.id.tvDialogTitle);
            TextView tvDialogMessage = view.findViewById(R.id.tvDialogMessage);
            Button btnYes = view.findViewById(R.id.btnYes);
            Button btnNo = view.findViewById(R.id.btnNo);

            // Customize content dynamically
            tvDialogTitle.setText(status + " Booking");
            tvDialogMessage.setText("Are you sure you want to " + status.toLowerCase() + " this booking?");

            // Build the dialog
            AlertDialog dialog = new AlertDialog.Builder(context)
                    .setView(view)
                    .create();

            if (dialog.getWindow() != null) {
                dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
            }

            // Handle button clicks
            btnYes.setOnClickListener(v -> {
                updateBookingStatus(booking.getId(), status);
                booking.setStatus(status);
                tvStatus.setText("Status: " + status);
                buttonConfirmNow.setVisibility(View.GONE);
                buttonDeclineNow.setVisibility(View.GONE);
                dialog.dismiss();
            });

            btnNo.setOnClickListener(v -> dialog.dismiss());

            dialog.show();
        }
    }

    // ===== CLIENT VIEW HOLDER =====
    public class ClientViewHolder extends RecyclerView.ViewHolder {
        CircleImageView profileImage;
        TextView tvName, tvSalary, tvJobName, tvDate, tvTimeslot, tvStatus, tvJobreview;
        Button buttonBookNow;

        public ClientViewHolder(@NonNull View itemView) {
            super(itemView);
            profileImage = itemView.findViewById(R.id.profileImage);
            tvName = itemView.findViewById(R.id.tvLaborerName);
            tvSalary = itemView.findViewById(R.id.tvSalary);
            tvJobName = itemView.findViewById(R.id.tvJobName);
            tvDate = itemView.findViewById(R.id.tvDate);
            tvTimeslot = itemView.findViewById(R.id.tvTimeslot);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            tvJobreview = itemView.findViewById(R.id.tvJobreview);
            buttonBookNow = itemView.findViewById(R.id.buttonBookNow);
        }

        public void bind(BookingModel booking) {
            if (booking == null) return;

            tvName.setText(booking.getLaborerName() != null ? booking.getLaborerName() : "");
            tvSalary.setText("₱" + (booking.getSalary() != null ? booking.getSalary() : ""));
            tvJobName.setText(booking.getJobName() != null ? booking.getJobName() : "");
            tvDate.setText(booking.getJobDate() != null ? booking.getJobDate() : "");
            tvTimeslot.setText(booking.getTimeslot() != null ? booking.getTimeslot() : "");
            tvStatus.setText("Status: " + (booking.getStatus() != null ? booking.getStatus() : ""));

            String displayPhoto = booking.getLaborerPhoto();
            if (context != null && displayPhoto != null && !displayPhoto.isEmpty() && !"null".equalsIgnoreCase(displayPhoto)) {
                if (!displayPhoto.startsWith("http")) {
                    displayPhoto = "https://tagaato.swuitapp.com/TagaAto/uploads/" + displayPhoto;
                }
                Glide.with(context).load(displayPhoto).placeholder(R.drawable.circle_grey).error(R.drawable.circle_grey).into(profileImage);
            } else {
                profileImage.setImageResource(R.drawable.circle_grey);
            }

            tvJobreview.setOnClickListener(v -> {
                Intent intent = new Intent(context, Review.class);
                intent.putExtra("laborerId", booking.getLaborerId());
                intent.putExtra("laborerName", booking.getLaborerName());
                intent.putExtra("laborerPhoto", booking.getLaborerPhoto());
                intent.putExtra("jobName", booking.getJobName());
                intent.putExtra("bookingId", booking.getId());
                context.startActivity(intent);
            });

            buttonBookNow.setOnClickListener(v -> {
                // Make network call to fetch booking info
                new Thread(() -> {
                    try {
                        URL url = new URL("https://tagaato.swuitapp.com/TagaAto/fetch_booking.php?laborer_id="
                                + booking.getLaborerId() + "&client_id=" + booking.getClientId());
                        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                        conn.setRequestMethod("GET");

                        BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                        StringBuilder response = new StringBuilder();
                        String line;
                        while ((line = in.readLine()) != null) response.append(line);
                        in.close();

                        JSONObject json = new JSONObject(response.toString());
                        if (json.getBoolean("success")) {
                            JSONArray bookings = json.getJSONArray("bookings");
                            if (bookings.length() > 0) {
                                JSONObject b = bookings.getJSONObject(0); // get first matching booking
                                Intent intent = new Intent(context, Booking.class);
                                intent.putExtra("booking_id", b.getString("id"));
                                intent.putExtra("laborer_id", b.getString("laborerId"));
                                intent.putExtra("client_id", b.getString("clientId"));
                                intent.putExtra("jobName", b.getString("jobName"));
                                intent.putExtra("jobType", b.getString("jobType"));
                                intent.putExtra("salary", b.getString("salary"));
                                intent.putExtra("jobDate", b.getString("date"));
                                intent.putExtra("laborer_name", b.getString("laborerName"));
                                intent.putExtra("laborerPhoto", b.getString("laborerPhoto"));
                                intent.putExtra("availableDays", b.optString("availableDays", "")); // <-- updated

                                // Start activity on main thread
                                ((Activity) context).runOnUiThread(() -> {
                                    ((Activity) context).startActivityForResult(intent, 1001);
                                });
                            } else {
                                ((Activity) context).runOnUiThread(() ->
                                        Toast.makeText(context, "No booking found", Toast.LENGTH_SHORT).show()
                                );
                            }
                        } else {
                            ((Activity) context).runOnUiThread(() ->
                                    Toast.makeText(context, "Failed to fetch booking", Toast.LENGTH_SHORT).show()
                            );
                        }

                    } catch (Exception e) {
                        e.printStackTrace();
                        ((Activity) context).runOnUiThread(() ->
                                Toast.makeText(context, "Error fetching booking", Toast.LENGTH_SHORT).show()
                        );
                    }
                }).start();
            });
        }
    }
}
