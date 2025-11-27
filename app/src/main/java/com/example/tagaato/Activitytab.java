package com.example.tagaato;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class Activitytab extends Fragment {
    private RecyclerView recyclerView;
    private SwipeRefreshLayout swipeRefreshLayout;
    private ActivityAdapter activityAdapter;
    private String laborerId;
    private String clientId;
    private String userRole;
    private TextView tvNoBookings;

    private static final int REQUEST_BOOKING = 1001; // Request code for Booking activity

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_activitytab, container, false);

        SharedPreferences prefs = requireContext().getSharedPreferences("UserData", Context.MODE_PRIVATE);
        userRole = prefs.getString("role", "");
        String userId = prefs.getString("user_id", "");

        if ("laborer".equalsIgnoreCase(userRole)) {
            laborerId = prefs.getString("laborer_id", "");
            clientId = "";
        } else {
            clientId = prefs.getString("client_id", "");
            laborerId = "";
        }

        swipeRefreshLayout = view.findViewById(R.id.swipeRefreshLayout);
        recyclerView = view.findViewById(R.id.recyclerView);
        tvNoBookings = view.findViewById(R.id.tvNoBookings);

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        activityAdapter = new ActivityAdapter(requireContext(), new ArrayList<>(), userRole, laborerId, clientId, this::fetchBookings);
        recyclerView.setAdapter(activityAdapter);

        swipeRefreshLayout.setOnRefreshListener(this::fetchBookings);

        fetchBookings(); // Load initially

        return view;
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == REQUEST_BOOKING && resultCode == Activity.RESULT_OK) {
            if (data != null && data.getBooleanExtra("booking_success", false)) {
                fetchBookings(); // Refresh list if booking succeeded
            }
        }
    }

    public void fetchBookings() {
        swipeRefreshLayout.setRefreshing(true);

        String url;
        if ("laborer".equalsIgnoreCase(userRole)) {
            url = "https://tagaato.swuitapp.com/TagaAto/fetch_booking.php?laborer_id=" + laborerId;
        } else {
            url = "https://tagaato.swuitapp.com/TagaAto/fetch_booking.php?client_id=" + clientId;
        }

        Log.d("BookingFetch", "Fetching from URL: " + url);

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        boolean success = response.getBoolean("success");
                        if (success) {
                            JSONArray bookings = response.getJSONArray("bookings");

                            if (bookings.length() == 0) {
                                tvNoBookings.setVisibility(View.VISIBLE);
                                recyclerView.setVisibility(View.GONE);
                            } else {
                                tvNoBookings.setVisibility(View.GONE);
                                recyclerView.setVisibility(View.VISIBLE);

                                List<BookingModel> allBookings = new ArrayList<>();

                                for (int i = 0; i < bookings.length(); i++) {
                                    JSONObject jsonBooking = bookings.getJSONObject(i);

                                    BookingModel booking = new BookingModel(
                                            jsonBooking.optString("id", ""),
                                            jsonBooking.optString("jobName", ""),
                                            jsonBooking.optString("date", ""),
                                            jsonBooking.optString("status", ""),
                                            jsonBooking.optString("salary", ""),
                                            jsonBooking.optString("laborerName", ""),
                                            jsonBooking.optString("laborerId", ""),
                                            jsonBooking.optString("jobType", ""),
                                            jsonBooking.optString("timeslot", ""),
                                            jsonBooking.optString("clientId", ""),
                                            jsonBooking.optString("laborerPhoto", "")
                                    );

                                    booking.setClientName(jsonBooking.optString("clientName", ""));
                                    booking.setClientPhoto(jsonBooking.optString("clientPhoto", ""));
                                    booking.setAvailableDays(jsonBooking.optString("available_days"));
                                    booking.setAvailableDays(jsonBooking.optString("job_type"));
                                    allBookings.add(booking);
                                }

                                List<ActivityListItem> items = groupBookingsByDate(allBookings);
                                activityAdapter.setItems(items);
                            }

                        } else {
                            tvNoBookings.setVisibility(View.VISIBLE);
                            tvNoBookings.setText("No available bookings");
                            recyclerView.setVisibility(View.GONE);
                        }
                    } catch (JSONException e) {
                        tvNoBookings.setVisibility(View.VISIBLE);
                        tvNoBookings.setText("Error loading bookings");
                        recyclerView.setVisibility(View.GONE);
                    } finally {
                        swipeRefreshLayout.setRefreshing(false);
                    }
                },
                error -> {
                    swipeRefreshLayout.setRefreshing(false);
                    tvNoBookings.setVisibility(View.VISIBLE);
                    tvNoBookings.setText("Failed to load bookings. Please try again.");
                    recyclerView.setVisibility(View.GONE);
                }
        );

        Volley.newRequestQueue(requireContext()).add(request);
    }

    private List<ActivityListItem> groupBookingsByDate(List<BookingModel> bookings) {
        List<ActivityListItem> items = new ArrayList<>();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        Date now = new Date();

        List<BookingModel> todayBookings = new ArrayList<>();
        List<BookingModel> weekBookings = new ArrayList<>();
        List<BookingModel> lastWeekBookings = new ArrayList<>();
        List<BookingModel> upcomingBookings = new ArrayList<>();

        for (BookingModel booking : bookings) {
            try {
                Date bookingDate = sdf.parse(booking.getJobDate());
                long diff = bookingDate.getTime() - now.getTime(); // future vs past
                long daysDiff = diff / (1000 * 60 * 60 * 24);

                if (daysDiff == 0) {
                    todayBookings.add(booking);
                } else if (daysDiff > 0 && daysDiff <= 7) {
                    weekBookings.add(booking);
                } else if (daysDiff < 0 && daysDiff >= -7) {
                    lastWeekBookings.add(booking);
                } else if (daysDiff > 7) {
                    upcomingBookings.add(booking);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        if (!todayBookings.isEmpty()) {
            items.add(new ActivityListItem(true, "Today"));
            for (BookingModel booking : todayBookings) {
                items.add(new ActivityListItem(false, booking));
            }
        }

        if (!weekBookings.isEmpty()) {
            items.add(new ActivityListItem(true, "This Week"));
            for (BookingModel booking : weekBookings) {
                items.add(new ActivityListItem(false, booking));
            }
        }

        if (!lastWeekBookings.isEmpty()) {
            items.add(new ActivityListItem(true, "Last Week"));
            for (BookingModel booking : lastWeekBookings) {
                items.add(new ActivityListItem(false, booking));
            }
        }

        if (!upcomingBookings.isEmpty()) {
            items.add(new ActivityListItem(true, "Upcoming"));
            for (BookingModel booking : upcomingBookings) {
                items.add(new ActivityListItem(false, booking));
            }
        }

        return items;
    }
}